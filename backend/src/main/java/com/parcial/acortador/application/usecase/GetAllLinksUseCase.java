package com.parcial.acortador.application.usecase;

import com.parcial.acortador.domain.model.Link;
import com.parcial.acortador.domain.model.LinkMetadata;
import com.parcial.acortador.domain.port.in.GetAllLinksPort;
import com.parcial.acortador.domain.port.out.LinkCachePort;
import com.parcial.acortador.domain.port.out.LinkMetadataPort;
import com.parcial.acortador.domain.port.out.LinkRepositoryPort;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
public class GetAllLinksUseCase implements GetAllLinksPort {

    private final LinkRepositoryPort linkRepository;
    private final LinkMetadataPort linkMetadata;
    private final LinkCachePort linkCache;

    public GetAllLinksUseCase(LinkRepositoryPort linkRepository,
                               LinkMetadataPort linkMetadata,
                               LinkCachePort linkCache) {
        this.linkRepository = linkRepository;
        this.linkMetadata = linkMetadata;
        this.linkCache = linkCache;
    }

    @Override
    @Async("taskExecutor")
    public CompletableFuture<List<Link>> getAllLinks() {

        // 1. Intentar desde caché Redis
        Optional<List<Link>> cached = linkCache.findAllLinks();
        if (cached.isPresent() && !cached.get().isEmpty()
                && cached.get().get(0).getImageUrl() != null) {
            return CompletableFuture.completedFuture(cached.get());
        }

        // 2. Obtener enlaces desde MySQL (originalUrl + shortUrl)
        List<Link> linksFromMysql = linkRepository.findAll();

        // 3. Obtener imagen y descripción desde MongoDB
        List<LinkMetadata> allMetadata = linkMetadata.findAll();
        Map<String, LinkMetadata> metadataMap = allMetadata.stream()
                .collect(Collectors.toMap(LinkMetadata::getShortCode, m -> m, (a, b) -> a));

        // 4. Combinar MySQL + MongoDB en objetos Link completos
        List<Link> enrichedLinks = linksFromMysql.stream().map(link -> {
            LinkMetadata meta = metadataMap.get(link.getShortCode());
            String imgUrl = meta != null ? meta.getImageUrl() : null;
            String desc = meta != null ? meta.getDescription() : null;
            return new Link(
                    link.getId(),
                    link.getOriginalUrl(),
                    link.getShortCode(),
                    link.getShortUrl(),
                    imgUrl,
                    desc,
                    link.getCreatedAt()
            );
        }).collect(Collectors.toList());

        // 5. Guardar lista enriquecida en Redis (async)
        if (!enrichedLinks.isEmpty()) {
            CompletableFuture.runAsync(() -> linkCache.saveAllLinks(enrichedLinks));
        }

        return CompletableFuture.completedFuture(enrichedLinks);
    }
}
