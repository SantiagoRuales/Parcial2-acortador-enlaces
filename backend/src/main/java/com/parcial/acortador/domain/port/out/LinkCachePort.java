package com.parcial.acortador.domain.port.out;

import com.parcial.acortador.domain.model.Link;
import java.util.List;
import java.util.Optional;

public interface LinkCachePort {

    /** Guarda un enlace en caché con TTL */
    void saveLink(String shortCode, Link link);

    /** Busca un enlace en caché */
    Optional<Link> findLink(String shortCode);

    /** Guarda la lista completa de enlaces en caché */
    void saveAllLinks(List<Link> links);

    /** Obtiene la lista de todos los enlaces desde caché */
    Optional<List<Link>> findAllLinks();

    /** Invalida el caché de un enlace específico */
    void evictLink(String shortCode);

    /** Invalida el caché de la lista completa */
    void evictAllLinks();
}
