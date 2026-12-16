package com.cotizarte.backend.infrastructure.adapter.in.web.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BakeryResponse {

    private Long id;

    private Long adminId;

    private String name;

    private String logo;

    private String address;

    private String phone;

    private String description;

    private boolean active;
}
