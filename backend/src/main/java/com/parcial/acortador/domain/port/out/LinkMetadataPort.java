package com.parcial.acortador.domain.port.out;

import com.parcial.acortador.domain.model.LinkMetadata;
import java.util.List;
import java.util.Optional;

public interface LinkMetadataPort {

    LinkMetadata save(LinkMetadata metadata);

    Optional<LinkMetadata> findByShortCode(String shortCode);

    List<LinkMetadata> findAll();

    void incrementClickCount(String shortCode);

    void deleteByShortCode(String shortCode);
}
