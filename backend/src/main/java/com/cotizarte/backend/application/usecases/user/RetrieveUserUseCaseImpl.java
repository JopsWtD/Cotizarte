package com.cotizarte.backend.application.usecases.user;

import com.cotizarte.backend.application.dto.UserSearchCriteria;
import com.cotizarte.backend.application.port.in.user.IRetrieveUserUseCase;
import com.cotizarte.backend.application.port.out.UserRepositoryPort;
import com.cotizarte.backend.domain.exception.UserNotFoundException;
import com.cotizarte.backend.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RetrieveUserUseCaseImpl implements IRetrieveUserUseCase {

    private final UserRepositoryPort userRepositoryPort;

    @Override
    public User getUserById(Long id) {
        return userRepositoryPort.findById(id)
                .orElseThrow(() -> new UserNotFoundException("No existe un usuario con el ID: " + id));
    }

    @Override
    public Page<User> search(UserSearchCriteria userSearchCriteria, Pageable pageable) {
        UserSearchCriteria criteria = userSearchCriteria != null ? userSearchCriteria : new UserSearchCriteria();
        return userRepositoryPort.search(criteria, pageable);
    }
}
