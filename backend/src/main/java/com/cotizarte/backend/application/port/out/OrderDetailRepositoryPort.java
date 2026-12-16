package com.cotizarte.backend.application.port.out;

import com.cotizarte.backend.domain.model.OrderDetail;
import java.util.List;

public interface OrderDetailRepositoryPort {
    List<OrderDetail> findByOrderId(Long orderId);
    List<OrderDetail> saveAll(List<OrderDetail> models);
}
