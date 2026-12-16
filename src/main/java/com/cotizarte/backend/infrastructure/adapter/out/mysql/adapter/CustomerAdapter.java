package com.cotizarte.backend.infrastructure.adapter.out.mysql.adapter;

import com.cotizarte.backend.application.port.out.CustomerRepositoryPort;
import com.cotizarte.backend.domain.model.Customer;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.CustomerEntity;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper.CustomerMapper;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.repository.CustomerEntityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@RequiredArgsConstructor
@Repository
public class CustomerAdapter implements CustomerRepositoryPort {

    private final CustomerEntityRepository customerEntityRepository;

    @Override
    public Customer save(Customer customer) {
        CustomerEntity customerEntity = CustomerMapper.toEntity(customer);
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
