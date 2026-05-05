package com.parcial.acortador.application.usecase;

import com.parcial.acortador.domain.exception.LinkNotFoundException;
import com.parcial.acortador.domain.port.in.DeleteLinkPort;
import com.parcial.acortador.domain.port.out.LinkCachePort;
import com.parcial.acortador.domain.port.out.LinkMetadataPort;
import com.parcial.acortador.domain.port.out.LinkRepositoryPort;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

/**
 * Caso de uso: Eliminar un enlace.
 * Borra de MySQL, MongoDB y Redis en paralelo.
 */
@Service
public class DeleteLinkUseCase implements DeleteLinkPort {

    private final LinkRepositoryPort linkRepository;
    private final LinkMetadataPort linkMetadata;
    private final LinkCachePort linkCache;

    public DeleteLinkUseCase(LinkRepositoryPort linkRepository,
                              LinkMetadataPort linkMetadata,
                              LinkCachePort linkCache) {
        this.linkRepository = linkRepository;
        this.linkMetadata = linkMetadata;
        this.linkCache = linkCache;
    }

    @Override
    @Async("taskExecutor")
    public CompletableFuture<Void> deleteLink(String shortCode) {

        // Verificar que existe
        if (!linkRepository.existsByShortCode(shortCode)) {
            throw new LinkNotFoundException(shortCode);
        }

        // Eliminar de las 3 fuentes en paralelo
        CompletableFuture<Void> deleteMysql = CompletableFuture.runAsync(
                () -> linkRepository.deleteByShortCode(shortCode)
        );
        CompletableFuture<Void> deleteMongo = CompletableFuture.runAsync(
                () -> linkMetadata.deleteByShortCode(shortCode)
        );
        CompletableFuture<Void> evictCache = CompletableFuture.runAsync(() -> {
            linkCache.evictLink(shortCode);
            linkCache.evictAllLinks();
        });

        // Esperar a que terminen todos
        CompletableFuture.allOf(deleteMysql, deleteMongo, evictCache).join();

        return CompletableFuture.completedFuture(null);
    }
}
