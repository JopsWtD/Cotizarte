package com.cotizarte.backend.domain.exception;

public class UserAlreadyActiveException extends CotizArteConflictException {
    public UserAlreadyActiveException(String message) {
        super(message);
    }
}
