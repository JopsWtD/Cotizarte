package com.cotizarte.backend.infrastructure.adapter.in.web.dto.response;

import java.math.BigDecimal;

public record InvoiceDetailResponse(Long id, Long productVariantId, String description, Integer quantity, BigDecimal unitPrice, BigDecimal subtotal) {}
