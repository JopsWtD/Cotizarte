package com.cotizarte.backend.application.dto;

import com.cotizarte.backend.domain.model.User;

import java.time.Instant;

public record AuthenticationResult(String token, Instant expiresAt, User user) {
}
