package com.cotizarte.backend.domain.exception;

public class InactiveUserException extends CotizArteForbiddenException {
    public InactiveUserException(String message) {
        super(message);
    }
}
