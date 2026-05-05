package com.parcial.acortador.application.usecase;

import com.parcial.acortador.domain.model.Link;
import com.parcial.acortador.domain.model.LinkMetadata;
import com.parcial.acortador.domain.port.in.CreateShortLinkPort;
import com.parcial.acortador.domain.port.out.LinkCachePort;
import com.parcial.acortador.domain.port.out.LinkMetadataPort;
import com.parcial.acortador.domain.port.out.LinkRepositoryPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;
import java.util.concurrent.CompletableFuture;

@Service
public class CreateShortLinkUseCase implements CreateShortLinkPort {

    private static final int REDIS_CACHE_MIN_LENGTH = 50;
    private static final String CHARACTERS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int CODE_LENGTH = 6;

    private final LinkRepositoryPort linkRepository;
    private final LinkMetadataPort linkMetadata;
    private final LinkCachePort linkCache;

    @Value("${app.base-url}")
    private String baseUrl;

    public CreateShortLinkUseCase(LinkRepositoryPort linkRepository,
                                   LinkMetadataPort linkMetadata,
                                   LinkCachePort linkCache) {
        this.linkRepository = linkRepository;
        this.linkMetadata = linkMetadata;
        this.linkCache = linkCache;
    }

    @Override
    @Async("taskExecutor")
    public CompletableFuture<Link> createShortLink(String originalUrl, String imageUrl, String description) {

        String shortCode = generateUniqueCode();

        // Objeto de dominio completo (para retornar al frontend con todos los datos)
        Link link = new Link(
                null,
                originalUrl.trim(),
                shortCode,
                baseUrl + shortCode,
                imageUrl,
                description,
                LocalDateTime.now()
        );

        // MySQL guarda: originalUrl + shortUrl (sin imagen ni descripción)
        Link savedLink = linkRepository.save(link);

        // MongoDB guarda: imageUrl + description (async — no bloquea la respuesta)
        final String imgUrl = imageUrl;
        final String desc = description;
        CompletableFuture.runAsync(() -> {
            LinkMetadata metadata = new LinkMetadata(shortCode, imgUrl, desc);
            linkMetadata.save(metadata);
        });

        // Redis: solo cachea si la URL tiene >= 50 caracteres (async)
        if (originalUrl.trim().length() >= REDIS_CACHE_MIN_LENGTH) {
            final Link linkToCache = new Link(
                    savedLink.getId(), originalUrl.trim(), shortCode,
                    savedLink.getShortUrl(), imageUrl, description, savedLink.getCreatedAt()
            );
            CompletableFuture.runAsync(() -> linkCache.saveLink(shortCode, linkToCache));
        }

        // Invalida caché de lista completa (async)
        CompletableFuture.runAsync(() -> linkCache.evictAllLinks());

        // Retorna el objeto completo con imagen y descripción al frontend
        Link fullLink = new Link(
                savedLink.getId(), originalUrl.trim(), shortCode,
                savedLink.getShortUrl(), imageUrl, description, savedLink.getCreatedAt()
        );
        return CompletableFuture.completedFuture(fullLink);
    }

    private synchronized String generateUniqueCode() {
        Random random = new Random();
        String code;
        do {
            StringBuilder sb = new StringBuilder(CODE_LENGTH);
            for (int i = 0; i < CODE_LENGTH; i++) {
                sb.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
            }
            code = sb.toString();
        } while (linkRepository.existsByShortCode(code));
        return code;
    }
}
