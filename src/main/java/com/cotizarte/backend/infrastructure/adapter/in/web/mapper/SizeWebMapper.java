package com.cotizarte.backend.infrastructure.adapter.in.web.mapper;

import com.cotizarte.backend.domain.model.Size;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.request.SizeRequest;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.SizeResponse;
import org.springframework.stereotype.Component;

@Component
public class SizeWebMapper {

    public Size toDomain(SizeRequest request) {
        return Size.builder().name(request.getName()).weight(request.getWeight()).build();
    }

    public SizeResponse toResponse(Size size) {
        return SizeResponse.builder().id(size.getId()).bakeryId(size.getBakeryId()).name(size.getName())
                .weight(size.getWeight()).active(size.isActive()).build();
    }
}
