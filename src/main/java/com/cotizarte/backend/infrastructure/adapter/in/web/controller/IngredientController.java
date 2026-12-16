package com.cotizarte.backend.infrastructure.adapter.in.web.controller;

import com.cotizarte.backend.application.port.in.ingredient.*;
import com.cotizarte.backend.domain.model.Ingredient;
import com.cotizarte.backend.application.dto.*;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.request.IngredientRequest;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.IngredientResponse;
import com.cotizarte.backend.infrastructure.adapter.in.web.mapper.IngredientWebMapper;
import com.cotizarte.backend.application.response.ApiResponse;
import com.cotizarte.backend.application.response.CotizArtePageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bakeries/{bakeryId}/ingredients")
@RequiredArgsConstructor
public class IngredientController {
    private final ICreateIngredientUseCase createUseCase;
    private final IRetrieveIngredientUseCase retrieveUseCase;
    private final IUpdateIngredientUseCase updateUseCase;
    private final IActivateIngredientUseCase activateUseCase;
    private final IDeactivateIngredientUseCase deactivateUseCase;
    private final IngredientWebMapper mapper;

    @PostMapping
    public ResponseEntity<ApiResponse<IngredientResponse>> create(@PathVariable Long bakeryId, @Valid @RequestBody IngredientRequest request) {
        Ingredient saved = createUseCase.createIngredient(bakeryId, mapper.toDomain(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(success("Registro creado.", mapper.toResponse(saved)));
    }
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<IngredientResponse>> get(@PathVariable Long bakeryId, @PathVariable Long id) {
        return ResponseEntity.ok(success("Registro encontrado.", mapper.toResponse(retrieveUseCase.getIngredientById(bakeryId, id))));
    }
    @GetMapping
    public ResponseEntity<ApiResponse<CotizArtePageResponse<IngredientResponse>>> search(@PathVariable Long bakeryId, @ModelAttribute IngredientSearchCriteria criteria, @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(success("Resultados.", CotizArtePageResponse.from(retrieveUseCase.search(bakeryId, criteria, pageable), mapper::toResponse)));
    }
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<IngredientResponse>> update(@PathVariable Long bakeryId, @PathVariable Long id, @Valid @RequestBody IngredientRequest request) {
        return ResponseEntity.ok(success("Registro actualizado.", mapper.toResponse(updateUseCase.updateIngredient(bakeryId, id, mapper.toDomain(request)))));
    }
    @PatchMapping("/{id}/activate")
    public ResponseEntity<ApiResponse<Void>> activate(@PathVariable Long bakeryId, @PathVariable Long id) {
        activateUseCase.activateIngredient(bakeryId, id);
        return ResponseEntity.ok(success("Estado actualizado."));
    }
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<ApiResponse<Void>> deactivate(@PathVariable Long bakeryId, @PathVariable Long id) {
        deactivateUseCase.deactivateIngredient(bakeryId, id);
        return ResponseEntity.ok(success("Estado actualizado."));
    }
    private static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder().status(true).message(message).data(data).build();
    }
    private static ApiResponse<Void> success(String message) {
        return success(message, null);
    }
}
