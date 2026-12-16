package com.cotizarte.backend.infrastructure.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * cotizarte.jwt.secret se lee de la variable de entorno JWT_SECRET (mínimo 32 bytes, HS256).
 */
@ConfigurationProperties(prefix = "cotizarte.jwt")
public record JwtProperties(String secret, long expirationMinutes, String issuer) {
}
