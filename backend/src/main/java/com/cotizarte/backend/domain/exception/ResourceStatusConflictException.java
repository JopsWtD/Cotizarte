package com.cotizarte.backend.domain.exception;

public class ResourceStatusConflictException extends CotizArteConflictException {
    public ResourceStatusConflictException(String message) {
        super(message);
    }
}
