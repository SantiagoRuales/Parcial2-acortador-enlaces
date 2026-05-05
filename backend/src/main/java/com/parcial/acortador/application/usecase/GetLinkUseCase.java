package com.parcial.acortador.application.usecase;

import com.parcial.acortador.domain.exception.LinkNotFoundException;
import com.parcial.acortador.domain.model.Link;
import com.parcial.acortador.domain.port.in.GetLinkPort;
import com.parcial.acortador.domain.port.out.LinkCachePort;
import com.parcial.acortador.domain.port.out.LinkRepositoryPort;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * Caso de uso: Obtener un enlace por su código corto.
 *
 * Estrategia Cache-Aside con Redis (CONCURRENCIA con @Async):
 * 1. Buscar en Redis (solo si la URL fue >= 50 chars cuando se creó)
 * 2. Si no está en Redis → buscar en MySQL
 * 3. Si está en MySQL y la URL tiene >= 50 chars → cachear en Redis para próximas consultas
 */
@Service
public class GetLinkUseCase implements GetLinkPort {

    private static final int REDIS_CACHE_MIN_LENGTH = 50;

    private final LinkRepositoryPort linkRepository;
    private final LinkCachePort linkCache;

    public GetLinkUseCase(LinkRepositoryPort linkRepository, LinkCachePort linkCache) {
        this.linkRepository = linkRepository;
        this.linkCache = linkCache;
    }

    @Override
    @Async("taskExecutor")
    public CompletableFuture<Link> getLinkByCode(String shortCode) {

        // 1. Intentar desde Redis (puede estar si la URL fue >= 50 chars)
        Optional<Link> cached = linkCache.findLink(shortCode);
        if (cached.isPresent()) {
            return CompletableFuture.completedFuture(cached.get());
        }

        // 2. Buscar en MySQL
        Link link = linkRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new LinkNotFoundException(shortCode));

        // 3. Si la URL tiene >= 50 chars, cachear en Redis para próximas peticiones
        if (link.getOriginalUrl() != null && link.getOriginalUrl().length() >= REDIS_CACHE_MIN_LENGTH) {
            final Link linkToCache = link;
            CompletableFuture.runAsync(() -> linkCache.saveLink(shortCode, linkToCache));
        }

        return CompletableFuture.completedFuture(link);
    }
}
