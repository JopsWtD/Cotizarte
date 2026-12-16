package com.cotizarte.backend.application.usecases.bakery;

import com.cotizarte.backend.application.port.in.bakery.IActivateBakeryUseCase;
import com.cotizarte.backend.application.port.out.BakeryRepositoryPort;
import com.cotizarte.backend.application.usecases.common.AccessValidator;
import com.cotizarte.backend.domain.exception.ResourceStatusConflictException;
import com.cotizarte.backend.domain.model.Bakery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ActivateBakeryUseCaseImpl implements IActivateBakeryUseCase {

    private final BakeryRepositoryPort bakeryRepositoryPort;
    private final AccessValidator accessValidator;

    @Override
    @Transactional
    public void activateBakery(Long id) {

        Bakery bakery = accessValidator.lockOwnedBakery(id);

        if (bakery.isActive()) {
            throw new ResourceStatusConflictException("Esta repostería ya se encuentra activada.");
        }

        bakery.setActive(true);
        bakeryRepositoryPort.save(bakery);
    }
}
