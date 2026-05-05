package com.parcial.acortador.application.usecase;

import com.parcial.acortador.domain.model.Link;
import com.parcial.acortador.domain.port.in.RedirectLinkPort;
import com.parcial.acortador.domain.port.out.LinkCachePort;
import com.parcial.acortador.domain.port.out.LinkMetadataPort;
import com.parcial.acortador.domain.port.out.LinkRepositoryPort;
import com.parcial.acortador.domain.exception.LinkNotFoundException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * Caso de uso: Redireccionar a la URL original y contar el click (CONCURRENCIA con @Async).
 *
 * Flujo:
 * 1. Buscar link en Redis (si la URL tiene >= 50 chars puede estar cacheada)
 * 2. Si no está → buscar en MySQL
 * 3. Incrementar contador en MongoDB (async, no bloquea la redirección)
 * 4. Retornar URL original para redirect 302
 */
@Service
public class RedirectLinkUseCase implements RedirectLinkPort {

    private static final int REDIS_CACHE_MIN_LENGTH = 50;

    private final LinkRepositoryPort linkRepository;
    private final LinkCachePort linkCache;
    private final LinkMetadataPort linkMetadata;

    public RedirectLinkUseCase(LinkRepositoryPort linkRepository,
                                LinkCachePort linkCache,
                                LinkMetadataPort linkMetadata) {
        this.linkRepository = linkRepository;
        this.linkCache = linkCache;
        this.linkMetadata = linkMetadata;
    }

    @Override
    @Async("taskExecutor")
    public CompletableFuture<Link> redirectAndCount(String shortCode) {

        // 1. Buscar en Redis primero
        Optional<Link> cached = linkCache.findLink(shortCode);
        Link link;

        if (cached.isPresent()) {
            link = cached.get();
        } else {
            // 2. Buscar en MySQL
            link = linkRepository.findByShortCode(shortCode)
                    .orElseThrow(() -> new LinkNotFoundException(shortCode));

            // Cachear si URL >= 50 chars
            if (link.getOriginalUrl() != null && link.getOriginalUrl().length() >= REDIS_CACHE_MIN_LENGTH) {
                final Link linkToCache = link;
                CompletableFuture.runAsync(() -> linkCache.saveLink(shortCode, linkToCache));
            }
        }

        // 3. Incrementar contador en MongoDB de forma asíncrona (no bloquea la redirección)
        final String code = shortCode;
        CompletableFuture.runAsync(() -> linkMetadata.incrementClickCount(code));

        return CompletableFuture.completedFuture(link);
    }
}
