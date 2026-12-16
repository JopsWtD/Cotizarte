package com.cotizarte.backend.infrastructure.adapter.out.mysql.adapter;

import com.cotizarte.backend.application.port.out.CategoryRepositoryPort;
import com.cotizarte.backend.domain.exception.CategoryInUseException;
import com.cotizarte.backend.domain.model.Category;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper.CategoryMapper;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.repository.CategoryEntityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CategoryAdapter implements CategoryRepositoryPort {

    private final CategoryEntityRepository categoryEntityRepository;

    @Override
    public Category save(Category category) {
        return CategoryMapper.toModel(categoryEntityRepository.save(CategoryMapper.toEntity(category)));
    }

    @Override
    public Optional<Category> findById(Long id) {
        return categoryEntityRepository.findById(id).map(CategoryMapper::toModel);
    }

    @Override
    public Optional<Category> findByIdAndBakeryId(Long id, Long bakeryId) {
        return categoryEntityRepository.findByIdAndBakeryId(id, bakeryId).map(CategoryMapper::toModel);
    }

    @Override
    public Page<Category> findByBakeryId(Long bakeryId, Pageable pageable) {
        return categoryEntityRepository.findByBakeryId(bakeryId, pageable).map(CategoryMapper::toModel);
    }

    @Override
    public boolean existsByBakeryIdAndName(Long bakeryId, String name) {
        return categoryEntityRepository.existsByBakeryIdAndName(bakeryId, name);
    }

    @Override
    public boolean existsByBakeryIdAndNameAndIdNot(Long bakeryId, String name, Long id) {
        return categoryEntityRepository.existsByBakeryIdAndNameAndIdNot(bakeryId, name, id);
    }

    @Override
    public void delete(Category category) {
        try {
            categoryEntityRepository.deleteById(category.getId());
            categoryEntityRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new CategoryInUseException("No se puede eliminar la categoría porque tiene productos asociados.");
        }
    }
}
