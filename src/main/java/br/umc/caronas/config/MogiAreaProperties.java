package br.umc.caronas.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Retangulo aproximado do municipio de Mogi das Cruzes (prefixo app.mogi).
 */
@ConfigurationProperties(prefix = "app.mogi")
public record MogiAreaProperties(double latMin, double latMax, double lngMin, double lngMax) {
}
