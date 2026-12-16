package com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper;

import com.cotizarte.backend.domain.model.BakeryAdmin;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.BakeryAdminEntity;

public final class BakeryAdminMapper {

    private BakeryAdminMapper() {
    }

    public static BakeryAdmin toModel(BakeryAdminEntity entity) {

        if (entity == null) return null;

        return BakeryAdmin.builder().user(UserMapper.toModel(entity.getUser())).build();
    }
}
