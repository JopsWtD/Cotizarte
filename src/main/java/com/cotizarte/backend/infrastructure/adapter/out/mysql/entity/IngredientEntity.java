package com.cotizarte.backend.infrastructure.adapter.out.mysql.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.cotizarte.backend.domain.enums.*;
import lombok.*;
import jakarta.persistence.*;

@Entity
@Table(name = "ingredients")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IngredientEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "bakery_id", nullable = false)
    private Long bakeryId;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "measurement_unit", nullable = false)
    private MeasurementUnit measurementUnit;

    @Column(name = "grams_per_unit", nullable = true, precision = 6, scale = 2)
    private BigDecimal gramsPerUnit;

    @Column(name = "stock", nullable = false, precision = 10, scale = 4)
    private BigDecimal stock;

    @Column(name = "is_active", nullable = false)
    private boolean active;
}
