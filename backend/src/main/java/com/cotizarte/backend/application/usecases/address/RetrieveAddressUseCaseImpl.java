package com.cotizarte.backend.application.usecases.address;

import com.cotizarte.backend.application.port.in.address.IRetrieveAddressUseCase;
import com.cotizarte.backend.application.port.out.AddressRepositoryPort;
import com.cotizarte.backend.application.usecases.common.AccessValidator;
import com.cotizarte.backend.domain.exception.AddressNotFoundException;
import com.cotizarte.backend.domain.model.Actor;
import com.cotizarte.backend.domain.model.Address;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RetrieveAddressUseCaseImpl implements IRetrieveAddressUseCase {

    private final AddressRepositoryPort addressRepositoryPort;
    private final AccessValidator accessValidator;

    @Override
    public Address getOwnAddressById(Long id) {
        Actor actor = accessValidator.requireCustomer();
        return addressRepositoryPort.findByIdAndCustomerId(id, actor.id())
                .orElseThrow(() -> new AddressNotFoundException("No existe una dirección con el ID: " + id));
    }

    @Override
    public Page<Address> getOwnAddresses(Pageable pageable) {
        Actor actor = accessValidator.requireCustomer();
        return addressRepositoryPort.findByCustomerId(actor.id(), pageable);
    }
}
