package com.cotizarte.backend.application.port.in.address;

import com.cotizarte.backend.domain.model.Address;

public interface ICreateAddressUseCase {

    /** Crea la dirección para el cliente autenticado. */
    Address createAddress(Address address);
}
