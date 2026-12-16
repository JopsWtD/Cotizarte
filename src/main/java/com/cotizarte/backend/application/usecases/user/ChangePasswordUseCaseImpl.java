package com.cotizarte.backend.application.usecases.user;

import com.cotizarte.backend.application.port.in.user.IChangePasswordUseCase;
import com.cotizarte.backend.application.port.out.UserRepositoryPort;
import com.cotizarte.backend.domain.exception.InvalidPasswordException;
import com.cotizarte.backend.domain.exception.UserNotFoundException;
import com.cotizarte.backend.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ChangePasswordUseCaseImpl implements IChangePasswordUseCase {

    private final UserRepositoryPort userRepositoryPort;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void changePassword(Long id, String currentPassword, String newPassword) {

        User user = userRepositoryPort.findById(id)
                .orElseThrow(() -> new UserNotFoundException("No existe un usuario con el ID: " + id));

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new InvalidPasswordException("La contraseña actual es incorrecta.");
        }

        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new InvalidPasswordException("La nueva contraseña debe ser diferente de la actual.");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepositoryPort.save(user);
    }
}
