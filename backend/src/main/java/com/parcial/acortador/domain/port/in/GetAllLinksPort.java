package com.parcial.acortador.domain.port.in;

import com.parcial.acortador.domain.model.Link;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface GetAllLinksPort {

    /**
     * Obtiene todos los enlaces acortados (con caché Redis).
     *
     * @return CompletableFuture con la lista de todos los enlaces
     */
    CompletableFuture<List<Link>> getAllLinks();
}
