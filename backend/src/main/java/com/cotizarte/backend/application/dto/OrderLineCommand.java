package com.cotizarte.backend.application.dto;

public record OrderLineCommand(Long productVariantId, Integer quantity) {}
