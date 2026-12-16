package com.cotizarte.backend.infrastructure.adapter.in.web.controller;

import com.cotizarte.backend.application.port.in.category.ICreateCategoryUseCase;
import com.cotizarte.backend.application.port.in.category.IDeleteCategoryUseCase;
import com.cotizarte.backend.application.port.in.category.IRetrieveCategoryUseCase;
import com.cotizarte.backend.application.port.in.category.IUpdateCategoryUseCase;
import com.cotizarte.backend.application.response.ApiResponse;
import com.cotizarte.backend.application.response.CotizArtePageResponse;
import com.cotizarte.backend.application.utils.ResponseBuilder;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.request.CategoryRequest;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.CategoryResponse;
import com.cotizarte.backend.infrastructure.adapter.in.web.mapper.CategoryWebMapper;

@RestController
@RequestMapping("/api/bakeries/{bakeryId}/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final ICreateCategoryUseCase createCategoryUseCase;
    private final IRetrieveCategoryUseCase retrieveCategoryUseCase;
    private final IUpdateCategoryUseCase updateCategoryUseCase;
    private final IDeleteCategoryUseCase deleteCategoryUseCase;
    private final CategoryWebMapper categoryWebMapper;

    @PostMapping
    public ResponseEntity<ApiResponse<CategoryResponse>> create(@PathVariable Long bakeryId,
                                                                @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ResponseBuilder.successMessage("Categoría creada correctamente.",
                categoryWebMapper.toResponse(createCategoryUseCase.createCategory(bakeryId, categoryWebMapper.toDomain(request)))));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<CotizArtePageResponse<CategoryResponse>>> list(
            @PathVariable Long bakeryId,
            @PageableDefault(size = 50, sort = "name") Pageable pageable) {
        return ResponseEntity.ok(ResponseBuilder.successMessage("Categorías consultadas correctamente.",
                CotizArtePageResponse.from(retrieveCategoryUseCase.getOwnCategories(bakeryId, pageable), categoryWebMapper::toResponse)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>> getById(@PathVariable Long bakeryId, @PathVariable Long id) {
        return ResponseEntity.ok(ResponseBuilder.successMessage("Categoría consultada correctamente.",
                categoryWebMapper.toResponse(retrieveCategoryUseCase.getOwnCategoryById(bakeryId, id))));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>> update(@PathVariable Long bakeryId, @PathVariable Long id,
                                                                @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.ok(ResponseBuilder.successMessage("Categoría actualizada correctamente.",
                categoryWebMapper.toResponse(updateCategoryUseCase.updateCategory(bakeryId, id, categoryWebMapper.toDomain(request)))));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long bakeryId, @PathVariable Long id) {
        deleteCategoryUseCase.deleteCategory(bakeryId, id);
        return ResponseEntity.ok(ResponseBuilder.successMessage("Categoría eliminada correctamente."));
    }
}
