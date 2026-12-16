package com.cotizarte.backend.infrastructure.adapter.out.mysql.adapter;

import com.cotizarte.backend.application.port.out.SizeRepositoryPort;
import com.cotizarte.backend.domain.model.Size;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper.SizeMapper;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.repository.SizeEntityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class SizeAdapter implements SizeRepositoryPort {

    private final SizeEntityRepository sizeEntityRepository;

    @Override
    public Size save(Size size) {
        return SizeMapper.toModel(sizeEntityRepository.save(SizeMapper.toEntity(size)));
    }

    @Override
    public Optional<Size> findById(Long id) {
        return sizeEntityRepository.findById(id).map(SizeMapper::toModel);
    }

    @Override
    public Optional<Size> findByIdAndBakeryId(Long id, Long bakeryId) {
        return sizeEntityRepository.findByIdAndBakeryId(id, bakeryId).map(SizeMapper::toModel);
    }

    @Override
    public Page<Size> findByBakeryId(Long bakeryId, Boolean active, Pageable pageable) {
        return (active == null
                ? sizeEntityRepository.findByBakeryId(bakeryId, pageable)
                : sizeEntityRepository.findByBakeryIdAndActive(bakeryId, active, pageable))
                .map(SizeMapper::toModel);
    }

    @Override
    public boolean existsByBakeryIdAndName(Long bakeryId, String name) {
        return sizeEntityRepository.existsByBakeryIdAndName(bakeryId, name);
    }

    @Override
    public boolean existsByBakeryIdAndNameAndIdNot(Long bakeryId, String name, Long id) {
        return sizeEntityRepository.existsByBakeryIdAndNameAndIdNot(bakeryId, name, id);
    }
}
