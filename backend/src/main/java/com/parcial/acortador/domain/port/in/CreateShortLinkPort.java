package com.parcial.acortador.domain.port.in;

import com.parcial.acortador.domain.model.Link;
import java.util.concurrent.CompletableFuture;

public interface CreateShortLinkPort {

    /**
     * Crea un nuevo enlace acortado de forma asíncrona.
     *
     * @param originalUrl URL original a acortar (debe tener más de 50 caracteres)
     * @param imageUrl    URL de la imagen asociada (opcional)
     * @param description Descripción del enlace (opcional)
     * @return CompletableFuture con el enlace creado
     * @throws com.parcial.acortador.domain.exception.UrlTooShortException si la URL tiene ≤ 50 chars
     */
    CompletableFuture<Link> createShortLink(String originalUrl, String imageUrl, String description);
}
