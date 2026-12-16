package com.cotizarte.backend.domain.exception;

public class RecipeNotAvailableException extends CotizArteBadRequestException {
    public RecipeNotAvailableException(String message) {
        super(message);
    }
}
