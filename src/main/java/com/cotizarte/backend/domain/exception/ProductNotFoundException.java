package com.cotizarte.backend.domain.exception;

public class ProductNotFoundException extends CotizArteNotFoundException {
    public ProductNotFoundException(String message) {
        super(message);
    }
}
