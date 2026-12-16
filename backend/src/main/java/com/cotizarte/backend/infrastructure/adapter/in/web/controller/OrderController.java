package com.cotizarte.backend.infrastructure.adapter.in.web.controller;

import com.cotizarte.backend.application.port.in.order.*;
import com.cotizarte.backend.infrastructure.adapter.in.web.mapper.OrderWebMapper;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.request.*;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.OrderResponse;
import com.cotizarte.backend.application.response.ApiResponse;
import com.cotizarte.backend.application.response.CotizArtePageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController @RequiredArgsConstructor
public class OrderController {
    private final ICreateOrderUseCase create;
    private final IRetrieveOrderUseCase retrieve;
    private final IUpdateOrderStatusUseCase update;
    private final OrderWebMapper mapper;
    @PostMapping("/api/bakeries/{bakeryId}/orders")
    public ResponseEntity<ApiResponse<OrderResponse>> create(@PathVariable Long bakeryId, @Valid @RequestBody CreateOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(success("Pedido registrado.", mapper.toResponse(create.createOrder(bakeryId, mapper.toCommand(request)))));
    }
    @GetMapping("/api/orders/{id}")
    public ResponseEntity<ApiResponse<OrderResponse>> get(@PathVariable Long id) {
        return ResponseEntity.ok(success("Pedido encontrado.", mapper.toResponse(retrieve.getOrderById(id))));
    }
    @GetMapping("/api/orders")
    public ResponseEntity<ApiResponse<CotizArtePageResponse<OrderResponse>>> myOrders(@PageableDefault(size=20, sort="id") Pageable pageable) {
        return ResponseEntity.ok(success("Pedidos.", CotizArtePageResponse.from(retrieve.searchMyOrders(pageable), mapper::toResponse)));
    }
    @GetMapping("/api/bakeries/{bakeryId}/orders")
    public ResponseEntity<ApiResponse<CotizArtePageResponse<OrderResponse>>> bakeryOrders(@PathVariable Long bakeryId, @PageableDefault(size=20, sort="id") Pageable pageable) {
        return ResponseEntity.ok(success("Pedidos.", CotizArtePageResponse.from(retrieve.searchBakeryOrders(bakeryId, pageable), mapper::toResponse)));
    }
    @PatchMapping("/api/bakeries/{bakeryId}/orders/{id}/status")
    public ResponseEntity<ApiResponse<OrderResponse>> status(@PathVariable Long bakeryId, @PathVariable Long id, @Valid @RequestBody UpdateOrderStatusRequest request) {
        return ResponseEntity.ok(success("Estado actualizado.", mapper.toResponse(update.updateStatus(bakeryId, id, request.status()))));
    }
    private static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder().status(true).message(message).data(data).build();
    }
    private static ApiResponse<Void> success(String message) {
        return success(message, null);
    }
}
