package com.cotizarte.backend.application.usecases.customer;

import com.cotizarte.backend.application.port.in.customer.ICreateCustomerUseCase;
import com.cotizarte.backend.application.port.out.CustomerRepositoryPort;
import com.cotizarte.backend.application.port.out.UserRepositoryPort;
import com.cotizarte.backend.domain.enums.Role;
import com.cotizarte.backend.domain.exception.EmailAlreadyExistsException;
import com.cotizarte.backend.domain.model.Customer;
import com.cotizarte.backend.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateCustomerUseCaseImpl implements ICreateCustomerUseCase {

    private final UserRepositoryPort userRepositoryPort;
    private final CustomerRepositoryPort customerRepositoryPort;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public Customer createCustomer(User user) {

        String email = user.getEmail().trim();

        if (userRepositoryPort.existsByEmail(email)) {
            throw new EmailAlreadyExistsException("Ya existe un usuario registrado con el correo: " + email);
        }

        User userToSave = user.toBuilder()
                .id(null)
                .email(email)
                .password(passwordEncoder.encode(user.getPassword()))
                .role(Role.CUSTOMER)
                .active(true)
                .build();

        User savedUser = userRepositoryPort.save(userToSave);

        return customerRepositoryPort.save(Customer.builder().user(savedUser).build());
    }
}
