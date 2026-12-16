package com.cotizarte.backend.application.port.in.address;

import com.cotizarte.backend.domain.model.Address;

public interface IUpdateAddressUseCase {
    Address updateAddress(Long id, Address address);
}
