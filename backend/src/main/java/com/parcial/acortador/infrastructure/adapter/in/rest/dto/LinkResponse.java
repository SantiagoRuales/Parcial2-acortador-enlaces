package com.parcial.acortador.infrastructure.adapter.in.rest.dto;

import com.parcial.acortador.domain.model.Link;
import java.time.LocalDateTime;

/**
 * DTO de respuesta para los endpoints de enlace.
 * Serializado a JSON para el cliente React.
 */
public class LinkResponse {

    private Long id;
    private String originalUrl;
    private String shortCode;
    private String shortUrl;
    private String imageUrl;
    private String description;
    private LocalDateTime createdAt;

    public LinkResponse() {}

    public static LinkResponse fromDomain(Link link) {
        LinkResponse response = new LinkResponse();
        response.id = link.getId();
        response.originalUrl = link.getOriginalUrl();
        response.shortCode = link.getShortCode();
        response.shortUrl = link.getShortUrl();
        response.imageUrl = link.getImageUrl();
        response.description = link.getDescription();
        response.createdAt = link.getCreatedAt();
        return response;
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
}
