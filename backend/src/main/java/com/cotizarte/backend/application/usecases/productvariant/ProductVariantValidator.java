package com.cotizarte.backend.application.usecases.productvariant;

import com.cotizarte.backend.application.port.out.ProductRepositoryPort;
import com.cotizarte.backend.application.port.out.RecipeReferencePort;
import com.cotizarte.backend.application.port.out.SizeRepositoryPort;
import com.cotizarte.backend.domain.exception.InvalidProductVariantException;
import com.cotizarte.backend.domain.exception.ProductNotFoundException;
import com.cotizarte.backend.domain.exception.RecipeNotAvailableException;
import com.cotizarte.backend.domain.exception.SizeNotAvailableException;
import com.cotizarte.backend.domain.model.Product;
import com.cotizarte.backend.domain.model.ProductVariant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Reglas compartidas por la creación y la actualización de variantes.
 * Refleja los CHECK de product_variants y la pertenencia de tamaño y receta a la misma repostería.
 */
@Component
@RequiredArgsConstructor
public class ProductVariantValidator {

    private final ProductRepositoryPort productRepositoryPort;
    private final SizeRepositoryPort sizeRepositoryPort;
    private final RecipeReferencePort recipeReferencePort;

    public Product requireProductInBakery(Long bakeryId, Long productId) {
        return productRepositoryPort.findByIdAndBakeryId(productId, bakeryId)
                .orElseThrow(() -> new ProductNotFoundException("No existe un producto con el ID: " + productId));
    }

    public void validate(Long bakeryId, ProductVariant variant) {

        if (variant.getSizeId() != null) {
            if (variant.getWeight() != null) {
                throw new InvalidProductVariantException(
                        "Una variante con tamaño no debe indicar peso: el peso se toma del tamaño.");
            }
            sizeRepositoryPort.findByIdAndBakeryId(variant.getSizeId(), bakeryId)
                    .filter(size -> size.isActive())
                    .orElseThrow(() -> new SizeNotAvailableException(
                            "No existe un tamaño activo con el ID " + variant.getSizeId() + " en esta repostería."));
        } else if (variant.getWeight() == null || variant.getWeight().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidProductVariantException(
                    "Una variante sin tamaño debe indicar un peso mayor que cero.");
        }

        if (variant.getUnits() == null || variant.getUnits() <= 0) {
            throw new InvalidProductVariantException("Las unidades de la variante deben ser mayores que cero.");
        }

        if (variant.getPrice() == null || variant.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidProductVariantException("El precio de la variante no puede ser negativo.");
        }

        if (!recipeReferencePort.existsActiveRecipeInBakery(variant.getRecipeId(), bakeryId)) {
            throw new RecipeNotAvailableException(
                    "No existe una receta activa con el ID " + variant.getRecipeId() + " en esta repostería.");
        }
    }
}
