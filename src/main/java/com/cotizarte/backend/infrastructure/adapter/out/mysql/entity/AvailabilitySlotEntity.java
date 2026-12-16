package com.cotizarte.backend.infrastructure.adapter.out.mysql.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.cotizarte.backend.domain.enums.*;
import lombok.*;
import jakarta.persistence.*;

@Entity
@Table(name = "availability_slots")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilitySlotEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "bakery_id", nullable = false)
    private Long bakeryId;

    @Column(name = "start_datetime", nullable = false)
    private LocalDateTime startDatetime;

    @Column(name = "end_datetime", nullable = false)
    private LocalDateTime endDatetime;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AvailabilitySlotStatus status;
}
