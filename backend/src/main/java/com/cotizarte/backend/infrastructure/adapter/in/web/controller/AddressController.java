package com.cotizarte.backend.infrastructure.adapter.in.web.controller;

import com.cotizarte.backend.application.port.in.address.ICreateAddressUseCase;
import com.cotizarte.backend.application.port.in.address.IDeleteAddressUseCase;
import com.cotizarte.backend.application.port.in.address.IRetrieveAddressUseCase;
import com.cotizarte.backend.application.port.in.address.IUpdateAddressUseCase;
import com.cotizarte.backend.application.response.ApiResponse;
import com.cotizarte.backend.application.response.CotizArtePageResponse;
import com.cotizarte.backend.application.utils.ResponseBuilder;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.request.AddressRequest;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.AddressResponse;
import com.cotizarte.backend.infrastructure.adapter.in.web.mapper.AddressWebMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Direcciones del cliente autenticado. El ID del cliente se toma del token.
 */
@RestController
@RequestMapping("/api/customers/me/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final ICreateAddressUseCase createAddressUseCase;
    private final IRetrieveAddressUseCase retrieveAddressUseCase;
    private final IUpdateAddressUseCase updateAddressUseCase;
    private final IDeleteAddressUseCase deleteAddressUseCase;
    private final AddressWebMapper addressWebMapper;

    @PostMapping
    public ResponseEntity<ApiResponse<AddressResponse>> create(@Valid @RequestBody AddressRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ResponseBuilder.successMessage("Dirección registrada correctamente.",
                addressWebMapper.toResponse(createAddressUseCase.createAddress(addressWebMapper.toDomain(request)))));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<CotizArtePageResponse<AddressResponse>>> list(
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(ResponseBuilder.successMessage("Direcciones consultadas correctamente.",
                CotizArtePageResponse.from(retrieveAddressUseCase.getOwnAddresses(pageable), addressWebMapper::toResponse)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AddressResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ResponseBuilder.successMessage("Dirección consultada correctamente.",
                addressWebMapper.toResponse(retrieveAddressUseCase.getOwnAddressById(id))));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AddressResponse>> update(@PathVariable Long id, @Valid @RequestBody AddressRequest request) {
        return ResponseEntity.ok(ResponseBuilder.successMessage("Dirección actualizada correctamente.",
                addressWebMapper.toResponse(updateAddressUseCase.updateAddress(id, addressWebMapper.toDomain(request)))));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        deleteAddressUseCase.deleteAddress(id);
        return ResponseEntity.ok(ResponseBuilder.successMessage("Dirección eliminada correctamente."));
    }
}
