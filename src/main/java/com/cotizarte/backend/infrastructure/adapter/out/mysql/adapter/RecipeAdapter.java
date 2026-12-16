package com.cotizarte.backend.infrastructure.adapter.out.mysql.adapter;

import com.cotizarte.backend.domain.model.Recipe;
import com.cotizarte.backend.application.dto.*;
import com.cotizarte.backend.application.port.out.RecipeRepositoryPort;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.repository.RecipeEntityRepository;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper.RecipeMapper;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.helper.RecipeSpecification;
import java.util.Optional;
import java.time.LocalDateTime;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class RecipeAdapter implements RecipeRepositoryPort {
    private final RecipeEntityRepository repository;
    @Override public Recipe save(Recipe model) {
        return RecipeMapper.toModel(repository.save(RecipeMapper.toEntity(model)));
    }
    @Override public Optional<Recipe> findById(Long id) {
        return repository.findById(id).map(RecipeMapper::toModel);
    }
    @Override public Page<Recipe> search(Long bakeryId, RecipeSearchCriteria criteria, Pageable pageable) {
        return repository.findAll(RecipeSpecification.scopeIs(bakeryId)
                .and(RecipeSpecification.nameStartsWith(criteria.getName()))
                .and(RecipeSpecification.activeIs(criteria.getActive())), pageable).map(RecipeMapper::toModel);
    }
}
