package com.parcial.acortador.infrastructure.adapter.out.mongodb;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositorio Spring Data MongoDB para metadatos de enlaces.
 */
@Repository
public interface LinkMetadataMongoRepository extends MongoRepository<LinkMetadataDocument, String> {

    Optional<LinkMetadataDocument> findByShortCode(String shortCode);

    void deleteByShortCode(String shortCode);
}
