package com.cotizarte.backend.domain.exception;

public class InvalidPasswordException extends CotizArteBadRequestException {
    public InvalidPasswordException(String message) {
        super(message);
    }
}
