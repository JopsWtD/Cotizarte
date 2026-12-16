package com.cotizarte.backend.domain.exception;

/**
 * Base para solicitudes que incumplen una regla de negocio. GlobalExceptionHandler la traduce a HTTP 400.
 */
public class CotizArteBadRequestException extends RuntimeException {
    public CotizArteBadRequestException(String message) {
        super(message);
    }
}
