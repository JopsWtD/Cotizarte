package com.cotizarte.backend.domain.exception;

public class AddressNotFoundException extends CotizArteNotFoundException {
    public AddressNotFoundException(String message) {
        super(message);
    }
}
