package com.cotizarte.backend.domain.exception;

public class CustomerNotFoundException extends CotizArteNotFoundException {
    public CustomerNotFoundException(String message) {
        super(message);
    }
}
