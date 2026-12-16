package com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper;

import com.cotizarte.backend.domain.model.Customer;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.CustomerEntity;

public final class CustomerMapper {

    private CustomerMapper() {
    }

    public static Customer toModel(CustomerEntity customerEntity) {

        if (customerEntity == null) return null;

        return Customer.builder().user(UserMapper.toModel(customerEntity.getUser())).build();
    }

}
