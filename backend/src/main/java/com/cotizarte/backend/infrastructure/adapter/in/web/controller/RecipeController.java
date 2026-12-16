package com.cotizarte.backend.infrastructure.adapter.in.web.controller;

import com.cotizarte.backend.application.port.in.recipe.*;
import com.cotizarte.backend.domain.model.Recipe;
import com.cotizarte.backend.application.dto.*;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.request.RecipeRequest;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.RecipeResponse;
import com.cotizarte.backend.infrastructure.adapter.in.web.mapper.RecipeWebMapper;
import com.cotizarte.backend.application.response.ApiResponse;
import com.cotizarte.backend.application.response.CotizArtePageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bakeries/{bakeryId}/recipes")
@RequiredArgsConstructor
public class RecipeController {
    private final ICreateRecipeUseCase createUseCase;
    private final IRetrieveRecipeUseCase retrieveUseCase;
    private final IUpdateRecipeUseCase updateUseCase;
    private final IActivateRecipeUseCase activateUseCase;
    private final IDeactivateRecipeUseCase deactivateUseCase;
    private final RecipeWebMapper mapper;

    @PostMapping
    public ResponseEntity<ApiResponse<RecipeResponse>> create(@PathVariable Long bakeryId, @Valid @RequestBody RecipeRequest request) {
        Recipe saved = createUseCase.createRecipe(bakeryId, mapper.toDomain(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(success("Registro creado.", mapper.toResponse(saved)));
    }
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RecipeResponse>> get(@PathVariable Long bakeryId, @PathVariable Long id) {
        return ResponseEntity.ok(success("Registro encontrado.", mapper.toResponse(retrieveUseCase.getRecipeById(bakeryId, id))));
    }
    @GetMapping
    public ResponseEntity<ApiResponse<CotizArtePageResponse<RecipeResponse>>> search(@PathVariable Long bakeryId, @ModelAttribute RecipeSearchCriteria criteria, @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(success("Resultados.", CotizArtePageResponse.from(retrieveUseCase.search(bakeryId, criteria, pageable), mapper::toResponse)));
    }
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<RecipeResponse>> update(@PathVariable Long bakeryId, @PathVariable Long id, @Valid @RequestBody RecipeRequest request) {
        return ResponseEntity.ok(success("Registro actualizado.", mapper.toResponse(updateUseCase.updateRecipe(bakeryId, id, mapper.toDomain(request)))));
    }
    @PatchMapping("/{id}/activate")
    public ResponseEntity<ApiResponse<Void>> activate(@PathVariable Long bakeryId, @PathVariable Long id) {
        activateUseCase.activateRecipe(bakeryId, id);
        return ResponseEntity.ok(success("Estado actualizado."));
    }
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<ApiResponse<Void>> deactivate(@PathVariable Long bakeryId, @PathVariable Long id) {
        deactivateUseCase.deactivateRecipe(bakeryId, id);
        return ResponseEntity.ok(success("Estado actualizado."));
    }
    private static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder().status(true).message(message).data(data).build();
    }
    private static ApiResponse<Void> success(String message) {
        return success(message, null);
    }
}
