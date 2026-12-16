package com.cotizarte.backend.domain.exception;

/**
 * Base para fallos de autenticación. GlobalExceptionHandler la traduce a HTTP 401.
 */
public class CotizArteUnauthorizedException extends RuntimeException {
    public CotizArteUnauthorizedException(String message) {
        super(message);
    }
}
