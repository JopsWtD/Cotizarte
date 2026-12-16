package com.cotizarte.backend.domain.exception;

public class InvalidProductVariantException extends CotizArteBadRequestException {
    public InvalidProductVariantException(String message) {
        super(message);
    }
}
