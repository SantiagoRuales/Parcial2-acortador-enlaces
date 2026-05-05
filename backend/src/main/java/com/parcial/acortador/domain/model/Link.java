package com.parcial.acortador.domain.model;

import java.time.LocalDateTime;

public class Link {

    private Long id;
    private String originalUrl;
    private String shortCode;
    private String shortUrl;
    private String imageUrl;
    private String description;
    private LocalDateTime createdAt;

    public Link() {}

    public Link(Long id, String originalUrl, String shortCode, String shortUrl,
                String imageUrl, String description, LocalDateTime createdAt) {
        this.id = id;
        this.originalUrl = originalUrl;
        this.shortCode = shortCode;
        this.shortUrl = shortUrl;
        this.imageUrl = imageUrl;
        this.description = description;
        this.createdAt = createdAt;
    }

    // Getters
    public Long getId() { return id; }
    public String getOriginalUrl() { return originalUrl; }
    public String getShortCode() { return shortCode; }
    public String getShortUrl() { return shortUrl; }
    public String getImageUrl() { return imageUrl; }
    public String getDescription() { return description; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setOriginalUrl(String originalUrl) { this.originalUrl = originalUrl; }
    public void setShortCode(String shortCode) { this.shortCode = shortCode; }
    public void setShortUrl(String shortUrl) { this.shortUrl = shortUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setDescription(String description) { this.description = description; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Link{id=" + id + ", shortCode='" + shortCode + "', originalUrl='" + originalUrl + "'}";
    }
}
