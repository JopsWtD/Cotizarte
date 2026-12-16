package com.cotizarte.backend.application.usecases.user;

import com.cotizarte.backend.application.port.in.user.IActivateUserUseCase;
import com.cotizarte.backend.application.port.out.UserRepositoryPort;
import com.cotizarte.backend.domain.exception.UserAlreadyActiveException;
import com.cotizarte.backend.domain.exception.UserNotFoundException;
import com.cotizarte.backend.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ActivateUserUseCaseImpl implements IActivateUserUseCase {

    private final UserRepositoryPort userRepositoryPort;

    @Override
    @Transactional
    public void activateUser(Long id) {

        User user = userRepositoryPort.findById(id)
                .orElseThrow(() -> new UserNotFoundException("No existe un usuario con el ID: " + id));

        if (user.isActive()) {
            throw new UserAlreadyActiveException("Este usuario ya se encuentra activado.");
        }

        user.setActive(true);
        userRepositoryPort.save(user);
    }
}
