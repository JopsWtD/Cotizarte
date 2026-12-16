package com.cotizarte.backend.infrastructure.security;

import com.cotizarte.backend.application.port.out.CurrentUserPort;
import com.cotizarte.backend.application.port.out.UserRepositoryPort;
import com.cotizarte.backend.domain.exception.CotizArteUnauthorizedException;
import com.cotizarte.backend.domain.model.Actor;
import com.cotizarte.backend.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

/**
 * Obtiene el actor a partir del subject del JWT validado por Spring Security.
 * Consulta la base de datos para verificar que la cuenta siga activa y tomar el rol vigente.
 */
@Component
@RequiredArgsConstructor
public class CurrentUserAdapter implements CurrentUserPort {

    private static final String UNAUTHENTICATED = "Autenticación requerida o token inválido.";

    private final UserRepositoryPort userRepositoryPort;

    @Override
    public Actor current() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication instanceof JwtAuthenticationToken jwtAuthentication) || !authentication.isAuthenticated()) {
            throw new CotizArteUnauthorizedException(UNAUTHENTICATED);
        }

        Long userId;
        try {
            userId = Long.valueOf(jwtAuthentication.getToken().getSubject());
        } catch (NumberFormatException ex) {
            throw new CotizArteUnauthorizedException(UNAUTHENTICATED);
        }

        User user = userRepositoryPort.findById(userId)
                .orElseThrow(() -> new CotizArteUnauthorizedException(UNAUTHENTICATED));

        if (!user.isActive()) {
            throw new CotizArteUnauthorizedException("La cuenta se encuentra desactivada.");
        }

        return new Actor(user.getId(), user.getRole());
    }
}
