package com.cotizarte.backend.infrastructure.adapter.in.web.mapper;

import com.cotizarte.backend.domain.model.Address;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.request.AddressRequest;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.AddressResponse;
import org.springframework.stereotype.Component;

@Component
public class AddressWebMapper {

    public Address toDomain(AddressRequest request) {
        return Address.builder().rawAddress(request.getRawAddress()).alias(request.getAlias())
                .landmark(request.getLandmark()).build();
    }

    public AddressResponse toResponse(Address address) {
        return AddressResponse.builder().id(address.getId()).customerId(address.getCustomerId())
                .rawAddress(address.getRawAddress()).alias(address.getAlias()).landmark(address.getLandmark()).build();
    }
}
