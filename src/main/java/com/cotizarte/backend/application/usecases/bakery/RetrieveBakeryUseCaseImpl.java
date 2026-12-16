package com.cotizarte.backend.application.usecases.bakery;

import com.cotizarte.backend.application.dto.BakerySearchCriteria;
import com.cotizarte.backend.application.port.in.bakery.IRetrieveBakeryUseCase;
import com.cotizarte.backend.application.port.out.BakeryRepositoryPort;
import com.cotizarte.backend.application.usecases.common.AccessValidator;
import com.cotizarte.backend.domain.exception.BakeryNotFoundException;
import com.cotizarte.backend.domain.model.Actor;
import com.cotizarte.backend.domain.model.Bakery;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RetrieveBakeryUseCaseImpl implements IRetrieveBakeryUseCase {

    private final BakeryRepositoryPort bakeryRepositoryPort;
    private final AccessValidator accessValidator;

    @Override
    public Bakery getActiveBakeryById(Long id) {
        return bakeryRepositoryPort.findById(id)
                .filter(Bakery::isActive)
                .orElseThrow(() -> new BakeryNotFoundException("No existe una repostería activa con el ID: " + id));
    }

    @Override
    public Page<Bakery> searchActive(BakerySearchCriteria criteria, Pageable pageable) {
        BakerySearchCriteria publicCriteria = (criteria != null ? criteria.toBuilder() : BakerySearchCriteria.builder())
                .active(true)
                .build();
        return bakeryRepositoryPort.search(publicCriteria, pageable);
    }

    @Override
    public Bakery getOwnBakeryById(Long id) {
        return accessValidator.getOwnedBakery(id);
    }

    @Override
    public Page<Bakery> searchOwn(BakerySearchCriteria criteria, Pageable pageable) {
        Actor actor = accessValidator.requireBakeryAdmin();
        BakerySearchCriteria ownCriteria = (criteria != null ? criteria.toBuilder() : BakerySearchCriteria.builder())
                .adminId(actor.id())
                .build();
        return bakeryRepositoryPort.search(ownCriteria, pageable);
    }
}
