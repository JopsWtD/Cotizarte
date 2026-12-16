package com.cotizarte.backend.domain.exception;

/**
 * Base para operaciones no permitidas al usuario autenticado
 * (por ejemplo, modificar recursos de otra repostería). GlobalExceptionHandler la traduce a HTTP 403.
 */
public class CotizArteForbiddenException extends RuntimeException {
    public CotizArteForbiddenException(String message) {
        super(message);
    }
}
