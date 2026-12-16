package com.cotizarte.backend.infrastructure.adapter.in.web.exception;

import com.cotizarte.backend.application.response.ApiResponse;
import com.cotizarte.backend.application.response.ErrorResponse;
import com.cotizarte.backend.application.response.Errors;
import com.cotizarte.backend.application.utils.ResponseBuilder;
import com.cotizarte.backend.domain.exception.CotizArteBadRequestException;
import com.cotizarte.backend.domain.exception.CotizArteConflictException;
import com.cotizarte.backend.domain.exception.CotizArteForbiddenException;
import com.cotizarte.backend.domain.exception.CotizArteNotFoundException;
import com.cotizarte.backend.domain.exception.CotizArteUnauthorizedException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.ArrayList;
import java.util.List;

/**
 * Único mecanismo de traducción de excepciones a HTTP para todo el backend.
 * Las excepciones de negocio deben extender una de las bases CotizArte*:
 * 400 BadRequest, 401 Unauthorized, 403 Forbidden, 404 NotFound, 409 Conflict.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ---------- Validación y formato de la solicitud (400)

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<ErrorResponse>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        return ResponseEntity.badRequest().body(validationResponse(ex));
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<ApiResponse<ErrorResponse>> handleBindException(BindException ex) {
        return ResponseEntity.badRequest().body(validationResponse(ex));
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodValidation(HandlerMethodValidationException ex) {
        return ResponseEntity.badRequest().body(ResponseBuilder.errorMessage("Los parámetros de la solicitud no son válidos."));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotReadable(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest().body(ResponseBuilder.errorMessage(
                "El cuerpo de la solicitud está vacío o contiene datos inválidos."));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Void>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return ResponseEntity.badRequest().body(ResponseBuilder.errorMessage(
                "El valor del parámetro '" + ex.getName() + "' no es válido."));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponse<Void>> handleMissingParameter(MissingServletRequestParameterException ex) {
        return ResponseEntity.badRequest().body(ResponseBuilder.errorMessage(
                "Falta el parámetro obligatorio '" + ex.getParameterName() + "'."));
    }

    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<ApiResponse<Void>> handlePropertyReference(PropertyReferenceException ex) {
        return ResponseEntity.badRequest().body(ResponseBuilder.errorMessage(
                "No se puede ordenar por el campo '" + ex.getPropertyName() + "'."));
    }

    @ExceptionHandler(CotizArteBadRequestException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadRequest(CotizArteBadRequestException ex) {
        return ResponseEntity.badRequest().body(ResponseBuilder.errorMessage(ex.getMessage()));
    }

    // ---------- Autenticación y autorización (401 / 403)

    @ExceptionHandler(CotizArteUnauthorizedException.class)
    public ResponseEntity<ApiResponse<Void>> handleUnauthorized(CotizArteUnauthorizedException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ResponseBuilder.errorMessage(ex.getMessage()));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuthentication(AuthenticationException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ResponseBuilder.errorMessage("Autenticación requerida o token inválido."));
    }

    @ExceptionHandler(CotizArteForbiddenException.class)
    public ResponseEntity<ApiResponse<Void>> handleForbidden(CotizArteForbiddenException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ResponseBuilder.errorMessage(ex.getMessage()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ResponseBuilder.errorMessage("No tienes permiso para realizar esta operación."));
    }

    // ---------- Recursos (404 / 405)

    @ExceptionHandler(CotizArteNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(CotizArteNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ResponseBuilder.errorMessage(ex.getMessage()));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNoResource(NoResourceFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ResponseBuilder.errorMessage("La ruta solicitada no existe."));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(ResponseBuilder.errorMessage("El método HTTP no está permitido para esta ruta."));
    }

    // ---------- Conflictos (409)

    @ExceptionHandler(CotizArteConflictException.class)
    public ResponseEntity<ApiResponse<Void>> handleConflict(CotizArteConflictException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ResponseBuilder.errorMessage(ex.getMessage()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleDataIntegrity(DataIntegrityViolationException ex) {
        log.warn("Violación de integridad de datos: {}", ex.getMostSpecificCause().getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ResponseBuilder.errorMessage(
                "La operación entra en conflicto con datos existentes (registro duplicado o referenciado)."));
    }

    @ExceptionHandler(PessimisticLockingFailureException.class)
    public ResponseEntity<ApiResponse<Void>> handleLocking(PessimisticLockingFailureException ex) {
        log.warn("Conflicto de concurrencia: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ResponseBuilder.errorMessage(
                "Otra operación está modificando estos datos. Intenta nuevamente."));
    }

    // ---------- Errores inesperados (500)

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpectedException(Exception ex, WebRequest request) {
        log.error("Excepción inesperada en: {}", request.getDescription(false), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ResponseBuilder.errorMessage(
                "No se pudo completar la operación. Por favor, intente más tarde o comuníquese con el administrador del sistema."));
    }

    private ApiResponse<ErrorResponse> validationResponse(BindException ex) {
        List<Errors> errorsList = new ArrayList<>();

        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = error instanceof FieldError fieldError ? fieldError.getField() : error.getObjectName();
            errorsList.add(Errors.builder().field(fieldName).errorMessage(error.getDefaultMessage()).build());
        });

        ErrorResponse errorResponse = ErrorResponse.builder().message("Validación fallida").errors(errorsList).build();

        return ApiResponse.<ErrorResponse>builder().message("Bad Request").status(false).data(errorResponse).build();
    }
}
