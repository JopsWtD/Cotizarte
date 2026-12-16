package com.cotizarte.backend.infrastructure.adapter.in.web.dto.response;

import java.math.BigDecimal;

public record OrderDetailResponse(Long id, Long productVariantId, BigDecimal unitPrice,
                                  Integer quantity, Integer unitsPerVariant, BigDecimal finalWeight,
                                  BigDecimal subtotal) {}
