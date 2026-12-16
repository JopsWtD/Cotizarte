package com.cotizarte.backend.infrastructure.adapter.out.mysql.adapter;

import com.cotizarte.backend.domain.model.Ingredient;
import com.cotizarte.backend.application.dto.*;
import com.cotizarte.backend.application.port.out.IngredientRepositoryPort;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.repository.IngredientEntityRepository;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper.IngredientMapper;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.helper.IngredientSpecification;
import java.util.Optional;
import java.time.LocalDateTime;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class IngredientAdapter implements IngredientRepositoryPort {
    private final IngredientEntityRepository repository;
    @Override public Ingredient save(Ingredient model) {
        return IngredientMapper.toModel(repository.save(IngredientMapper.toEntity(model)));
    }
    @Override public Optional<Ingredient> findById(Long id) {
        return repository.findById(id).map(IngredientMapper::toModel);
    }
    @Override public Page<Ingredient> search(Long bakeryId, IngredientSearchCriteria criteria, Pageable pageable) {
        return repository.findAll(IngredientSpecification.scopeIs(bakeryId)
                .and(IngredientSpecification.nameStartsWith(criteria.getName()))
                .and(IngredientSpecification.activeIs(criteria.getActive())), pageable).map(IngredientMapper::toModel);
    }
}
