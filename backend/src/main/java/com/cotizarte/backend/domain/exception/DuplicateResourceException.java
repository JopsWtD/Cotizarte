package com.cotizarte.backend.domain.exception;

public class DuplicateResourceException extends CotizArteConflictException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
