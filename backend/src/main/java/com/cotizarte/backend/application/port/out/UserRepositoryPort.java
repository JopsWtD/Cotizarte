package com.cotizarte.backend.application.port.out;

import com.cotizarte.backend.application.dto.UserSearchCriteria;
import com.cotizarte.backend.domain.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface UserRepositoryPort {

    User save(User user);

    Optional<User> findById(Long id);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    Page<User> search(UserSearchCriteria userSearchCriteria, Pageable pageable);

}
