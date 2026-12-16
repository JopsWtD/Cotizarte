package com.cotizarte.backend.infrastructure.adapter.in.web.controller;

import com.cotizarte.backend.application.dto.ProductSearchCriteria;
import com.cotizarte.backend.application.port.in.product.IChangeProductStatusUseCase;
import com.cotizarte.backend.application.port.in.product.ICreateProductUseCase;
import com.cotizarte.backend.application.port.in.product.IRetrieveProductUseCase;
import com.cotizarte.backend.application.port.in.product.IUpdateProductUseCase;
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
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.request.ProductRequest;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.ProductResponse;
import com.cotizarte.backend.infrastructure.adapter.in.web.mapper.ProductWebMapper;

@RestController
@RequestMapping("/api/bakeries/{bakeryId}/products")
@RequiredArgsConstructor
public class ProductController {

    private final ICreateProductUseCase createProductUseCase;
    private final IRetrieveProductUseCase retrieveProductUseCase;
    private final IUpdateProductUseCase updateProductUseCase;
    private final IChangeProductStatusUseCase changeProductStatusUseCase;
    private final ProductWebMapper productWebMapper;

    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> create(@PathVariable Long bakeryId, @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ResponseBuilder.successMessage("Producto creado correctamente.",
                productWebMapper.toResponse(createProductUseCase.createProduct(bakeryId, productWebMapper.toDomain(request)))));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<CotizArtePageResponse<ProductResponse>>> list(
            @PathVariable Long bakeryId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Boolean active,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        ProductSearchCriteria criteria = ProductSearchCriteria.builder().categoryId(categoryId).name(name).active(active).build();
        return ResponseEntity.ok(ResponseBuilder.successMessage("Productos consultados correctamente.",
                CotizArtePageResponse.from(retrieveProductUseCase.searchOwn(bakeryId, criteria, pageable), productWebMapper::toResponse)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> getById(@PathVariable Long bakeryId, @PathVariable Long id) {
        return ResponseEntity.ok(ResponseBuilder.successMessage("Producto consultado correctamente.",
                productWebMapper.toResponse(retrieveProductUseCase.getOwnProductById(bakeryId, id))));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> update(@PathVariable Long bakeryId, @PathVariable Long id,
                                                               @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.ok(ResponseBuilder.successMessage("Producto actualizado correctamente.",
                productWebMapper.toResponse(updateProductUseCase.updateProduct(bakeryId, id, productWebMapper.toDomain(request)))));
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<ApiResponse<Void>> activate(@PathVariable Long bakeryId, @PathVariable Long id) {
        changeProductStatusUseCase.activateProduct(bakeryId, id);
        return ResponseEntity.ok(ResponseBuilder.successMessage("Producto activado correctamente."));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<ApiResponse<Void>> deactivate(@PathVariable Long bakeryId, @PathVariable Long id) {
        changeProductStatusUseCase.deactivateProduct(bakeryId, id);
        return ResponseEntity.ok(ResponseBuilder.successMessage("Producto desactivado correctamente."));
    }
}
