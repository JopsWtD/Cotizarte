package com.cotizarte.backend.domain.exception;

public class CategoryNotFoundException extends CotizArteNotFoundException {
    public CategoryNotFoundException(String message) {
        super(message);
    }
}
