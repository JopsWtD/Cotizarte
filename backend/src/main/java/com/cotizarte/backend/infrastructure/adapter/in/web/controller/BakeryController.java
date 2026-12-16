package com.cotizarte.backend.infrastructure.adapter.in.web.controller;

import com.cotizarte.backend.application.dto.BakerySearchCriteria;
import com.cotizarte.backend.application.port.in.bakery.IActivateBakeryUseCase;
import com.cotizarte.backend.application.port.in.bakery.ICreateBakeryUseCase;
import com.cotizarte.backend.application.port.in.bakery.IDeactivateBakeryUseCase;
import com.cotizarte.backend.application.port.in.bakery.IRetrieveBakeryUseCase;
import com.cotizarte.backend.application.port.in.bakery.IUpdateBakeryUseCase;
import com.cotizarte.backend.application.response.ApiResponse;
import com.cotizarte.backend.application.response.CotizArtePageResponse;
import com.cotizarte.backend.application.utils.ResponseBuilder;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.request.BakeryRequest;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.BakeryResponse;
import com.cotizarte.backend.infrastructure.adapter.in.web.mapper.BakeryWebMapper;

/**
 * Administración de las reposterías del administrador autenticado.
 * La consulta pública del marketplace está en CatalogController (/api/catalog).
 */
@RestController
@RequestMapping("/api/bakeries")
@RequiredArgsConstructor
public class BakeryController {

    private final ICreateBakeryUseCase createBakeryUseCase;
    private final IRetrieveBakeryUseCase retrieveBakeryUseCase;
    private final IUpdateBakeryUseCase updateBakeryUseCase;
    private final IActivateBakeryUseCase activateBakeryUseCase;
    private final IDeactivateBakeryUseCase deactivateBakeryUseCase;
    private final BakeryWebMapper bakeryWebMapper;

    @PostMapping
    public ResponseEntity<ApiResponse<BakeryResponse>> create(@Valid @RequestBody BakeryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ResponseBuilder.successMessage("Repostería creada correctamente.",
                bakeryWebMapper.toResponse(createBakeryUseCase.createBakery(bakeryWebMapper.toDomain(request)))));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<CotizArtePageResponse<BakeryResponse>>> listOwn(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Boolean active,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        BakerySearchCriteria criteria = BakerySearchCriteria.builder().name(name).active(active).build();
        return ResponseEntity.ok(ResponseBuilder.successMessage("Reposterías consultadas correctamente.",
                CotizArtePageResponse.from(retrieveBakeryUseCase.searchOwn(criteria, pageable), bakeryWebMapper::toResponse)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BakeryResponse>> getOwn(@PathVariable Long id) {
        return ResponseEntity.ok(ResponseBuilder.successMessage("Repostería consultada correctamente.",
                bakeryWebMapper.toResponse(retrieveBakeryUseCase.getOwnBakeryById(id))));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BakeryResponse>> update(@PathVariable Long id, @Valid @RequestBody BakeryRequest request) {
        return ResponseEntity.ok(ResponseBuilder.successMessage("Repostería actualizada correctamente.",
                bakeryWebMapper.toResponse(updateBakeryUseCase.updateBakery(id, bakeryWebMapper.toDomain(request)))));
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<ApiResponse<Void>> activate(@PathVariable Long id) {
        activateBakeryUseCase.activateBakery(id);
        return ResponseEntity.ok(ResponseBuilder.successMessage("Repostería activada correctamente."));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<ApiResponse<Void>> deactivate(@PathVariable Long id) {
        deactivateBakeryUseCase.deactivateBakery(id);
        return ResponseEntity.ok(ResponseBuilder.successMessage("Repostería desactivada correctamente."));
    }
}
