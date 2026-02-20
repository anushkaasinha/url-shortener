package com.urlshortener.dto;
import jakarta.validation.constraints.NotBlank;
public class CreateUrlRequest {
    @NotBlank private String originalUrl;
    private Integer expiryDays;
    private String customCode;
    public String getOriginalUrl() { return originalUrl; }
    public void setOriginalUrl(String u) { this.originalUrl = u; }
    public Integer getExpiryDays() { return expiryDays; }
    public void setExpiryDays(Integer d) { this.expiryDays = d; }
    public String getCustomCode() { return customCode; }
    public void setCustomCode(String c) { this.customCode = c; }
}
