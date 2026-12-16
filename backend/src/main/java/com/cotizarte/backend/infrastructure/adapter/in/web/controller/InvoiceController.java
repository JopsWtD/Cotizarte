package com.cotizarte.backend.infrastructure.adapter.in.web.controller;

import com.cotizarte.backend.application.port.in.invoice.*;
import com.cotizarte.backend.infrastructure.adapter.in.web.mapper.InvoiceWebMapper;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.InvoiceResponse;
import com.cotizarte.backend.application.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController @RequiredArgsConstructor
public class InvoiceController {
    private final IRetrieveInvoiceUseCase retrieve;
    private final IMarkInvoicePaidUseCase paid;
    private final InvoiceWebMapper mapper;
    @GetMapping("/api/orders/{orderId}/invoice")
    public ResponseEntity<ApiResponse<InvoiceResponse>> get(@PathVariable Long orderId) {
        return ResponseEntity.ok(success("Factura encontrada.", mapper.toResponse(retrieve.getInvoiceByOrderId(orderId))));
    }
    @PatchMapping("/api/bakeries/{bakeryId}/orders/{orderId}/invoice/pay")
    public ResponseEntity<ApiResponse<InvoiceResponse>> pay(@PathVariable Long bakeryId, @PathVariable Long orderId) {
        return ResponseEntity.ok(success("Pago registrado.", mapper.toResponse(paid.markPaid(bakeryId, orderId))));
    }
    private static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder().status(true).message(message).data(data).build();
    }
    private static ApiResponse<Void> success(String message) {
        return success(message, null);
    }
}
