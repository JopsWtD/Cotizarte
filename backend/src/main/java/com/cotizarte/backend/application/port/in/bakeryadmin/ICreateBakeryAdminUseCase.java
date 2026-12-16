package com.cotizarte.backend.application.port.in.bakeryadmin;

import com.cotizarte.backend.domain.model.BakeryAdmin;
import com.cotizarte.backend.domain.model.User;

public interface ICreateBakeryAdminUseCase {
    BakeryAdmin createBakeryAdmin(User user);
}
