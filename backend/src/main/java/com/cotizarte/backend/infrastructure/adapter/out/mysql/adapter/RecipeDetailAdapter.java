package com.cotizarte.backend.infrastructure.adapter.out.mysql.adapter;

import com.cotizarte.backend.domain.model.RecipeDetail;
import com.cotizarte.backend.application.port.out.RecipeDetailRepositoryPort;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper.RecipeDetailMapper;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.repository.RecipeDetailEntityRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component @RequiredArgsConstructor
public class RecipeDetailAdapter implements RecipeDetailRepositoryPort {
    private final RecipeDetailEntityRepository repository;
    @Override public List<RecipeDetail> findByRecipeId(Long recipeId) {
        return repository.findAllByRecipeId(recipeId).stream().map(RecipeDetailMapper::toModel).toList();
    }
    @Override public List<RecipeDetail> saveAll(List<RecipeDetail> models) {
        return repository.saveAll(models.stream().map(RecipeDetailMapper::toEntity).toList()).stream().map(RecipeDetailMapper::toModel).toList();
    }
    @Override public void deleteByRecipeId(Long recipeId) { repository.deleteByRecipeId(recipeId); repository.flush(); }
}
