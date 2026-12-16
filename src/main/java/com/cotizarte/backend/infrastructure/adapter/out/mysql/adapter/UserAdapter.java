package com.cotizarte.backend.infrastructure.adapter.out.mysql.adapter;

import com.cotizarte.backend.application.dto.UserSearchCriteria;
import com.cotizarte.backend.application.port.out.UserRepositoryPort;
import com.cotizarte.backend.domain.model.User;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.helper.UserSpecification;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper.UserMapper;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.repository.UserEntityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UserAdapter implements UserRepositoryPort {

    private final UserEntityRepository userEntityRepository;

    @Override
    public User save(User user) {
        return UserMapper.toModel(userEntityRepository.save(UserMapper.toEntity(user)));
    }

    @Override
    public Optional<User> findById(Long id) {
        return userEntityRepository.findById(id).map(UserMapper::toModel);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userEntityRepository.findByEmail(email).map(UserMapper::toModel);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userEntityRepository.existsByEmail(email);
    }

    @Override
    public Page<User> search(UserSearchCriteria userSearchCriteria, Pageable pageable) {
        return userEntityRepository.findAll(UserSpecification.fromCriteria(userSearchCriteria), pageable)
                .map(UserMapper::toModel);
    }
}
