package com.cotizarte.backend.domain.exception;

/**
 * Base para duplicados y conflictos de negocio. GlobalExceptionHandler la traduce a HTTP 409.
 */
public class CotizArteConflictException extends RuntimeException {
    public CotizArteConflictException(String message) {
        super(message);
    }
}
