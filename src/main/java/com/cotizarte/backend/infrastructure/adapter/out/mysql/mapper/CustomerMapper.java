package com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper;

import com.cotizarte.backend.application.port.out.UserRepositoryPort;
import com.cotizarte.backend.domain.model.Customer;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.CustomerEntity;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.UserEntity;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CustomerMapper {

    private final UserRepositoryPort userRepositoryPort;

    public static CustomerEntity toEntity(Customer customer) {

        if (customer == null) return null;

        return CustomerEntity.builder().user(UserMapper.toEntity(customer.getUser())).build();
    }

    public static Customer toModel(CustomerEntity customerEntity) {

        if (customerEntity == null) return null;

        return Customer.builder().user(UserMapper.toModel(customerEntity.getUser())).build();
    }

}
