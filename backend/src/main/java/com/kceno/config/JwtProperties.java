package com.kceno.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * @param secret   clave HMAC con la que se firman los tokens (mínimo 32 caracteres)
 * @param duracion cuánto vale un token desde que se emite
 */
@ConfigurationProperties(prefix = "kceno.jwt")
public record JwtProperties(String secret, Duration duracion) {

    public JwtProperties {
        if (secret == null || secret.length() < 32) {
            throw new IllegalArgumentException("kceno.jwt.secret debe tener al menos 32 caracteres");
        }
        if (duracion == null) {
            duracion = Duration.ofHours(24);
        }
    }
}
