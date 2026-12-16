package com.cotizarte.backend.infrastructure.adapter.in.web.dto.response;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SizeResponse {

    private Long id;

    private Long bakeryId;

    private String name;

    private BigDecimal weight;

    private boolean active;
}
