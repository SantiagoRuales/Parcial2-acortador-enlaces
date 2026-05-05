package com.parcial.acortador.infrastructure.adapter.out.mysql;

import com.parcial.acortador.domain.model.Link;
import com.parcial.acortador.domain.port.out.LinkRepositoryPort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class MysqlLinkAdapter implements LinkRepositoryPort {

    private final LinkJpaRepository jpaRepository;

    public MysqlLinkAdapter(LinkJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Link save(Link link) {
        LinkEntity entity = toEntity(link);
        LinkEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Link> findByShortCode(String shortCode) {
        return jpaRepository.findByShortCode(shortCode).map(this::toDomain);
    }

    @Override
    public List<Link> findAll() {
        return jpaRepository.findAll()
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsByShortCode(String shortCode) {
        return jpaRepository.existsByShortCode(shortCode);
    }

    @Override
    @Transactional
    public void deleteByShortCode(String shortCode) {
        jpaRepository.deleteByShortCode(shortCode);
    }

    // ---- Mappers ----
    // MySQL solo guarda: originalUrl, shortCode, shortUrl, createdAt
    // imageUrl y description se guardan en MongoDB

    private LinkEntity toEntity(Link link) {
        LinkEntity entity = new LinkEntity();
        entity.setId(link.getId());
        entity.setOriginalUrl(link.getOriginalUrl());
        entity.setShortCode(link.getShortCode());
        entity.setShortUrl(link.getShortUrl());
        entity.setCreatedAt(link.getCreatedAt());
        return entity;
    }

    private Link toDomain(LinkEntity entity) {
        // imageUrl y description vendrán de MongoDB cuando se enriquezca el objeto
        return new Link(
                entity.getId(),
                entity.getOriginalUrl(),
                entity.getShortCode(),
                entity.getShortUrl(),
                null,   // imageUrl → viene de MongoDB
                null,   // description → viene de MongoDB
                entity.getCreatedAt()
        );
    }
}
