package com.urlshortener.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
@Table(name = "click_logs")
public class ClickLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "url_mapping_id")
    private UrlMapping urlMapping;
    @Column(name = "clicked_at")
    private LocalDateTime clickedAt;
    @Column(name = "ip_address", length = 45)
    private String ipAddress;
    @Column(name = "user_agent", columnDefinition = "TEXT")
    private String userAgent;

    public ClickLog() {}
    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private UrlMapping urlMapping; private String ipAddress, userAgent; private LocalDateTime clickedAt;
        public Builder urlMapping(UrlMapping m) { this.urlMapping = m; return this; }
        public Builder ipAddress(String ip) { this.ipAddress = ip; return this; }
        public Builder userAgent(String ua) { this.userAgent = ua; return this; }
        public Builder clickedAt(LocalDateTime t) { this.clickedAt = t; return this; }
        public ClickLog build() { ClickLog c = new ClickLog(); c.urlMapping = this.urlMapping; c.ipAddress = this.ipAddress; c.userAgent = this.userAgent; c.clickedAt = this.clickedAt; return c; }
    }
    @PrePersist protected void onCreate() { if (clickedAt == null) clickedAt = LocalDateTime.now(); }
    public Long getId() { return id; }
    public UrlMapping getUrlMapping() { return urlMapping; }
    public LocalDateTime getClickedAt() { return clickedAt; }
    public String getIpAddress() { return ipAddress; }
    public String getUserAgent() { return userAgent; }
}
