package com.parcial.acortador.domain.port.in;

import java.util.concurrent.CompletableFuture;

public interface DeleteLinkPort {

    /**
     * Elimina un enlace por su código corto.
     *
     * @param shortCode código del enlace a eliminar
     * @return CompletableFuture<Void>
     */
    CompletableFuture<Void> deleteLink(String shortCode);
}
