package com.cotizarte.backend.application.usecases.size;

import com.cotizarte.backend.application.port.in.size.IUpdateSizeUseCase;
import com.cotizarte.backend.application.port.out.SizeRepositoryPort;
import com.cotizarte.backend.application.usecases.common.AccessValidator;
import com.cotizarte.backend.domain.exception.DuplicateResourceException;
import com.cotizarte.backend.domain.exception.SizeNotFoundException;
import com.cotizarte.backend.domain.model.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Modifica nombre y peso. El nuevo peso aplica a los pedidos que se registren después;
 * los pedidos existentes conservan su final_weight histórico.
 */
@Service
@RequiredArgsConstructor
public class UpdateSizeUseCaseImpl implements IUpdateSizeUseCase {

    private final SizeRepositoryPort sizeRepositoryPort;
    private final AccessValidator accessValidator;

    @Override
    @Transactional
    public Size updateSize(Long bakeryId, Long id, Size size) {

        accessValidator.lockOwnedBakery(bakeryId);

        Size existingSize = sizeRepositoryPort.findByIdAndBakeryId(id, bakeryId)
                .orElseThrow(() -> new SizeNotFoundException("No existe un tamaño con el ID: " + id));

        String name = size.getName().trim();

        if (sizeRepositoryPort.existsByBakeryIdAndNameAndIdNot(bakeryId, name, id)) {
            throw new DuplicateResourceException("Ya existe un tamaño con el nombre: " + name);
        }

        existingSize.setName(name);
        existingSize.setWeight(size.getWeight());

        return sizeRepositoryPort.save(existingSize);
    }
}
