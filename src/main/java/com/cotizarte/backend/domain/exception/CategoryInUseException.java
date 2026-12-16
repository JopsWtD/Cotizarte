package com.cotizarte.backend.domain.exception;

public class CategoryInUseException extends CotizArteConflictException {
    public CategoryInUseException(String message) {
        super(message);
    }
}
