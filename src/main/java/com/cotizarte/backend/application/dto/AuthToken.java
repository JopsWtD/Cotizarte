package com.cotizarte.backend.application.dto;

import java.time.Instant;

public record AuthToken(String token, Instant expiresAt) {
}
