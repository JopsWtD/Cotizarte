package com.cotizarte.backend.infrastructure.adapter.out.mysql.adapter;

import com.cotizarte.backend.application.dto.BakerySearchCriteria;
import com.cotizarte.backend.application.port.out.BakeryRepositoryPort;
import com.cotizarte.backend.domain.model.Bakery;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.helper.BakerySpecification;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper.BakeryMapper;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.repository.BakeryEntityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class BakeryAdapter implements BakeryRepositoryPort {

    private final BakeryEntityRepository bakeryEntityRepository;

    @Override
    public Bakery save(Bakery bakery) {
        return BakeryMapper.toModel(bakeryEntityRepository.save(BakeryMapper.toEntity(bakery)));
    }

    @Override
    public Optional<Bakery> findById(Long id) {
        return bakeryEntityRepository.findById(id).map(BakeryMapper::toModel);
    }

    @Override
    public Optional<Bakery> findByIdForUpdate(Long id) {
        return bakeryEntityRepository.findByIdForUpdate(id).map(BakeryMapper::toModel);
    }

    @Override
    public Page<Bakery> search(BakerySearchCriteria criteria, Pageable pageable) {
        BakerySearchCriteria safeCriteria = criteria != null ? criteria : new BakerySearchCriteria();
        return bakeryEntityRepository.findAll(BakerySpecification.fromCriteria(safeCriteria), pageable)
                .map(BakeryMapper::toModel);
    }
}
