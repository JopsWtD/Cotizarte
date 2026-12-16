package com.cotizarte.backend.application.port.in.customer;

import com.cotizarte.backend.domain.model.Customer;
import com.cotizarte.backend.domain.model.User;

public interface ICreateCustomerUseCase {
    Customer createCustomer(User user);
}
