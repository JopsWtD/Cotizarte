package com.cotizarte.backend.application.usecases.bakeryadmin;

import com.cotizarte.backend.application.port.in.bakeryadmin.ICreateBakeryAdminUseCase;
import com.cotizarte.backend.application.port.out.BakeryAdminRepositoryPort;
import com.cotizarte.backend.application.port.out.UserRepositoryPort;
import com.cotizarte.backend.domain.enums.Role;
import com.cotizarte.backend.domain.exception.EmailAlreadyExistsException;
import com.cotizarte.backend.domain.model.BakeryAdmin;
import com.cotizarte.backend.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateBakeryAdminUseCaseImpl implements ICreateBakeryAdminUseCase {

    private final UserRepositoryPort userRepositoryPort;
    private final BakeryAdminRepositoryPort bakeryAdminRepositoryPort;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public BakeryAdmin createBakeryAdmin(User user) {

        String email = user.getEmail().trim();

        if (userRepositoryPort.existsByEmail(email)) {
            throw new EmailAlreadyExistsException("Ya existe un usuario registrado con el correo: " + email);
        }

        User userToSave = user.toBuilder()
                .id(null)
                .email(email)
                .password(passwordEncoder.encode(user.getPassword()))
                .role(Role.BAKERY_ADMIN)
                .active(true)
                .build();

        User savedUser = userRepositoryPort.save(userToSave);

        return bakeryAdminRepositoryPort.save(BakeryAdmin.builder().user(savedUser).build());
    }
}
