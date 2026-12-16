package com.cotizarte.backend.infrastructure.adapter.out.mysql.adapter;

import com.cotizarte.backend.application.port.out.AddressRepositoryPort;
import com.cotizarte.backend.domain.exception.AddressInUseException;
import com.cotizarte.backend.domain.model.Address;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper.AddressMapper;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.repository.AddressEntityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class AddressAdapter implements AddressRepositoryPort {

    private final AddressEntityRepository addressEntityRepository;

    @Override
    public Address save(Address address) {
        return AddressMapper.toModel(addressEntityRepository.save(AddressMapper.toEntity(address)));
    }

    @Override
    public Optional<Address> findById(Long id) {
        return addressEntityRepository.findById(id).map(AddressMapper::toModel);
    }

    @Override
    public Optional<Address> findByIdAndCustomerId(Long id, Long customerId) {
        return addressEntityRepository.findByIdAndCustomerId(id, customerId).map(AddressMapper::toModel);
    }

    @Override
    public Page<Address> findByCustomerId(Long customerId, Pageable pageable) {
        return addressEntityRepository.findByCustomerId(customerId, pageable).map(AddressMapper::toModel);
    }

    @Override
    public void delete(Address address) {
        try {
            addressEntityRepository.deleteById(address.getId());
            addressEntityRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new AddressInUseException("No se puede eliminar la dirección porque está asociada a pedidos.");
        }
    }
}
