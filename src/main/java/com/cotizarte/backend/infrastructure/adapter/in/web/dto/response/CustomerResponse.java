package com.cotizarte.backend.infrastructure.adapter.in.web.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor

public class CustomerResponse {

    private Long id;

    private String email;

    private String firstName;

    private String middleName;

    private String surname;

    private String secondSurname;

    private String phone;

}
