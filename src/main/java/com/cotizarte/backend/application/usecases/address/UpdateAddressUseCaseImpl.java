package com.cotizarte.backend.application.usecases.address;

import com.cotizarte.backend.application.port.in.address.IUpdateAddressUseCase;
import com.cotizarte.backend.application.port.out.AddressRepositoryPort;
import com.cotizarte.backend.application.usecases.common.AccessValidator;
import com.cotizarte.backend.domain.exception.AddressNotFoundException;
import com.cotizarte.backend.domain.model.Actor;
import com.cotizarte.backend.domain.model.Address;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateAddressUseCaseImpl implements IUpdateAddressUseCase {

    private final AddressRepositoryPort addressRepositoryPort;
    private final AccessValidator accessValidator;

    @Override
    @Transactional
    public Address updateAddress(Long id, Address address) {

        Actor actor = accessValidator.requireCustomer();

        Address existingAddress = addressRepositoryPort.findByIdAndCustomerId(id, actor.id())
                .orElseThrow(() -> new AddressNotFoundException("No existe una dirección con el ID: " + id));

        existingAddress.setRawAddress(address.getRawAddress());
        existingAddress.setAlias(address.getAlias());
        existingAddress.setLandmark(address.getLandmark());

        return addressRepositoryPort.save(existingAddress);
    }
}
