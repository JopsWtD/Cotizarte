package com.cotizarte.backend.infrastructure.adapter.out.mysql.adapter;

import com.cotizarte.backend.application.port.out.BakeryAdminRepositoryPort;
import com.cotizarte.backend.domain.model.BakeryAdmin;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.BakeryAdminEntity;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper.BakeryAdminMapper;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.repository.BakeryAdminEntityRepository;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.repository.UserEntityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class BakeryAdminAdapter implements BakeryAdminRepositoryPort {

    private final BakeryAdminEntityRepository bakeryAdminEntityRepository;
    private final UserEntityRepository userEntityRepository;

    @Override
    public BakeryAdmin save(BakeryAdmin bakeryAdmin) {
        Long userId = bakeryAdmin.getUser().getId();

        BakeryAdminEntity entity = bakeryAdminEntityRepository.findById(userId)
                .orElseGet(() -> BakeryAdminEntity.builder()
                        .user(userEntityRepository.getReferenceById(userId))
                        .build());

        return BakeryAdminMapper.toModel(bakeryAdminEntityRepository.save(entity));
    }

    @Override
    public Optional<BakeryAdmin> findById(Long id) {
        return bakeryAdminEntityRepository.findById(id).map(BakeryAdminMapper::toModel);
    }

    @Override
    public boolean existsById(Long id) {
        return bakeryAdminEntityRepository.existsById(id);
    }

    @Override
    public Page<BakeryAdmin> search(Pageable pageable) {
        return bakeryAdminEntityRepository.findAll(pageable).map(BakeryAdminMapper::toModel);
    }
}
