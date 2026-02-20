package com.urlshortener.dto;
import java.time.LocalDateTime;
public class UrlResponse {
    private Long id;
    private String shortCode, originalUrl, shortUrl;
    private Long clickCount;
    private LocalDateTime createdAt, expiresAt;
    private String createdByIp;

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private Long id, clickCount; private String shortCode, originalUrl, shortUrl, createdByIp; private LocalDateTime createdAt, expiresAt;
        public Builder id(Long i) { this.id = i; return this; }
        public Builder shortCode(String s) { this.shortCode = s; return this; }
        public Builder originalUrl(String u) { this.originalUrl = u; return this; }
        public Builder shortUrl(String u) { this.shortUrl = u; return this; }
        public Builder clickCount(Long c) { this.clickCount = c; return this; }
        public Builder createdAt(LocalDateTime t) { this.createdAt = t; return this; }
        public Builder expiresAt(LocalDateTime t) { this.expiresAt = t; return this; }
        public Builder createdByIp(String ip) { this.createdByIp = ip; return this; }
        public UrlResponse build() { UrlResponse r = new UrlResponse(); r.id = this.id; r.shortCode = this.shortCode; r.originalUrl = this.originalUrl; r.shortUrl = this.shortUrl; r.clickCount = this.clickCount; r.createdAt = this.createdAt; r.expiresAt = this.expiresAt; r.createdByIp = this.createdByIp; return r; }
    }
    public Long getId() { return id; }
    public String getShortCode() { return shortCode; }
    public String getOriginalUrl() { return originalUrl; }
    public String getShortUrl() { return shortUrl; }
    public Long getClickCount() { return clickCount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public String getCreatedByIp() { return createdByIp; }
}
