package com.cotizarte.backend.infrastructure.adapter.in.web.mapper;

import com.cotizarte.backend.domain.model.Customer;
import com.cotizarte.backend.domain.model.User;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.CustomerResponse;
import org.springframework.stereotype.Component;

@Component
public class CustomerWebMapper {

    public CustomerResponse toResponse(Customer customer) {
        User user = customer.getUser();
        return CustomerResponse.builder().id(user.getId()).email(user.getEmail()).firstName(user.getFirstName())
                .middleName(user.getMiddleName()).surname(user.getSurname()).secondSurname(user.getSecondSurname())
                .phone(user.getPhone()).build();
    }
}
