package com.cotizarte.backend.application.usecases.size;

import com.cotizarte.backend.application.port.in.size.IRetrieveSizeUseCase;
import com.cotizarte.backend.application.port.out.SizeRepositoryPort;
import com.cotizarte.backend.application.usecases.common.AccessValidator;
import com.cotizarte.backend.domain.exception.SizeNotFoundException;
import com.cotizarte.backend.domain.model.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RetrieveSizeUseCaseImpl implements IRetrieveSizeUseCase {

    private final SizeRepositoryPort sizeRepositoryPort;
    private final AccessValidator accessValidator;

    @Override
    public Page<Size> getOwnSizes(Long bakeryId, Boolean active, Pageable pageable) {
        accessValidator.getOwnedBakery(bakeryId);
        return sizeRepositoryPort.findByBakeryId(bakeryId, active, pageable);
    }

    @Override
    public Size getOwnSizeById(Long bakeryId, Long id) {
        accessValidator.getOwnedBakery(bakeryId);
        return sizeRepositoryPort.findByIdAndBakeryId(id, bakeryId)
                .orElseThrow(() -> new SizeNotFoundException("No existe un tamaño con el ID: " + id));
    }
}
