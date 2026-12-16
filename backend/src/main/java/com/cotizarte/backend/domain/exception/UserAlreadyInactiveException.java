package com.cotizarte.backend.domain.exception;

public class UserAlreadyInactiveException extends CotizArteConflictException {
    public UserAlreadyInactiveException(String message) {
        super(message);
    }
}
