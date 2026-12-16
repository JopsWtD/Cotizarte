package com.cotizarte.backend.application.port.in.auth;

import com.cotizarte.backend.application.dto.AuthenticationResult;

public interface IAuthenticateUserUseCase {

    AuthenticationResult authenticate(String email, String password);

}
