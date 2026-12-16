package com.cotizarte.backend.infrastructure.adapter.in.web.controller;

import com.cotizarte.backend.application.port.in.availabilityslot.*;
import com.cotizarte.backend.domain.model.AvailabilitySlot;
import com.cotizarte.backend.application.dto.*;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.request.AvailabilitySlotRequest;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.AvailabilitySlotResponse;
import com.cotizarte.backend.infrastructure.adapter.in.web.mapper.AvailabilitySlotWebMapper;
import com.cotizarte.backend.application.response.ApiResponse;
import com.cotizarte.backend.application.response.CotizArtePageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bakeries/{bakeryId}/availability-slots")
@RequiredArgsConstructor
public class AvailabilitySlotController {
    private final ICreateAvailabilitySlotUseCase createUseCase;
    private final IRetrieveAvailabilitySlotUseCase retrieveUseCase;
    private final IUpdateAvailabilitySlotUseCase updateUseCase;
    private final IDeleteAvailabilitySlotUseCase deleteUseCase;
    private final AvailabilitySlotWebMapper mapper;

    @PostMapping
    public ResponseEntity<ApiResponse<AvailabilitySlotResponse>> create(@PathVariable Long bakeryId, @Valid @RequestBody AvailabilitySlotRequest request) {
        AvailabilitySlot saved = createUseCase.createAvailabilitySlot(bakeryId, mapper.toDomain(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(success("Registro creado.", mapper.toResponse(saved)));
    }
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AvailabilitySlotResponse>> get(@PathVariable Long bakeryId, @PathVariable Long id) {
        return ResponseEntity.ok(success("Registro encontrado.", mapper.toResponse(retrieveUseCase.getAvailabilitySlotById(bakeryId, id))));
    }
    @GetMapping
    public ResponseEntity<ApiResponse<CotizArtePageResponse<AvailabilitySlotResponse>>> search(@PathVariable Long bakeryId, @ModelAttribute AvailabilitySlotSearchCriteria criteria, @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(success("Resultados.", CotizArtePageResponse.from(retrieveUseCase.search(bakeryId, criteria, pageable), mapper::toResponse)));
    }
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AvailabilitySlotResponse>> update(@PathVariable Long bakeryId, @PathVariable Long id, @Valid @RequestBody AvailabilitySlotRequest request) {
        return ResponseEntity.ok(success("Registro actualizado.", mapper.toResponse(updateUseCase.updateAvailabilitySlot(bakeryId, id, mapper.toDomain(request)))));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long bakeryId, @PathVariable Long id) {
        deleteUseCase.deleteAvailabilitySlot(bakeryId, id);
        return ResponseEntity.ok(success("Registro eliminado."));
    }
    private static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder().status(true).message(message).data(data).build();
    }
    private static ApiResponse<Void> success(String message) {
        return success(message, null);
    }
}
