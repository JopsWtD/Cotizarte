package com.cotizarte.backend.domain.exception;

/**
 * Base para recursos inexistentes. GlobalExceptionHandler la traduce a HTTP 404.
 */
public class CotizArteNotFoundException extends RuntimeException {
    public CotizArteNotFoundException(String message) {
        super(message);
    }
}
