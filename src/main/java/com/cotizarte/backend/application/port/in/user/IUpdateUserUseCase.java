package com.cotizarte.backend.application.port.in.user;

import com.cotizarte.backend.domain.model.User;

public interface IUpdateUserUseCase {

    User updateUser (Long id, User user);

}
