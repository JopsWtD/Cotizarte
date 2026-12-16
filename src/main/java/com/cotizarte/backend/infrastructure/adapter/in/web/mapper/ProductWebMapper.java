package com.cotizarte.backend.infrastructure.adapter.in.web.mapper;

import com.cotizarte.backend.domain.model.Product;
import com.cotizarte.backend.domain.model.ProductVariant;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.request.ProductRequest;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.request.ProductVariantRequest;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.ProductDetailResponse;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.ProductResponse;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.ProductVariantResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProductWebMapper {

    public Product toDomain(ProductRequest request) {
        return Product.builder().categoryId(request.getCategoryId()).name(request.getName())
                .description(request.getDescription()).imageUrl(request.getImageUrl()).build();
    }

    public ProductVariant toDomain(ProductVariantRequest request) {
        return ProductVariant.builder().sizeId(request.getSizeId()).recipeId(request.getRecipeId())
                .name(request.getName()).weight(request.getWeight()).units(request.getUnits())
                .price(request.getPrice()).build();
    }

    public ProductResponse toResponse(Product product) {
        return ProductResponse.builder().id(product.getId()).bakeryId(product.getBakeryId())
                .categoryId(product.getCategoryId()).name(product.getName()).description(product.getDescription())
                .imageUrl(product.getImageUrl()).active(product.isActive()).build();
    }

    public ProductVariantResponse toResponse(ProductVariant variant) {
        return ProductVariantResponse.builder().id(variant.getId()).productId(variant.getProductId())
                .sizeId(variant.getSizeId()).recipeId(variant.getRecipeId()).name(variant.getName())
                .weight(variant.getWeight()).units(variant.getUnits()).price(variant.getPrice())
                .active(variant.isActive()).build();
    }

    public ProductDetailResponse toDetailResponse(Product product, List<ProductVariant> variants) {
        return ProductDetailResponse.builder()
                .product(toResponse(product))
                .variants(variants.stream().map(this::toResponse).toList())
                .build();
    }
}
