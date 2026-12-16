package com.cotizarte.backend.application.port.in.bakery;

import com.cotizarte.backend.application.dto.BakerySearchCriteria;
import com.cotizarte.backend.domain.model.Bakery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IRetrieveBakeryUseCase {

    /** Consulta pública del marketplace: solo reposterías activas. */
    Bakery getActiveBakeryById(Long id);

    /** Consulta pública del marketplace: el filtro active se fuerza a true. */
    Page<Bakery> searchActive(BakerySearchCriteria criteria, Pageable pageable);

    /** Repostería del administrador autenticado, activa o inactiva. */
    Bakery getOwnBakeryById(Long id);

    /** Reposterías del administrador autenticado. */
    Page<Bakery> searchOwn(BakerySearchCriteria criteria, Pageable pageable);
}
