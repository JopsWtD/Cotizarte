package com.cotizarte.backend.infrastructure.adapter.out.mysql.entity;

import com.cotizarte.backend.domain.enums.Role;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="users")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(name="password_hash", nullable = false)
    private String password;

    @Column(name="first_name", nullable = false, length = 40)
    private String firstName;

    @Column(name="middle_name", length=40)
    private String middleName;

    @Column(nullable = false, length = 40)
    private String surname;

    @Column(name = "second_surname", length = 40)
    private String secondSurname;

    @Column(nullable = false, length = 20)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(name="is_active", nullable = false)
    private boolean active;
}
