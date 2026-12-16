package com.cotizarte.backend.application.usecases.bakery;

import com.cotizarte.backend.application.port.in.bakery.IUpdateBakeryUseCase;
import com.cotizarte.backend.application.port.out.BakeryRepositoryPort;
import com.cotizarte.backend.application.usecases.common.AccessValidator;
import com.cotizarte.backend.domain.model.Bakery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Modifica solo los datos descriptivos. Conserva ID, administrador y estado.
 */
@Service
@RequiredArgsConstructor
public class UpdateBakeryUseCaseImpl implements IUpdateBakeryUseCase {

    private final BakeryRepositoryPort bakeryRepositoryPort;
    private final AccessValidator accessValidator;

    @Override
    @Transactional
    public Bakery updateBakery(Long id, Bakery bakery) {

        Bakery existingBakery = accessValidator.lockOwnedBakery(id);

        existingBakery.setName(bakery.getName());
        existingBakery.setLogo(bakery.getLogo());
        existingBakery.setAddress(bakery.getAddress());
        existingBakery.setPhone(bakery.getPhone());
        existingBakery.setDescription(bakery.getDescription());

        return bakeryRepositoryPort.save(existingBakery);
    }
}
