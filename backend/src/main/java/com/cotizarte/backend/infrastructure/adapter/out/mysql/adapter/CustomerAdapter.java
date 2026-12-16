package com.cotizarte.backend.infrastructure.adapter.out.mysql.adapter;

import com.cotizarte.backend.application.port.out.CustomerRepositoryPort;
import com.cotizarte.backend.domain.model.Customer;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.CustomerEntity;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper.CustomerMapper;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.repository.CustomerEntityRepository;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.repository.UserEntityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CustomerAdapter implements CustomerRepositoryPort {

    private final CustomerEntityRepository customerEntityRepository;
    private final UserEntityRepository userEntityRepository;

    /**
     * Customer solo contiene la FK hacia users. Se usa una referencia administrada del usuario
     * (getReferenceById) para que @MapsId derive el ID sin persistir un UserEntity desacoplado.
     */
    @Override
    public Customer save(Customer customer) {
        CustomerEntity customerEntity = customerEntityRepository.findById(customer.getUser().getId())
                .orElseGet(() -> CustomerEntity.builder()
                        .user(userEntityRepository.getReferenceById(customer.getUser().getId()))
                        .build());

        return CustomerMapper.toModel(customerEntityRepository.save(customerEntity));
    }

    @Override
    public Optional<Customer> findById(Long id) {
        return customerEntityRepository.findById(id).map(CustomerMapper::toModel);
    }

    @Override
    public Page<Customer> search(Pageable pageable) {
        return customerEntityRepository.findAll(pageable).map(CustomerMapper::toModel);
    }
}
