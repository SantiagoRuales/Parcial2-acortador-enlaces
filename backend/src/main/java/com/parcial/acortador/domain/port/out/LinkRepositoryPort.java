package com.parcial.acortador.domain.port.out;

import com.parcial.acortador.domain.model.Link;
import java.util.List;
import java.util.Optional;

public interface LinkRepositoryPort {

    /** Guarda o actualiza un enlace en MySQL */
    Link save(Link link);

    /** Busca un enlace por su código corto */
    Optional<Link> findByShortCode(String shortCode);

    /** Retorna todos los enlaces */
    List<Link> findAll();

    /** Verifica si existe un código */
    boolean existsByShortCode(String shortCode);

    /** Elimina un enlace por su código */
    void deleteByShortCode(String shortCode);
}
