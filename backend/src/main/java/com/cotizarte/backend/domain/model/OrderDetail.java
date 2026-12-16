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
public class OrderDetail {
    private Long id;
    private Long orderId;
    private Long productVariantId;
    private BigDecimal unitPrice;
    private Integer quantity;
    private Integer unitsPerVariant;
    private BigDecimal finalWeight;
    private BigDecimal subtotal;
}
