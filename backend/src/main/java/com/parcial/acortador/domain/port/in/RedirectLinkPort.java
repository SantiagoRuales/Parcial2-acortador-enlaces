package com.parcial.acortador.domain.port.in;

import com.parcial.acortador.domain.model.Link;
import java.util.concurrent.CompletableFuture;

public interface RedirectLinkPort {

    /**
     * Obtiene la URL original para redirección y registra el click.
     *
     * @param shortCode código del enlace
     * @return CompletableFuture con el enlace (para extraer la URL original)
     */
    CompletableFuture<Link> redirectAndCount(String shortCode);
}
