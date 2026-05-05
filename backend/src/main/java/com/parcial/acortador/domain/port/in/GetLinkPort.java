package com.parcial.acortador.domain.port.in;

import com.parcial.acortador.domain.model.Link;
import java.util.concurrent.CompletableFuture;

public interface GetLinkPort {

    /**
     * Obtiene un enlace por su código corto.
     *
     * @param shortCode código único del enlace acortado
     * @return CompletableFuture con el enlace encontrado
     * @throws com.parcial.acortador.domain.exception.LinkNotFoundException si no existe
     */
    CompletableFuture<Link> getLinkByCode(String shortCode);
}
