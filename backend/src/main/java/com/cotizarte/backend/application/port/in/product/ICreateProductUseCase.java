package com.cotizarte.backend.application.port.in.product;

import com.cotizarte.backend.domain.model.Product;

public interface ICreateProductUseCase {
    Product createProduct(Long bakeryId, Product product);
}
