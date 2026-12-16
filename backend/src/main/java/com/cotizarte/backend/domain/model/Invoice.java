package com.cotizarte.backend.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.cotizarte.backend.domain.enums.*;
import lombok.*;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class Invoice {
    private Long id;
    private Long orderId;
    private Long bakeryId;
    private String invoiceNumber;
    private BigDecimal totalAmount;
    private PaymentStatus paymentStatus;
    private LocalDateTime issuedAt;
    private LocalDateTime paidAt;
    private List<InvoiceDetail> details;
}
