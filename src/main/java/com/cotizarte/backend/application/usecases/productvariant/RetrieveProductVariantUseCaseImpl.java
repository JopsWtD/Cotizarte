package com.cotizarte.backend.application.usecases.productvariant;

import com.cotizarte.backend.application.port.in.product.IRetrieveProductUseCase;
import com.cotizarte.backend.application.port.in.productvariant.IRetrieveProductVariantUseCase;
import com.cotizarte.backend.application.port.out.ProductVariantRepositoryPort;
import com.cotizarte.backend.application.usecases.common.AccessValidator;
import com.cotizarte.backend.domain.exception.ProductVariantNotFoundException;
import com.cotizarte.backend.domain.model.ProductVariant;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RetrieveProductVariantUseCaseImpl implements IRetrieveProductVariantUseCase {

    private final ProductVariantRepositoryPort productVariantRepositoryPort;
    private final ProductVariantValidator productVariantValidator;
    private final IRetrieveProductUseCase retrieveProductUseCase;
    private final AccessValidator accessValidator;

    @Override
    public List<ProductVariant> getPublicVariants(Long productId) {
        retrieveProductUseCase.getPublicProductById(productId);
        return productVariantRepositoryPort.findActiveByProductId(productId);
    }

    @Override
    public Page<ProductVariant> getOwnVariants(Long bakeryId, Long productId, Boolean active, Pageable pageable) {
        accessValidator.getOwnedBakery(bakeryId);
        productVariantValidator.requireProductInBakery(bakeryId, productId);
        return productVariantRepositoryPort.findByProductId(productId, active, pageable);
    }

    @Override
    public ProductVariant getOwnVariantById(Long bakeryId, Long productId, Long id) {
        accessValidator.getOwnedBakery(bakeryId);
        productVariantValidator.requireProductInBakery(bakeryId, productId);
        return productVariantRepositoryPort.findByIdAndProductId(id, productId)
                .orElseThrow(() -> new ProductVariantNotFoundException("No existe una variante con el ID: " + id));
    }
}
