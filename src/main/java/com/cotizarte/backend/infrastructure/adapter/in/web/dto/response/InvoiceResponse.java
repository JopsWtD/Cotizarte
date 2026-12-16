package com.cotizarte.backend.infrastructure.adapter.in.web.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.cotizarte.backend.domain.enums.PaymentStatus;

public record InvoiceResponse(Long id, Long orderId, Long bakeryId, String invoiceNumber, BigDecimal totalAmount,
                              PaymentStatus paymentStatus, LocalDateTime issuedAt, LocalDateTime paidAt,
                              List<InvoiceDetailResponse> details) {}
