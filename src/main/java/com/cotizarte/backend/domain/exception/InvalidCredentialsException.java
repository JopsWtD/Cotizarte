package com.cotizarte.backend.domain.exception;

public class InvalidCredentialsException extends CotizArteUnauthorizedException {
    public InvalidCredentialsException(String message) {
        super(message);
    }
}
