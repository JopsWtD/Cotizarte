package com.cotizarte.backend.application.usecases.bakery;

import com.cotizarte.backend.application.port.in.bakery.IDeactivateBakeryUseCase;
import com.cotizarte.backend.application.port.out.BakeryRepositoryPort;
import com.cotizarte.backend.application.usecases.common.AccessValidator;
import com.cotizarte.backend.domain.exception.ResourceStatusConflictException;
import com.cotizarte.backend.domain.model.Bakery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeactivateBakeryUseCaseImpl implements IDeactivateBakeryUseCase {

    private final BakeryRepositoryPort bakeryRepositoryPort;
    private final AccessValidator accessValidator;

    @Override
    @Transactional
    public void deactivateBakery(Long id) {

        Bakery bakery = accessValidator.lockOwnedBakery(id);

        if (!bakery.isActive()) {
            throw new ResourceStatusConflictException("Esta repostería ya se encuentra desactivada.");
        }

        bakery.setActive(false);
        bakeryRepositoryPort.save(bakery);
    }
}
