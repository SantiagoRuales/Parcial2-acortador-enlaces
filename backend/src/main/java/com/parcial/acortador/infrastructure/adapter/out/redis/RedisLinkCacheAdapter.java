package com.parcial.acortador.infrastructure.adapter.out.redis;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.parcial.acortador.domain.model.Link;
import com.parcial.acortador.domain.port.out.LinkCachePort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

/**
 * Adaptador secundario (driven) que implementa LinkCachePort usando Redis.
 *
 * Claves Redis utilizadas:
 * - link:{shortCode}     → datos de un enlace individual (TTL: 5 min)
 * - links:all            → lista completa de enlaces (TTL: 5 min)
 */
@Component
public class RedisLinkCacheAdapter implements LinkCachePort {

    private static final String LINK_KEY_PREFIX = "link:";
    private static final String ALL_LINKS_KEY = "links:all";

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.cache.ttl}")
    private long cacheTtlSeconds;

    public RedisLinkCacheAdapter(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    @Override
    public void saveLink(String shortCode, Link link) {
        try {
            String json = objectMapper.writeValueAsString(link);
            redisTemplate.opsForValue().set(
                    LINK_KEY_PREFIX + shortCode,
                    json,
                    Duration.ofSeconds(cacheTtlSeconds)
            );
        } catch (Exception e) {
            // No se interrumpe el flujo si Redis falla
            System.err.println("[Redis] Error al guardar link en caché: " + e.getMessage());
        }
    }

    @Override
    public Optional<Link> findLink(String shortCode) {
        try {
            String json = redisTemplate.opsForValue().get(LINK_KEY_PREFIX + shortCode);
            if (json != null) {
                return Optional.of(objectMapper.readValue(json, Link.class));
            }
        } catch (Exception e) {
            System.err.println("[Redis] Error al leer link desde caché: " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public void saveAllLinks(List<Link> links) {
        try {
            String json = objectMapper.writeValueAsString(links);
            redisTemplate.opsForValue().set(
                    ALL_LINKS_KEY,
                    json,
                    Duration.ofSeconds(cacheTtlSeconds)
            );
        } catch (Exception e) {
            System.err.println("[Redis] Error al guardar lista en caché: " + e.getMessage());
        }
    }

    @Override
    public Optional<List<Link>> findAllLinks() {
        try {
            String json = redisTemplate.opsForValue().get(ALL_LINKS_KEY);
            if (json != null) {
                List<Link> links = objectMapper.readValue(json, new TypeReference<List<Link>>() {});
                return Optional.of(links);
            }
        } catch (Exception e) {
            System.err.println("[Redis] Error al leer lista desde caché: " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public void evictLink(String shortCode) {
        redisTemplate.delete(LINK_KEY_PREFIX + shortCode);
    }

    @Override
    public void evictAllLinks() {
        redisTemplate.delete(ALL_LINKS_KEY);
    }
}
