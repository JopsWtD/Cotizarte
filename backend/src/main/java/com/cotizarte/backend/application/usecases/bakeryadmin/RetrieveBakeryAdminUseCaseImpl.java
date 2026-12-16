package com.cotizarte.backend.application.usecases.bakeryadmin;

import com.cotizarte.backend.application.port.in.bakeryadmin.IRetrieveBakeryAdminUseCase;
import com.cotizarte.backend.application.port.out.BakeryAdminRepositoryPort;
import com.cotizarte.backend.domain.exception.BakeryAdminNotFoundException;
import com.cotizarte.backend.domain.model.BakeryAdmin;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RetrieveBakeryAdminUseCaseImpl implements IRetrieveBakeryAdminUseCase {

    private final BakeryAdminRepositoryPort bakeryAdminRepositoryPort;

    @Override
    public BakeryAdmin getBakeryAdminById(Long id) {
        return bakeryAdminRepositoryPort.findById(id)
                .orElseThrow(() -> new BakeryAdminNotFoundException("No existe un administrador de repostería con el ID: " + id));
    }

    @Override
    public Page<BakeryAdmin> search(Pageable pageable) {
        return bakeryAdminRepositoryPort.search(pageable);
    }
}
