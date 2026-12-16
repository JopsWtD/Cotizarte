package com.cotizarte.backend.application.port.out;

import com.cotizarte.backend.domain.model.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface CustomerRepositoryPort {

    Customer save(Customer customer);

    Optional<Customer> findById(Long id);

    Page<Customer> search(Pageable pageable);

}
