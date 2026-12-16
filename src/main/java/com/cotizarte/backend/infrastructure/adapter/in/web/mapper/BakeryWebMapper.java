package com.cotizarte.backend.infrastructure.adapter.in.web.mapper;

import com.cotizarte.backend.domain.model.Bakery;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.request.BakeryRequest;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.BakeryResponse;
import org.springframework.stereotype.Component;

@Component
public class BakeryWebMapper {

    public Bakery toDomain(BakeryRequest request) {
        return Bakery.builder().name(request.getName()).logo(request.getLogo()).address(request.getAddress())
                .phone(request.getPhone()).description(request.getDescription()).build();
    }

    public BakeryResponse toResponse(Bakery bakery) {
        return BakeryResponse.builder().id(bakery.getId()).adminId(bakery.getAdminId()).name(bakery.getName())
                .logo(bakery.getLogo()).address(bakery.getAddress()).phone(bakery.getPhone())
                .description(bakery.getDescription()).active(bakery.isActive()).build();
    }
}
