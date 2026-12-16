package com.cotizarte.backend.application.port.in.address;

import com.cotizarte.backend.domain.model.Address;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IRetrieveAddressUseCase {

    Address getOwnAddressById(Long id);

    Page<Address> getOwnAddresses(Pageable pageable);
}
