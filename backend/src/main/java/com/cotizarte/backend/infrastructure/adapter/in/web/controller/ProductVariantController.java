package com.cotizarte.backend.infrastructure.adapter.in.web.controller;

import com.cotizarte.backend.application.port.in.productvariant.IChangeProductVariantStatusUseCase;
import com.cotizarte.backend.application.port.in.productvariant.ICreateProductVariantUseCase;
import com.cotizarte.backend.application.port.in.productvariant.IRetrieveProductVariantUseCase;
import com.cotizarte.backend.application.port.in.productvariant.IUpdateProductVariantUseCase;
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
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.request.ProductVariantRequest;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.ProductVariantResponse;
import com.cotizarte.backend.infrastructure.adapter.in.web.mapper.ProductWebMapper;

@RestController
@RequestMapping("/api/bakeries/{bakeryId}/products/{productId}/variants")
@RequiredArgsConstructor
public class ProductVariantController {

    private final ICreateProductVariantUseCase createProductVariantUseCase;
    private final IRetrieveProductVariantUseCase retrieveProductVariantUseCase;
    private final IUpdateProductVariantUseCase updateProductVariantUseCase;
    private final IChangeProductVariantStatusUseCase changeProductVariantStatusUseCase;
    private final ProductWebMapper productWebMapper;

    @PostMapping
    public ResponseEntity<ApiResponse<ProductVariantResponse>> create(@PathVariable Long bakeryId, @PathVariable Long productId,
                                                                      @Valid @RequestBody ProductVariantRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ResponseBuilder.successMessage("Variante creada correctamente.",
                productWebMapper.toResponse(createProductVariantUseCase.createProductVariant(
                        bakeryId, productId, productWebMapper.toDomain(request)))));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<CotizArtePageResponse<ProductVariantResponse>>> list(
            @PathVariable Long bakeryId, @PathVariable Long productId,
            @RequestParam(required = false) Boolean active,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(ResponseBuilder.successMessage("Variantes consultadas correctamente.",
                CotizArtePageResponse.from(retrieveProductVariantUseCase.getOwnVariants(bakeryId, productId, active, pageable),
                        productWebMapper::toResponse)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductVariantResponse>> getById(@PathVariable Long bakeryId, @PathVariable Long productId,
                                                                       @PathVariable Long id) {
        return ResponseEntity.ok(ResponseBuilder.successMessage("Variante consultada correctamente.",
                productWebMapper.toResponse(retrieveProductVariantUseCase.getOwnVariantById(bakeryId, productId, id))));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductVariantResponse>> update(@PathVariable Long bakeryId, @PathVariable Long productId,
                                                                      @PathVariable Long id,
                                                                      @Valid @RequestBody ProductVariantRequest request) {
        return ResponseEntity.ok(ResponseBuilder.successMessage("Variante actualizada correctamente.",
                productWebMapper.toResponse(updateProductVariantUseCase.updateProductVariant(
                        bakeryId, productId, id, productWebMapper.toDomain(request)))));
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<ApiResponse<Void>> activate(@PathVariable Long bakeryId, @PathVariable Long productId, @PathVariable Long id) {
        changeProductVariantStatusUseCase.activateProductVariant(bakeryId, productId, id);
        return ResponseEntity.ok(ResponseBuilder.successMessage("Variante activada correctamente."));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<ApiResponse<Void>> deactivate(@PathVariable Long bakeryId, @PathVariable Long productId, @PathVariable Long id) {
        changeProductVariantStatusUseCase.deactivateProductVariant(bakeryId, productId, id);
        return ResponseEntity.ok(ResponseBuilder.successMessage("Variante desactivada correctamente."));
    }
}
