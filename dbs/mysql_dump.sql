-- ============================================================
-- ACORTADOR DE ENLACES — MySQL Dump
-- Base de datos: url_shortener_db
-- Tabla: links
-- MySQL guarda: enlace original + enlace acortado
-- (imagen y descripción se guardan en MongoDB)
-- ============================================================

CREATE DATABASE IF NOT EXISTS url_shortener_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE url_shortener_db;

DROP TABLE IF EXISTS links;

CREATE TABLE links (
    id BIGINT NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) NOT NULL,
    original_url VARCHAR(2048) NOT NULL,
    short_code VARCHAR(10) NOT NULL,
    short_url VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY UK_short_code (short_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- DATOS DE EJEMPLO (5 registros)
-- ============================================================
INSERT INTO links (created_at, original_url, short_code, short_url) VALUES
('2026-05-01 10:00:00.000000',
 'https://www.youtube.com/channel/UCVByWIUkONsENgqkqiqtGUg/videos?view=0&sort=p&flow=grid',
 'aB3xY9', 'http://localhost:8080/r/aB3xY9'),
('2026-05-01 11:30:00.000000',
 'https://github.com/spring-projects/spring-boot/tree/main/spring-boot-project/spring-boot-starters',
 'cD7wZ2', 'http://localhost:8080/r/cD7wZ2'),
('2026-05-02 09:15:00.000000',
 'https://alistair.cockburn.us/hexagonal-architecture/',
 'eF5vK8', 'http://localhost:8080/r/eF5vK8'),
('2026-05-02 14:45:00.000000',
 'https://www.mongodb.com/developer/languages/java/java-setup-crud-operations/',
 'gH1uM4', 'http://localhost:8080/r/gH1uM4'),
('2026-05-03 16:00:00.000000',
 'https://www.baeldung.com/spring-data-redis-tutorial',
 'iJ9tN6', 'http://localhost:8080/r/iJ9tN6');
