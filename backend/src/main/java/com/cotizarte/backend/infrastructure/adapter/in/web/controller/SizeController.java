package com.cotizarte.backend.infrastructure.adapter.in.web.controller;

import com.cotizarte.backend.application.port.in.size.IChangeSizeStatusUseCase;
import com.cotizarte.backend.application.port.in.size.ICreateSizeUseCase;
import com.cotizarte.backend.application.port.in.size.IRetrieveSizeUseCase;
import com.cotizarte.backend.application.port.in.size.IUpdateSizeUseCase;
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
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.request.SizeRequest;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.SizeResponse;
import com.cotizarte.backend.infrastructure.adapter.in.web.mapper.SizeWebMapper;

@RestController
@RequestMapping("/api/bakeries/{bakeryId}/sizes")
@RequiredArgsConstructor
public class SizeController {

    private final ICreateSizeUseCase createSizeUseCase;
    private final IRetrieveSizeUseCase retrieveSizeUseCase;
    private final IUpdateSizeUseCase updateSizeUseCase;
    private final IChangeSizeStatusUseCase changeSizeStatusUseCase;
    private final SizeWebMapper sizeWebMapper;

    @PostMapping
    public ResponseEntity<ApiResponse<SizeResponse>> create(@PathVariable Long bakeryId, @Valid @RequestBody SizeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ResponseBuilder.successMessage("Tamaño creado correctamente.",
                sizeWebMapper.toResponse(createSizeUseCase.createSize(bakeryId, sizeWebMapper.toDomain(request)))));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<CotizArtePageResponse<SizeResponse>>> list(
            @PathVariable Long bakeryId,
            @RequestParam(required = false) Boolean active,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(ResponseBuilder.successMessage("Tamaños consultados correctamente.",
                CotizArtePageResponse.from(retrieveSizeUseCase.getOwnSizes(bakeryId, active, pageable), sizeWebMapper::toResponse)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SizeResponse>> getById(@PathVariable Long bakeryId, @PathVariable Long id) {
        return ResponseEntity.ok(ResponseBuilder.successMessage("Tamaño consultado correctamente.",
                sizeWebMapper.toResponse(retrieveSizeUseCase.getOwnSizeById(bakeryId, id))));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<SizeResponse>> update(@PathVariable Long bakeryId, @PathVariable Long id,
                                                            @Valid @RequestBody SizeRequest request) {
        return ResponseEntity.ok(ResponseBuilder.successMessage("Tamaño actualizado correctamente.",
                sizeWebMapper.toResponse(updateSizeUseCase.updateSize(bakeryId, id, sizeWebMapper.toDomain(request)))));
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<ApiResponse<Void>> activate(@PathVariable Long bakeryId, @PathVariable Long id) {
        changeSizeStatusUseCase.activateSize(bakeryId, id);
        return ResponseEntity.ok(ResponseBuilder.successMessage("Tamaño activado correctamente."));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<ApiResponse<Void>> deactivate(@PathVariable Long bakeryId, @PathVariable Long id) {
        changeSizeStatusUseCase.deactivateSize(bakeryId, id);
        return ResponseEntity.ok(ResponseBuilder.successMessage("Tamaño desactivado correctamente."));
    }
}
