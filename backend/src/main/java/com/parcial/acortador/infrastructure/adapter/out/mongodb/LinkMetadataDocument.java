package com.parcial.acortador.infrastructure.adapter.out.mongodb;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.index.Indexed;

import java.time.LocalDateTime;

// MongoDB guarda: shortCode, imageUrl, description, clickCount
@Document(collection = "link_metadata")
public class LinkMetadataDocument {

    @Id
    private String id;

    @Indexed(unique = true)
    @Field("short_code")
    private String shortCode;

    @Field("image_url")
    private String imageUrl;

    @Field("description")
    private String description;

    @Field("click_count")
    private long clickCount;

    @Field("created_at")
    private LocalDateTime createdAt;

    @Field("last_accessed_at")
    private LocalDateTime lastAccessedAt;

    public LinkMetadataDocument() {}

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
}
