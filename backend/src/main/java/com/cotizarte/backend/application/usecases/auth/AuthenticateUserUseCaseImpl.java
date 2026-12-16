package com.cotizarte.backend.application.usecases.auth;

import com.cotizarte.backend.application.dto.AuthToken;
import com.cotizarte.backend.application.dto.AuthenticationResult;
import com.cotizarte.backend.application.port.in.auth.IAuthenticateUserUseCase;
import com.cotizarte.backend.application.port.out.TokenProviderPort;
import com.cotizarte.backend.application.port.out.UserRepositoryPort;
import com.cotizarte.backend.domain.exception.InactiveUserException;
import com.cotizarte.backend.domain.exception.InvalidCredentialsException;
import com.cotizarte.backend.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthenticateUserUseCaseImpl implements IAuthenticateUserUseCase {

    private static final String INVALID_CREDENTIALS = "El correo electrónico o la contraseña son incorrectos.";

    private final UserRepositoryPort userRepositoryPort;
    private final PasswordEncoder passwordEncoder;
    private final TokenProviderPort tokenProviderPort;

    @Override
    @Transactional(readOnly = true)
    public AuthenticationResult authenticate(String email, String password) {

        User user = userRepositoryPort.findByEmail(email.trim())
                .orElseThrow(() -> new InvalidCredentialsException(INVALID_CREDENTIALS));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new InvalidCredentialsException(INVALID_CREDENTIALS);
        }

        if (!user.isActive()) {
            throw new InactiveUserException("La cuenta se encuentra desactivada.");
        }

        AuthToken authToken = tokenProviderPort.generateToken(user);

        return new AuthenticationResult(authToken.token(), authToken.expiresAt(), user);
    }
}
