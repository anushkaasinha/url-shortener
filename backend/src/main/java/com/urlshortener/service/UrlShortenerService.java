package com.urlshortener.service;
import com.urlshortener.dto.ShortenRequest;
import com.urlshortener.dto.UrlResponse;
import com.urlshortener.entity.ClickEvent;
import com.urlshortener.entity.UrlMapping;
import com.urlshortener.exception.UrlExpiredException;
import com.urlshortener.exception.UrlNotFoundException;
import com.urlshortener.repository.ClickEventRepository;
import com.urlshortener.repository.UrlMappingRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Service
@Transactional
public class UrlShortenerService {

    private final UrlMappingRepository urlMappingRepository;
    private final ClickEventRepository clickEventRepository;
    private final RedisTemplate<String, String> redisTemplate;

    @Value("${app.base-url}") private String baseUrl;
    @Value("${app.default-ttl-days}") private int defaultTtlDays;

    private static final String CHARS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    public UrlShortenerService(UrlMappingRepository u, ClickEventRepository c, RedisTemplate<String,String> r) {
        this.urlMappingRepository=u; this.clickEventRepository=c; this.redisTemplate=r;
    }

    public UrlResponse shorten(ShortenRequest request) {
        String code = request.getCustomCode() != null && !request.getCustomCode().isBlank()
                ? validateCustomCode(request.getCustomCode())
                : generateCode();

        int ttl = request.getTtlDays() != null ? request.getTtlDays() : defaultTtlDays;
        LocalDateTime expiresAt = LocalDateTime.now().plusDays(ttl);

        UrlMapping mapping = UrlMapping.builder()
                .originalUrl(request.getOriginalUrl())
                .shortCode(code)
                .expiresAt(expiresAt)
                .build();

        urlMappingRepository.save(mapping);

        // Cache in Redis with TTL
        redisTemplate.opsForValue().set("url:" + code, request.getOriginalUrl(), ttl, TimeUnit.DAYS);

        return toResponse(mapping);
    }

    public String resolve(String shortCode, String ipAddress) {
        // Check Redis cache first
        String cachedUrl = redisTemplate.opsForValue().get("url:" + shortCode);
        if (cachedUrl != null) {
            // Still log click asynchronously
            recordClick(shortCode, ipAddress);
            return cachedUrl;
        }

        // Fallback to DB
        UrlMapping mapping = urlMappingRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException("Short URL not found: " + shortCode));

        if (mapping.getExpiresAt() != null && mapping.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new UrlExpiredException("This short URL has expired");
        }

        recordClick(shortCode, ipAddress);
        return mapping.getOriginalUrl();
    }

    private void recordClick(String shortCode, String ipAddress) {
        urlMappingRepository.findByShortCode(shortCode).ifPresent(mapping -> {
            mapping.setClickCount(mapping.getClickCount() + 1);
            urlMappingRepository.save(mapping);
            clickEventRepository.save(ClickEvent.builder().urlMapping(mapping).ipAddress(ipAddress).build());
        });
    }

    public Page<UrlResponse> getAllUrls(Pageable pageable) {
        return urlMappingRepository.findByExpiresAtAfterOrExpiresAtIsNull(LocalDateTime.now(), pageable)
                .map(this::toResponse);
    }

    public UrlResponse getStats(String shortCode) {
        UrlMapping mapping = urlMappingRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException("Short URL not found: " + shortCode));
        return toResponse(mapping);
    }

    public void deleteUrl(String shortCode) {
        UrlMapping mapping = urlMappingRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException("Short URL not found: " + shortCode));
        redisTemplate.delete("url:" + shortCode);
        urlMappingRepository.delete(mapping);
    }

    private String generateCode() {
        String code;
        do {
            StringBuilder sb = new StringBuilder(7);
            for (int i = 0; i < 7; i++) {
                sb.append(CHARS.charAt((int)(Math.random() * CHARS.length())));
            }
            code = sb.toString();
        } while (urlMappingRepository.existsByShortCode(code));
        return code;
    }

    private String validateCustomCode(String code) {
        if (code.length() < 3 || code.length() > 10) throw new IllegalArgumentException("Custom code must be 3-10 characters");
        if (!code.matches("[a-zA-Z0-9-_]+")) throw new IllegalArgumentException("Custom code can only contain letters, numbers, hyphens and underscores");
        if (urlMappingRepository.existsByShortCode(code)) throw new IllegalArgumentException("Custom code already taken");
        return code;
    }

    private UrlResponse toResponse(UrlMapping m) {
        return UrlResponse.builder()
                .id(m.getId()).originalUrl(m.getOriginalUrl()).shortCode(m.getShortCode())
                .shortUrl(baseUrl + "/" + m.getShortCode())
                .clickCount(m.getClickCount()).expiresAt(m.getExpiresAt()).createdAt(m.getCreatedAt())
                .build();
    }
}
