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
public class AvailabilitySlot {
    private Long id;
    private Long bakeryId;
    private LocalDateTime startDatetime;
    private LocalDateTime endDatetime;
    private AvailabilitySlotStatus status;
}
