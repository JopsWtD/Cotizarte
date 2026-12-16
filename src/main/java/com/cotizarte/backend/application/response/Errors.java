package com.cotizarte.backend.application.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Errors {

    private String field;

    private String errorMessage;

}