package com.urlshortener.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
public class ShortenRequest {
    @NotBlank(message = "URL is required")
    @Pattern(regexp = "^https?://.*", message = "URL must start with http:// or https://")
    private String originalUrl;
    private Integer ttlDays;
    private String customCode;
    public String getOriginalUrl() { return originalUrl; }
    public void setOriginalUrl(String u) { this.originalUrl=u; }
    public Integer getTtlDays() { return ttlDays; }
    public void setTtlDays(Integer t) { this.ttlDays=t; }
    public String getCustomCode() { return customCode; }
    public void setCustomCode(String c) { this.customCode=c; }
}
