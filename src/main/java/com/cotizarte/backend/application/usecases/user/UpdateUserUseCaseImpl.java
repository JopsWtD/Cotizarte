package com.cotizarte.backend.application.usecases.user;

import com.cotizarte.backend.application.port.in.user.IUpdateUserUseCase;
import com.cotizarte.backend.application.port.out.UserRepositoryPort;
import com.cotizarte.backend.domain.exception.UserNotFoundException;
import com.cotizarte.backend.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class UpdateUserUseCaseImpl implements IUpdateUserUseCase {

    private final UserRepositoryPort userRepositoryPort;

    @Override
    public User updateUser(Long id, User user) {

        User existingUser = userRepositoryPort.findById(id).orElseThrow(() -> new
                UserNotFoundException("No existe un usuario con el ID: "+id));

        if (!existingUser.getEmail().equalsIgnoreCase(user.getEmail())) {
            User existingUserWithEmail = userRepositoryPort.findByEmail(user.getEmail()).orElse(null);
            if (existingUserWithEmail != null) {
                throw new IllegalStateException("Ya existe un usuario con ese email: "+user.getEmail());
            }
        }

        return userRepositoryPort.save(existingUser.toBuilder().id(user.getId()).email(user.getEmail()).password(user.getPassword())
                .firstName(user.getFirstName()).middleName(user.getFirstName()).surname(user.getSurname())
                .secondSurname(user.getSecondSurname()).phone(user.getPhone()).role(user.getRole()).active(user.isActive()).build());
    }
}
