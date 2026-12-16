package com.cotizarte.backend.application.usecases.size;

import com.cotizarte.backend.application.port.in.size.IChangeSizeStatusUseCase;
import com.cotizarte.backend.application.port.out.SizeRepositoryPort;
import com.cotizarte.backend.application.usecases.common.AccessValidator;
import com.cotizarte.backend.domain.exception.ResourceStatusConflictException;
import com.cotizarte.backend.domain.exception.SizeNotFoundException;
import com.cotizarte.backend.domain.model.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ChangeSizeStatusUseCaseImpl implements IChangeSizeStatusUseCase {

    private final SizeRepositoryPort sizeRepositoryPort;
    private final AccessValidator accessValidator;

    @Override
    @Transactional
    public void activateSize(Long bakeryId, Long id) {
        changeStatus(bakeryId, id, true);
    }

    @Override
    @Transactional
    public void deactivateSize(Long bakeryId, Long id) {
        changeStatus(bakeryId, id, false);
    }

    private void changeStatus(Long bakeryId, Long id, boolean active) {

        accessValidator.lockOwnedBakery(bakeryId);

        Size size = sizeRepositoryPort.findByIdAndBakeryId(id, bakeryId)
                .orElseThrow(() -> new SizeNotFoundException("No existe un tamaño con el ID: " + id));

        if (size.isActive() == active) {
            throw new ResourceStatusConflictException(active
                    ? "Este tamaño ya se encuentra activado."
                    : "Este tamaño ya se encuentra desactivado.");
        }

        size.setActive(active);
        sizeRepositoryPort.save(size);
    }
}
