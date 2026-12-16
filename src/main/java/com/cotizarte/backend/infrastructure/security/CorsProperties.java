package com.cotizarte.backend.infrastructure.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "cotizarte.cors")
public record CorsProperties(List<String> allowedOrigins) {
}
