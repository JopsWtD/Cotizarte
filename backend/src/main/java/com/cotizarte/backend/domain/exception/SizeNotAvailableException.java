package com.cotizarte.backend.domain.exception;

public class SizeNotAvailableException extends CotizArteBadRequestException {
    public SizeNotAvailableException(String message) {
        super(message);
    }
}
