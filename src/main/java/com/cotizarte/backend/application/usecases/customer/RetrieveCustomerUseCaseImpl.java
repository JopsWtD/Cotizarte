package com.cotizarte.backend.application.usecases.customer;

import com.cotizarte.backend.application.port.in.customer.IRetrieveCustomerUseCase;
import com.cotizarte.backend.application.port.out.CustomerRepositoryPort;
import com.cotizarte.backend.domain.exception.CustomerNotFoundException;
import com.cotizarte.backend.domain.model.Customer;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RetrieveCustomerUseCaseImpl implements IRetrieveCustomerUseCase {

    private final CustomerRepositoryPort customerRepositoryPort;

    @Override
    public Customer getCustomerById(Long id) {
        return customerRepositoryPort.findById(id).orElseThrow(() -> new CustomerNotFoundException("No existe un cliente con el ID: "+id));
    }

    @Override
    public Page<Customer> search(Pageable pageable) {
        return customerRepositoryPort.search(pageable);
    }
}
