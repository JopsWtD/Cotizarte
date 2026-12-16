package com.cotizarte.backend.application.port.in.order;

import com.cotizarte.backend.domain.model.Order;
import com.cotizarte.backend.application.dto.CheckoutCommand;

public interface ICreateOrderUseCase { Order createOrder(Long bakeryId, CheckoutCommand command); }
