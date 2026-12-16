package com.cotizarte.backend.application.usecases.bakery;

import com.cotizarte.backend.application.port.in.bakery.ICreateBakeryUseCase;
import com.cotizarte.backend.application.port.out.BakeryAdminRepositoryPort;
import com.cotizarte.backend.application.port.out.BakeryRepositoryPort;
import com.cotizarte.backend.application.usecases.common.AccessValidator;
import com.cotizarte.backend.domain.exception.BakeryAdminNotFoundException;
import com.cotizarte.backend.domain.model.Actor;
import com.cotizarte.backend.domain.model.Bakery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateBakeryUseCaseImpl implements ICreateBakeryUseCase {

    private final BakeryRepositoryPort bakeryRepositoryPort;
    private final BakeryAdminRepositoryPort bakeryAdminRepositoryPort;
    private final AccessValidator accessValidator;

    @Override
    @Transactional
    public Bakery createBakery(Bakery bakery) {

        Actor actor = accessValidator.requireBakeryAdmin();

        if (!bakeryAdminRepositoryPort.existsById(actor.id())) {
            throw new BakeryAdminNotFoundException("El usuario autenticado no está registrado como administrador de repostería.");
        }

        Bakery bakeryToSave = bakery.toBuilder()
                .id(null)
                .adminId(actor.id())
                .active(true)
                .build();

        return bakeryRepositoryPort.save(bakeryToSave);
    }
}
