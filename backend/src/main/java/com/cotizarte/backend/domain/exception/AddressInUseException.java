package com.cotizarte.backend.domain.exception;

public class AddressInUseException extends CotizArteConflictException {
    public AddressInUseException(String message) {
        super(message);
    }
}
