package com.cotizarte.backend.infrastructure.security;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Escribe errores de seguridad con el mismo formato de ApiResponse ({message, status, data}).
 * Los mensajes son constantes internas, por lo que no requieren escape JSON.
 */
final class SecurityErrorWriter {

    private SecurityErrorWriter() {
    }

    static void write(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"message\":\"" + message + "\",\"status\":false,\"data\":null}");
    }
}
