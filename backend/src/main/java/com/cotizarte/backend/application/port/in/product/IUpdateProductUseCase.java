package com.cotizarte.backend.application.port.in.product;

import com.cotizarte.backend.domain.model.Product;

public interface IUpdateProductUseCase {
    Product updateProduct(Long bakeryId, Long id, Product product);
}
