package com.cotizarte.backend.application.port.out;

import com.cotizarte.backend.application.dto.BakerySearchCriteria;
import com.cotizarte.backend.domain.model.Bakery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface BakeryRepositoryPort {

    Bakery save(Bakery bakery);

    Optional<Bakery> findById(Long id);

    /**
     * Recupera la repostería adquiriendo un bloqueo PESSIMISTIC_WRITE sobre su fila.
     * Debe invocarse dentro de la transacción del caso de uso llamante; el bloqueo se libera al confirmar
     * o revertir esa transacción. Toda escritura del catálogo o del inventario de una repostería debe
     * tomar este bloqueo antes de leer o modificar sus datos.
     */
    Optional<Bakery> findByIdForUpdate(Long id);

    Page<Bakery> search(BakerySearchCriteria criteria, Pageable pageable);

}
