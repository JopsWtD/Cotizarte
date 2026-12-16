package com.cotizarte.backend.application.usecases.user;

import com.cotizarte.backend.application.port.in.user.IUpdateUserUseCase;
import com.cotizarte.backend.application.port.out.UserRepositoryPort;
import com.cotizarte.backend.domain.exception.EmailAlreadyExistsException;
import com.cotizarte.backend.domain.exception.UserNotFoundException;
import com.cotizarte.backend.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Solo modifica los datos personales. Conserva ID, contraseña, rol y estado del usuario existente.
 */
@Service
@RequiredArgsConstructor
public class UpdateUserUseCaseImpl implements IUpdateUserUseCase {

    private final UserRepositoryPort userRepositoryPort;

    @Override
    @Transactional
    public User updateUser(Long id, User user) {

        User existingUser = userRepositoryPort.findById(id)
                .orElseThrow(() -> new UserNotFoundException("No existe un usuario con el ID: " + id));

        String newEmail = user.getEmail().trim();

        if (!existingUser.getEmail().equalsIgnoreCase(newEmail)) {
            userRepositoryPort.findByEmail(newEmail)
                    .filter(other -> !other.getId().equals(id))
                    .ifPresent(other -> {
                        throw new EmailAlreadyExistsException("Ya existe un usuario registrado con el correo: " + newEmail);
                    });
        }

        existingUser.setEmail(newEmail);
        existingUser.setFirstName(user.getFirstName());
        existingUser.setMiddleName(user.getMiddleName());
        existingUser.setSurname(user.getSurname());
        existingUser.setSecondSurname(user.getSecondSurname());
        existingUser.setPhone(user.getPhone());

        return userRepositoryPort.save(existingUser);
    }
}
