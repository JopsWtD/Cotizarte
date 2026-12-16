package com.cotizarte.backend.application.usecases.user;

import com.cotizarte.backend.application.port.in.user.IDeactivateUserUseCase;
import com.cotizarte.backend.application.port.out.UserRepositoryPort;
import com.cotizarte.backend.domain.exception.UserAlreadyInactiveException;
import com.cotizarte.backend.domain.exception.UserNotFoundException;
import com.cotizarte.backend.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class DeactivateUserUseCaseImpl implements IDeactivateUserUseCase {

    private final UserRepositoryPort userRepositoryPort;

    @Override
    public void deactivateUser(Long id) {
        User user = userRepositoryPort.findById(id).orElseThrow(() -> new
                UserNotFoundException("No existe un usuario con el ID: "+id));

        if (!user.isActive()) {
            throw new UserAlreadyInactiveException("Este usuario ya se encuentra desactivado.");
        }

        user.setActive(false);
        userRepositoryPort.save(user);
    }
}
