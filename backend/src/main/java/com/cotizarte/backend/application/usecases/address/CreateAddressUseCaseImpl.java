package com.cotizarte.backend.application.usecases.address;

import com.cotizarte.backend.application.port.in.address.ICreateAddressUseCase;
import com.cotizarte.backend.application.port.out.AddressRepositoryPort;
import com.cotizarte.backend.application.usecases.common.AccessValidator;
import com.cotizarte.backend.domain.model.Actor;
import com.cotizarte.backend.domain.model.Address;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateAddressUseCaseImpl implements ICreateAddressUseCase {

    private final AddressRepositoryPort addressRepositoryPort;
    private final AccessValidator accessValidator;

    @Override
    @Transactional
    public Address createAddress(Address address) {

        Actor actor = accessValidator.requireCustomer();

        Address addressToSave = address.toBuilder()
                .id(null)
                .customerId(actor.id())
                .build();

        return addressRepositoryPort.save(addressToSave);
    }
}
