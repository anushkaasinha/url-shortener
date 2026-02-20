package com.urlshortener.dto;
import java.time.LocalDateTime;
public class ClickStatsResponse {
    private String shortCode, originalUrl;
    private Long totalClicks;
    private LocalDateTime createdAt, expiresAt;

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private String shortCode, originalUrl; private Long totalClicks; private LocalDateTime createdAt, expiresAt;
        public Builder shortCode(String s) { this.shortCode = s; return this; }
        public Builder originalUrl(String u) { this.originalUrl = u; return this; }
        public Builder totalClicks(Long c) { this.totalClicks = c; return this; }
        public Builder createdAt(LocalDateTime t) { this.createdAt = t; return this; }
        public Builder expiresAt(LocalDateTime t) { this.expiresAt = t; return this; }
        public ClickStatsResponse build() { ClickStatsResponse r = new ClickStatsResponse(); r.shortCode = this.shortCode; r.originalUrl = this.originalUrl; r.totalClicks = this.totalClicks; r.createdAt = this.createdAt; r.expiresAt = this.expiresAt; return r; }
    }
    public String getShortCode() { return shortCode; }
    public String getOriginalUrl() { return originalUrl; }
    public Long getTotalClicks() { return totalClicks; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
}
