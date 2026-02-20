package com.urlshortener.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
@Table(name = "url_mappings")
public class UrlMapping {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "short_code", nullable = false, unique = true, length = 10)
    private String shortCode;
    @Column(name = "original_url", nullable = false, columnDefinition = "TEXT")
    private String originalUrl;
    @Column(name = "click_count")
    private Long clickCount = 0L;
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;
    @Column(name = "created_by_ip", length = 45)
    private String createdByIp;

    public UrlMapping() {}

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private String shortCode, originalUrl, createdByIp;
        private LocalDateTime createdAt, expiresAt;
        private Long clickCount = 0L;
        public Builder shortCode(String s) { this.shortCode = s; return this; }
        public Builder originalUrl(String u) { this.originalUrl = u; return this; }
        public Builder createdByIp(String ip) { this.createdByIp = ip; return this; }
        public Builder createdAt(LocalDateTime t) { this.createdAt = t; return this; }
        public Builder expiresAt(LocalDateTime t) { this.expiresAt = t; return this; }
        public Builder clickCount(Long c) { this.clickCount = c; return this; }
        public UrlMapping build() {
            UrlMapping m = new UrlMapping();
            m.shortCode = this.shortCode; m.originalUrl = this.originalUrl;
            m.createdByIp = this.createdByIp; m.createdAt = this.createdAt;
            m.expiresAt = this.expiresAt; m.clickCount = this.clickCount;
            return m;
        }
    }
    @PrePersist protected void onCreate() { if (createdAt == null) createdAt = LocalDateTime.now(); if (clickCount == null) clickCount = 0L; }

    public Long getId() { return id; }
    public String getShortCode() { return shortCode; }
    public void setShortCode(String s) { this.shortCode = s; }
    public String getOriginalUrl() { return originalUrl; }
    public void setOriginalUrl(String u) { this.originalUrl = u; }
    public Long getClickCount() { return clickCount; }
    public void setClickCount(Long c) { this.clickCount = c; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime t) { this.expiresAt = t; }
    public String getCreatedByIp() { return createdByIp; }
    public void setCreatedByIp(String ip) { this.createdByIp = ip; }
}
