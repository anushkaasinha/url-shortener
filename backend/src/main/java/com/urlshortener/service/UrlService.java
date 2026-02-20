package com.urlshortener.service;
import com.urlshortener.dto.*;
import com.urlshortener.entity.*;
import com.urlshortener.exception.*;
import com.urlshortener.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.*;
import org.springframework.data.domain.*;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;
@Service
@Transactional
public class UrlService {
    private final UrlMappingRepository urlMappingRepository;
    private final ClickLogRepository clickLogRepository;
    private final Base62Service base62Service;
    private final RedisTemplate<String, String> redisTemplate;

    @Value("${app.base-url}") private String baseUrl;
    @Value("${app.default-expiry-days}") private int defaultExpiryDays;

    public UrlService(UrlMappingRepository u, ClickLogRepository c, Base62Service b, RedisTemplate<String, String> r) {
        this.urlMappingRepository = u; this.clickLogRepository = c;
        this.base62Service = b; this.redisTemplate = r;
    }

    public UrlResponse createShortUrl(CreateUrlRequest request, String ipAddress) {
        String originalUrl = request.getOriginalUrl();
        if (!originalUrl.startsWith("http://") && !originalUrl.startsWith("https://")) {
            originalUrl = "https://" + originalUrl;
        }

        String shortCode;
        if (request.getCustomCode() != null && !request.getCustomCode().isBlank()) {
            shortCode = request.getCustomCode().trim();
            if (urlMappingRepository.existsByShortCode(shortCode)) {
                throw new ResourceAlreadyExistsException("Custom code '" + shortCode + "' is already taken");
            }
        } else {
            do { shortCode = base62Service.generateCode(); }
            while (urlMappingRepository.existsByShortCode(shortCode));
        }

        int expiryDays = request.getExpiryDays() != null ? request.getExpiryDays() : defaultExpiryDays;
        LocalDateTime expiresAt = LocalDateTime.now().plusDays(expiryDays);

        UrlMapping mapping = UrlMapping.builder()
                .shortCode(shortCode).originalUrl(originalUrl)
                .createdByIp(ipAddress).createdAt(LocalDateTime.now())
                .expiresAt(expiresAt).clickCount(0L).build();

        urlMappingRepository.save(mapping);
        // Cache in Redis for fast lookups
        redisTemplate.opsForValue().set("url:" + shortCode, originalUrl, expiryDays, TimeUnit.DAYS);

        return toResponse(mapping);
    }

    public String resolveAndRedirect(String shortCode, String ipAddress, String userAgent) {
        // Check Redis cache first
        String cached = redisTemplate.opsForValue().get("url:" + shortCode);
        if (cached != null) {
            logClickAsync(shortCode, ipAddress, userAgent);
            return cached;
        }

        UrlMapping mapping = urlMappingRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResourceNotFoundException("Short URL not found"));

        if (mapping.getExpiresAt() != null && mapping.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new UrlExpiredException("This short URL has expired");
        }

        logClickAsync(shortCode, ipAddress, userAgent);
        return mapping.getOriginalUrl();
    }

    private void logClickAsync(String shortCode, String ipAddress, String userAgent) {
        try {
            urlMappingRepository.incrementClickCount(shortCode);
            UrlMapping mapping = urlMappingRepository.findByShortCode(shortCode).orElse(null);
            if (mapping != null) {
                ClickLog log = ClickLog.builder()
                        .urlMapping(mapping).ipAddress(ipAddress)
                        .userAgent(userAgent).clickedAt(LocalDateTime.now()).build();
                clickLogRepository.save(log);
            }
        } catch (Exception e) { /* non-critical, don't fail redirect */ }
    }

    public Page<UrlResponse> getAllUrls(Pageable pageable) {
        return urlMappingRepository.findAllByOrderByCreatedAtDesc(pageable).map(this::toResponse);
    }

    public ClickStatsResponse getStats(String shortCode) {
        UrlMapping mapping = urlMappingRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResourceNotFoundException("Short URL not found"));
        return ClickStatsResponse.builder()
                .shortCode(mapping.getShortCode()).originalUrl(mapping.getOriginalUrl())
                .totalClicks(mapping.getClickCount()).createdAt(mapping.getCreatedAt())
                .expiresAt(mapping.getExpiresAt()).build();
    }

    public void deleteUrl(String shortCode) {
        UrlMapping mapping = urlMappingRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResourceNotFoundException("Short URL not found"));
        redisTemplate.delete("url:" + shortCode);
        urlMappingRepository.delete(mapping);
    }

    private UrlResponse toResponse(UrlMapping m) {
        return UrlResponse.builder()
                .id(m.getId()).shortCode(m.getShortCode()).originalUrl(m.getOriginalUrl())
                .shortUrl(baseUrl + "/" + m.getShortCode()).clickCount(m.getClickCount())
                .createdAt(m.getCreatedAt()).expiresAt(m.getExpiresAt()).createdByIp(m.getCreatedByIp()).build();
    }
}
