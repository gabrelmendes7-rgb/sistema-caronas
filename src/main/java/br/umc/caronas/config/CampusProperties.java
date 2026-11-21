package br.umc.caronas.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Dados do campus lidos de application.properties (prefixo app.campus).
 */
@ConfigurationProperties(prefix = "app.campus")
public record CampusProperties(String nome, double latitude, double longitude, double raioMetros) {
}
