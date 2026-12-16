package com.cotizarte.backend.domain.exception;

public class UserNotFoundException extends CotizArteNotFoundException {
    public UserNotFoundException(String message) {
        super(message);
    }
}
