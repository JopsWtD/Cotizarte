package com.cotizarte.backend.application.port.in.bakeryadmin;

import com.cotizarte.backend.domain.model.BakeryAdmin;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IRetrieveBakeryAdminUseCase {

    BakeryAdmin getBakeryAdminById(Long id);

    Page<BakeryAdmin> search(Pageable pageable);
}
