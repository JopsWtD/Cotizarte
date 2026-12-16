package com.cotizarte.backend.domain.exception;

public class EmailAlreadyExistsException extends CotizArteConflictException {
    public EmailAlreadyExistsException(String message) {
        super(message);
    }
}
