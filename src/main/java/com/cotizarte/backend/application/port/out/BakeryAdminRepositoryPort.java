package com.cotizarte.backend.application.port.out;

import com.cotizarte.backend.domain.model.BakeryAdmin;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface BakeryAdminRepositoryPort {

    BakeryAdmin save(BakeryAdmin bakeryAdmin);

    Optional<BakeryAdmin> findById(Long id);

    boolean existsById(Long id);

    Page<BakeryAdmin> search(Pageable pageable);

}
