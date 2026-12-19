package com.kceno.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/** Orígenes desde los que el front de Angular puede llamar a la API. */
@ConfigurationProperties(prefix = "kceno.cors")
public record CorsProperties(List<String> origenesPermitidos) {
}
