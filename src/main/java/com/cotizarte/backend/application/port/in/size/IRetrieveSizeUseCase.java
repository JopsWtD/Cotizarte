package com.cotizarte.backend.application.port.in.size;

import com.cotizarte.backend.domain.model.Size;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IRetrieveSizeUseCase {

    Page<Size> getOwnSizes(Long bakeryId, Boolean active, Pageable pageable);

    Size getOwnSizeById(Long bakeryId, Long id);
}
