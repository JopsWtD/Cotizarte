package com.cotizarte.backend.infrastructure.adapter.in.web.controller;

import com.cotizarte.backend.application.port.in.customer.ICreateCustomerUseCase;
import com.cotizarte.backend.application.port.in.customer.IRetrieveCustomerUseCase;
import com.cotizarte.backend.application.port.out.CurrentUserPort;
import com.cotizarte.backend.application.response.ApiResponse;
import com.cotizarte.backend.application.response.CotizArtePageResponse;
import com.cotizarte.backend.application.utils.ResponseBuilder;
import com.cotizarte.backend.domain.model.Customer;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.request.RegisterUserRequest;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.CustomerResponse;
import com.cotizarte.backend.infrastructure.adapter.in.web.mapper.CustomerWebMapper;
import com.cotizarte.backend.infrastructure.adapter.in.web.mapper.UserWebMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final ICreateCustomerUseCase createCustomerUseCase;
    private final IRetrieveCustomerUseCase retrieveCustomerUseCase;
    private final CurrentUserPort currentUserPort;
    private final UserWebMapper userWebMapper;
    private final CustomerWebMapper customerWebMapper;

    @PostMapping
    public ResponseEntity<ApiResponse<CustomerResponse>> register(@Valid @RequestBody RegisterUserRequest request) {
        Customer customer = createCustomerUseCase.createCustomer(userWebMapper.toDomain(request));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ResponseBuilder.successMessage("Cliente registrado correctamente.", customerWebMapper.toResponse(customer)));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<CustomerResponse>> getMe() {
        Customer customer = retrieveCustomerUseCase.getCustomerById(currentUserPort.current().id());
        return ResponseEntity.ok(ResponseBuilder.successMessage("Cliente consultado correctamente.", customerWebMapper.toResponse(customer)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CustomerResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ResponseBuilder.successMessage("Cliente consultado correctamente.",
                customerWebMapper.toResponse(retrieveCustomerUseCase.getCustomerById(id))));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<CotizArtePageResponse<CustomerResponse>>> search(
            @PageableDefault(size = 20, sort = "userId") Pageable pageable) {
        return ResponseEntity.ok(ResponseBuilder.successMessage("Clientes consultados correctamente.",
                CotizArtePageResponse.from(retrieveCustomerUseCase.search(pageable), customerWebMapper::toResponse)));
    }
}
