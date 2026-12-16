package com.cotizarte.backend.application.port.in.customer;

import com.cotizarte.backend.domain.model.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IRetrieveCustomerUseCase {

    Customer getCustomerById(Long id);

    Page<Customer> search(Pageable pageable);
}
