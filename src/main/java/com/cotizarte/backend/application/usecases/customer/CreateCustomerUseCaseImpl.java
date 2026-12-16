package com.cotizarte.backend.application.usecases.customer;

import com.cotizarte.backend.application.port.in.customer.ICreateCustomerUseCase;
import com.cotizarte.backend.application.port.out.CustomerRepositoryPort;
import com.cotizarte.backend.application.port.out.UserRepositoryPort;
import com.cotizarte.backend.domain.enums.Role;
import com.cotizarte.backend.domain.model.Customer;
import com.cotizarte.backend.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class CreateCustomerUseCaseImpl implements ICreateCustomerUseCase {

private final UserRepositoryPort userRepositoryPort;
private final CustomerRepositoryPort customerRepositoryPort;
private final PasswordEncoder passwordEncoder;

@Override
public Customer createCustomer(User user) {

    if (userRepositoryPort.findByEmail(user.getEmail()).isPresent()) {
        throw new IllegalStateException("Ya existe un usuario con ese email vinculado.");
    }

    user.setPassword(passwordEncoder.encode(user.getPassword()));
    user.setRole(Role.CUSTOMER);
    user.setActive(true);

    User savedUser = userRepositoryPort.save(user);

    Customer customer = new Customer(savedUser);

    return customerRepositoryPort.save(customer);
    }

}
