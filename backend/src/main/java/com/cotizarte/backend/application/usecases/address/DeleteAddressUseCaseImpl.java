package com.cotizarte.backend.application.usecases.address;

import com.cotizarte.backend.application.port.in.address.IDeleteAddressUseCase;
import com.cotizarte.backend.application.port.out.AddressRepositoryPort;
import com.cotizarte.backend.application.usecases.common.AccessValidator;
import com.cotizarte.backend.domain.exception.AddressNotFoundException;
import com.cotizarte.backend.domain.model.Actor;
import com.cotizarte.backend.domain.model.Address;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * La tabla addresses no tiene columna de estado, por lo que la eliminación es física.
 * Si la dirección está referenciada por un pedido, el adaptador lanza AddressInUseException (409).
 */
@Service
@RequiredArgsConstructor
public class DeleteAddressUseCaseImpl implements IDeleteAddressUseCase {

    private final AddressRepositoryPort addressRepositoryPort;
    private final AccessValidator accessValidator;

    @Override
    @Transactional
    public void deleteAddress(Long id) {

        Actor actor = accessValidator.requireCustomer();

        Address address = addressRepositoryPort.findByIdAndCustomerId(id, actor.id())
                .orElseThrow(() -> new AddressNotFoundException("No existe una dirección con el ID: " + id));

        addressRepositoryPort.delete(address);
    }
}
