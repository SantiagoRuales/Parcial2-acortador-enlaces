package com.parcial.acortador.domain.model;

import java.time.LocalDateTime;

// Modelo de dominio para MongoDB.
// MongoDB guarda: imageUrl y description de cada enlace, más analytics de clicks.
public class LinkMetadata {

    private String id;
    private String shortCode;
    private String imageUrl;
    private String description;
    private long clickCount;
    private LocalDateTime createdAt;
    private LocalDateTime lastAccessedAt;

    public LinkMetadata() {}

    public LinkMetadata(String shortCode, String imageUrl, String description) {
        this.shortCode = shortCode;
        this.imageUrl = imageUrl;
        this.description = description;
        this.clickCount = 0;
        this.createdAt = LocalDateTime.now();
        this.lastAccessedAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public String getShortCode() { return shortCode; }
    public String getImageUrl() { return imageUrl; }
    public String getDescription() { return description; }
    public long getClickCount() { return clickCount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getLastAccessedAt() { return lastAccessedAt; }

    public void setId(String id) { this.id = id; }
    public void setShortCode(String shortCode) { this.shortCode = shortCode; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setDescription(String description) { this.description = description; }
    public void setClickCount(long clickCount) { this.clickCount = clickCount; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setLastAccessedAt(LocalDateTime lastAccessedAt) { this.lastAccessedAt = lastAccessedAt; }

    public void incrementClicks() {
        this.clickCount++;
        this.lastAccessedAt = LocalDateTime.now();
    }
}
