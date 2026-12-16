package com.cotizarte.backend.infrastructure.adapter.out.mysql.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="customers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "user")
@Builder(toBuilder = true)

public class CustomerEntity {

    @Id
    @Column(name="user_id")
    private Long userId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="user_id")
    private UserEntity user;
}
