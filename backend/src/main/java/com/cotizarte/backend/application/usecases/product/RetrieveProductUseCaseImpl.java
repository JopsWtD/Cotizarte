package com.cotizarte.backend.application.usecases.product;

import com.cotizarte.backend.application.dto.ProductSearchCriteria;
import com.cotizarte.backend.application.port.in.product.IRetrieveProductUseCase;
import com.cotizarte.backend.application.port.out.BakeryRepositoryPort;
import com.cotizarte.backend.application.port.out.ProductRepositoryPort;
import com.cotizarte.backend.application.usecases.common.AccessValidator;
import com.cotizarte.backend.domain.exception.ProductNotFoundException;
import com.cotizarte.backend.domain.model.Bakery;
import com.cotizarte.backend.domain.model.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RetrieveProductUseCaseImpl implements IRetrieveProductUseCase {

    private final ProductRepositoryPort productRepositoryPort;
    private final BakeryRepositoryPort bakeryRepositoryPort;
    private final AccessValidator accessValidator;

    @Override
    public Page<Product> searchPublic(Long bakeryId, ProductSearchCriteria criteria, Pageable pageable) {
        accessValidator.getActiveBakery(bakeryId);
        return productRepositoryPort.search(base(criteria).bakeryId(bakeryId).active(true).build(), pageable);
    }

    @Override
    public Product getPublicProductById(Long id) {
        return productRepositoryPort.findById(id)
                .filter(Product::isActive)
                .filter(product -> bakeryRepositoryPort.findById(product.getBakeryId())
                        .map(Bakery::isActive)
                        .orElse(false))
                .orElseThrow(() -> new ProductNotFoundException("No existe un producto disponible con el ID: " + id));
    }

    @Override
    public Page<Product> searchOwn(Long bakeryId, ProductSearchCriteria criteria, Pageable pageable) {
        accessValidator.getOwnedBakery(bakeryId);
        return productRepositoryPort.search(base(criteria).bakeryId(bakeryId).build(), pageable);
    }

    @Override
    public Product getOwnProductById(Long bakeryId, Long id) {
        accessValidator.getOwnedBakery(bakeryId);
        return productRepositoryPort.findByIdAndBakeryId(id, bakeryId)
                .orElseThrow(() -> new ProductNotFoundException("No existe un producto con el ID: " + id));
    }

    private ProductSearchCriteria.ProductSearchCriteriaBuilder base(ProductSearchCriteria criteria) {
        return criteria != null ? criteria.toBuilder() : ProductSearchCriteria.builder();
    }
}
