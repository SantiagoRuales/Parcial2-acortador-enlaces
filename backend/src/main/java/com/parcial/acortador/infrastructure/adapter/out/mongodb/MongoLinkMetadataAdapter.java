package com.parcial.acortador.infrastructure.adapter.out.mongodb;

import com.parcial.acortador.domain.model.LinkMetadata;
import com.parcial.acortador.domain.port.out.LinkMetadataPort;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

// Adaptador MongoDB: guarda imageUrl y description de cada enlace + analytics de clicks
@Component
public class MongoLinkMetadataAdapter implements LinkMetadataPort {

    private final LinkMetadataMongoRepository mongoRepository;

    public MongoLinkMetadataAdapter(LinkMetadataMongoRepository mongoRepository) {
        this.mongoRepository = mongoRepository;
    }

    @Override
    public LinkMetadata save(LinkMetadata metadata) {
        LinkMetadataDocument doc = toDocument(metadata);
        LinkMetadataDocument saved = mongoRepository.save(doc);
        return toDomain(saved);
    }

    @Override
    public Optional<LinkMetadata> findByShortCode(String shortCode) {
        return mongoRepository.findByShortCode(shortCode).map(this::toDomain);
    }

    @Override
    public List<LinkMetadata> findAll() {
        return mongoRepository.findAll()
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void incrementClickCount(String shortCode) {
        mongoRepository.findByShortCode(shortCode).ifPresent(doc -> {
            doc.setClickCount(doc.getClickCount() + 1);
            doc.setLastAccessedAt(LocalDateTime.now());
            mongoRepository.save(doc);
        });
    }

    @Override
    public void deleteByShortCode(String shortCode) {
        mongoRepository.deleteByShortCode(shortCode);
    }

    // ---- Mappers ----

    private LinkMetadataDocument toDocument(LinkMetadata metadata) {
        LinkMetadataDocument doc = new LinkMetadataDocument();
        doc.setId(metadata.getId());
        doc.setShortCode(metadata.getShortCode());
        doc.setImageUrl(metadata.getImageUrl());
        doc.setDescription(metadata.getDescription());
        doc.setClickCount(metadata.getClickCount());
        doc.setCreatedAt(metadata.getCreatedAt());
        doc.setLastAccessedAt(metadata.getLastAccessedAt());
        return doc;
    }

    private LinkMetadata toDomain(LinkMetadataDocument doc) {
        LinkMetadata metadata = new LinkMetadata();
        metadata.setId(doc.getId());
        metadata.setShortCode(doc.getShortCode());
        metadata.setImageUrl(doc.getImageUrl());
        metadata.setDescription(doc.getDescription());
        metadata.setClickCount(doc.getClickCount());
        metadata.setCreatedAt(doc.getCreatedAt());
        metadata.setLastAccessedAt(doc.getLastAccessedAt());
        return metadata;
    }
}
