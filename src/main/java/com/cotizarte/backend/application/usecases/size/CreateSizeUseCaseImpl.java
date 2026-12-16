package com.cotizarte.backend.application.usecases.size;

import com.cotizarte.backend.application.port.in.size.ICreateSizeUseCase;
import com.cotizarte.backend.application.port.out.SizeRepositoryPort;
import com.cotizarte.backend.application.usecases.common.AccessValidator;
import com.cotizarte.backend.domain.exception.DuplicateResourceException;
import com.cotizarte.backend.domain.model.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateSizeUseCaseImpl implements ICreateSizeUseCase {

    private final SizeRepositoryPort sizeRepositoryPort;
    private final AccessValidator accessValidator;

    @Override
    @Transactional
    public Size createSize(Long bakeryId, Size size) {

        accessValidator.lockOwnedBakery(bakeryId);

        String name = size.getName().trim();

        if (sizeRepositoryPort.existsByBakeryIdAndName(bakeryId, name)) {
            throw new DuplicateResourceException("Ya existe un tamaño con el nombre: " + name);
        }

        return sizeRepositoryPort.save(size.toBuilder()
                .id(null)
                .bakeryId(bakeryId)
                .name(name)
                .active(true)
                .build());
    }
}
