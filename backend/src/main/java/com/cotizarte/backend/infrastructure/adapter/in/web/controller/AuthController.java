package com.cotizarte.backend.infrastructure.adapter.in.web.controller;

import com.cotizarte.backend.application.dto.AuthenticationResult;
import com.cotizarte.backend.application.port.in.auth.IAuthenticateUserUseCase;
import com.cotizarte.backend.application.response.ApiResponse;
import com.cotizarte.backend.application.utils.ResponseBuilder;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.request.LoginRequest;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.LoginResponse;
import com.cotizarte.backend.infrastructure.adapter.in.web.mapper.UserWebMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Sesión sin estado: el cierre de sesión consiste en descartar el token en el cliente.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final IAuthenticateUserUseCase authenticateUserUseCase;
    private final UserWebMapper userWebMapper;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {

        AuthenticationResult result = authenticateUserUseCase.authenticate(request.getEmail(), request.getPassword());

        LoginResponse response = LoginResponse.builder()
                .token(result.token())
                .tokenType("Bearer")
                .expiresAt(result.expiresAt())
                .user(userWebMapper.toResponse(result.user()))
                .build();

        return ResponseEntity.ok(ResponseBuilder.successMessage("Inicio de sesión exitoso.", response));
    }
}
