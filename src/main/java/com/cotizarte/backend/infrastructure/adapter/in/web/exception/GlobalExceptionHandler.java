package com.cotizarte.backend.infrastructure.adapter.in.web.exception;

import com.cotizarte.backend.application.response.ApiResponse;
import com.cotizarte.backend.application.response.ErrorResponse;
import com.cotizarte.backend.application.response.Errors;
import com.cotizarte.backend.application.utils.ResponseBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<ErrorResponse>> handleValidationExceptions(
            MethodArgumentNotValidException ex) {

        List<Errors> errorsList = new ArrayList<>();

        ex.getBindingResult().getAllErrors().forEach(error -> {

            String fieldName = error instanceof FieldError fieldError
                    ? fieldError.getField()
                    : error.getObjectName();

            errorsList.add(Errors.builder()
                    .field(fieldName)
                    .errorMessage(error.getDefaultMessage())
                    .build());
        });

        ErrorResponse errorResponse = ErrorResponse.builder()
                .message("Validación fallida")
                .errors(errorsList)
                .build();

        ApiResponse<ErrorResponse> apiResponse =
                ApiResponse.<ErrorResponse>builder()
                        .message("Bad Request")
                        .status(false)
                        .data(errorResponse)
                        .build();

        return ResponseEntity.badRequest().body(apiResponse);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotReadable(
            HttpMessageNotReadableException ex) {

        ApiResponse<Void> apiResponse = ResponseBuilder.errorMessage(
                "El cuerpo de la solicitud está vacío o contiene datos inválidos."
        );

        return ResponseEntity.badRequest().body(apiResponse);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpectedException(
            Exception ex, WebRequest request) {

        String path = request.getDescription(false);

        log.error("Excepción inesperada en: {}", path, ex);

        ApiResponse<Void> apiResponse = ResponseBuilder.errorMessage(
                "No se pudo completar la operación. Por favor, " +
                        "intente más tarde o comuníquese con el administrador del sistema."
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(apiResponse);
    }
}