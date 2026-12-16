package com.cotizarte.backend.application.port.in.user;

import com.cotizarte.backend.domain.model.User;

public interface IActivateUserUseCase {

    void activateUser(Long id);

}
