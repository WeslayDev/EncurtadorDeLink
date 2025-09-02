package com.example.urlshortener.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ShortenRequest {

    @NotBlank(message = "Informe a URL.")
    @Size(max = 2048, message = "URL muito longa.")
    private String originalUrl;

    @Size(max = 64, message = "Alias muito longo (máx 64).")
    private String customAlias;

    public String getOriginalUrl() { return originalUrl; }
    public void setOriginalUrl(String originalUrl) { this.originalUrl = originalUrl; }

    public String getCustomAlias() { return customAlias; }
    public void setCustomAlias(String customAlias) { this.customAlias = customAlias; }
}
