package com.cotizarte.backend.domain.exception;

public class ProductVariantNotFoundException extends CotizArteNotFoundException {
    public ProductVariantNotFoundException(String message) {
        super(message);
    }
}
