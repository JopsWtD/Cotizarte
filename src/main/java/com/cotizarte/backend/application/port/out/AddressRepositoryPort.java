package com.cotizarte.backend.application.port.out;

import com.cotizarte.backend.domain.model.Address;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface AddressRepositoryPort {

    Address save(Address address);

    Optional<Address> findById(Long id);

    Optional<Address> findByIdAndCustomerId(Long id, Long customerId);

    Page<Address> findByCustomerId(Long customerId, Pageable pageable);

    /**
     * Elimina físicamente la dirección.
     *
     * @throws com.cotizarte.backend.domain.exception.AddressInUseException si otra tabla (por ejemplo, orders)
     *         la referencia.
     */
    void delete(Address address);

}
