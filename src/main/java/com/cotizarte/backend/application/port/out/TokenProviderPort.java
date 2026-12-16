package com.cotizarte.backend.application.port.out;

import com.cotizarte.backend.application.dto.AuthToken;
import com.cotizarte.backend.domain.model.User;

public interface TokenProviderPort {

    AuthToken generateToken(User user);

}
