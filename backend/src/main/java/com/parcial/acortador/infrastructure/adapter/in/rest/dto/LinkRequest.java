package com.parcial.acortador.infrastructure.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO de entrada para crear un nuevo enlace acortado.
 */
public class LinkRequest {

    @NotBlank(message = "La URL original es obligatoria")
    @Size(max = 2048, message = "La URL no puede superar los 2048 caracteres")
    private String originalUrl;

    private String imageUrl;

    @Size(max = 500, message = "La descripción no puede superar los 500 caracteres")
    private String description;

    public LinkRequest() {}

    public LinkRequest(String originalUrl, String imageUrl, String description) {
        this.originalUrl = originalUrl;
        this.imageUrl = imageUrl;
        this.description = description;
    }

    public String getOriginalUrl() { return originalUrl; }
    public String getImageUrl() { return imageUrl; }
    public String getDescription() { return description; }

    public void setOriginalUrl(String originalUrl) { this.originalUrl = originalUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setDescription(String description) { this.description = description; }
}
