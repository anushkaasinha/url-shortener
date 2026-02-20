package com.urlshortener.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
@Table(name = "click_events")
public class ClickEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "url_mapping_id", nullable = false)
    private UrlMapping urlMapping;
    @Column(name = "ip_address", length = 45)
    private String ipAddress;
    @Column(name = "clicked_at")
    private LocalDateTime clickedAt;
    public ClickEvent() {}
    @PrePersist protected void onCreate() { clickedAt = LocalDateTime.now(); }
    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private UrlMapping urlMapping; private String ipAddress;
        public Builder urlMapping(UrlMapping m) { this.urlMapping=m; return this; }
        public Builder ipAddress(String ip) { this.ipAddress=ip; return this; }
        public ClickEvent build() { ClickEvent e=new ClickEvent(); e.urlMapping=this.urlMapping; e.ipAddress=this.ipAddress; return e; }
    }
    public Long getId() { return id; }
    public UrlMapping getUrlMapping() { return urlMapping; }
    public String getIpAddress() { return ipAddress; }
    public LocalDateTime getClickedAt() { return clickedAt; }
}
