package com.cotizarte.backend.infrastructure.adapter.in.web.controller;

import com.cotizarte.backend.application.dto.BakerySearchCriteria;
import com.cotizarte.backend.application.dto.ProductSearchCriteria;
import com.cotizarte.backend.application.port.in.bakery.IRetrieveBakeryUseCase;
import com.cotizarte.backend.application.port.in.category.IRetrieveCategoryUseCase;
import com.cotizarte.backend.application.port.in.product.IRetrieveProductUseCase;
import com.cotizarte.backend.application.port.in.productvariant.IRetrieveProductVariantUseCase;
import com.cotizarte.backend.application.response.ApiResponse;
import com.cotizarte.backend.application.response.CotizArtePageResponse;
import com.cotizarte.backend.application.utils.ResponseBuilder;
import com.cotizarte.backend.domain.model.Product;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.BakeryResponse;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.CategoryResponse;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.ProductDetailResponse;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.ProductResponse;
import com.cotizarte.backend.infrastructure.adapter.in.web.mapper.BakeryWebMapper;
import com.cotizarte.backend.infrastructure.adapter.in.web.mapper.CategoryWebMapper;
import com.cotizarte.backend.infrastructure.adapter.in.web.mapper.ProductWebMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Marketplace público (sin autenticación): solo reposterías, productos y variantes activos.
 */
@RestController
@RequestMapping("/api/catalog")
@RequiredArgsConstructor
public class CatalogController {

    private final IRetrieveBakeryUseCase retrieveBakeryUseCase;
    private final IRetrieveCategoryUseCase retrieveCategoryUseCase;
    private final IRetrieveProductUseCase retrieveProductUseCase;
    private final IRetrieveProductVariantUseCase retrieveProductVariantUseCase;
    private final BakeryWebMapper bakeryWebMapper;
    private final CategoryWebMapper categoryWebMapper;
    private final ProductWebMapper productWebMapper;

    @GetMapping("/bakeries")
    public ResponseEntity<ApiResponse<CotizArtePageResponse<BakeryResponse>>> searchBakeries(
            @RequestParam(required = false) String name,
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        BakerySearchCriteria criteria = BakerySearchCriteria.builder().name(name).build();
        return ResponseEntity.ok(ResponseBuilder.successMessage("Reposterías consultadas correctamente.",
                CotizArtePageResponse.from(retrieveBakeryUseCase.searchActive(criteria, pageable), bakeryWebMapper::toResponse)));
    }

    @GetMapping("/bakeries/{bakeryId}")
    public ResponseEntity<ApiResponse<BakeryResponse>> getBakery(@PathVariable Long bakeryId) {
        return ResponseEntity.ok(ResponseBuilder.successMessage("Repostería consultada correctamente.",
                bakeryWebMapper.toResponse(retrieveBakeryUseCase.getActiveBakeryById(bakeryId))));
    }

    @GetMapping("/bakeries/{bakeryId}/categories")
    public ResponseEntity<ApiResponse<CotizArtePageResponse<CategoryResponse>>> getCategories(
            @PathVariable Long bakeryId,
            @PageableDefault(size = 50, sort = "name") Pageable pageable) {
        return ResponseEntity.ok(ResponseBuilder.successMessage("Categorías consultadas correctamente.",
                CotizArtePageResponse.from(retrieveCategoryUseCase.getPublicCategories(bakeryId, pageable), categoryWebMapper::toResponse)));
    }

    @GetMapping("/bakeries/{bakeryId}/products")
    public ResponseEntity<ApiResponse<CotizArtePageResponse<ProductResponse>>> searchProducts(
            @PathVariable Long bakeryId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String name,
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        ProductSearchCriteria criteria = ProductSearchCriteria.builder().categoryId(categoryId).name(name).build();
        return ResponseEntity.ok(ResponseBuilder.successMessage("Productos consultados correctamente.",
                CotizArtePageResponse.from(retrieveProductUseCase.searchPublic(bakeryId, criteria, pageable), productWebMapper::toResponse)));
    }

    @GetMapping("/products/{productId}")
    public ResponseEntity<ApiResponse<ProductDetailResponse>> getProduct(@PathVariable Long productId) {
        Product product = retrieveProductUseCase.getPublicProductById(productId);
        return ResponseEntity.ok(ResponseBuilder.successMessage("Producto consultado correctamente.",
                productWebMapper.toDetailResponse(product, retrieveProductVariantUseCase.getPublicVariants(productId))));
    }
}
