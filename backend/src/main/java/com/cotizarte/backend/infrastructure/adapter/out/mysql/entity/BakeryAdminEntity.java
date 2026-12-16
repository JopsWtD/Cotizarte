package com.cotizarte.backend.infrastructure.adapter.out.mysql.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "bakery_admins")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@ToString(exclude = "user")
public class BakeryAdminEntity {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private UserEntity user;
}
