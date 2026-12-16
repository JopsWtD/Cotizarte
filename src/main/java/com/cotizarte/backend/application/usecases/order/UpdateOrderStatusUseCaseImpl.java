package com.cotizarte.backend.application.usecases.order;

import com.cotizarte.backend.domain.model.*;
import com.cotizarte.backend.domain.enums.*;
import com.cotizarte.backend.domain.service.OrderTransitionService;
import com.cotizarte.backend.application.port.out.*;
import com.cotizarte.backend.domain.exception.*;
import com.cotizarte.backend.application.port.in.order.IUpdateOrderStatusUseCase;
import com.cotizarte.backend.application.services.*;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service @RequiredArgsConstructor
@Transactional
public class UpdateOrderStatusUseCaseImpl implements IUpdateOrderStatusUseCase {
    private final OperationsAccessService access;
    private final OrderAccessService orderAccess;
    private final InventoryConsumptionService inventory;
    private final OrderRepositoryPort orders;
    private final InvoiceRepositoryPort invoices;
    private final AvailabilitySlotRepositoryPort slots;
    @Override public Order updateStatus(Long bakeryId, Long orderId, OrderStatus target) {
        Bakery bakery = access.lockBakery(bakeryId);
        Order order = orderAccess.load(orderId);
        access.sameScope(order.getBakeryId(), bakeryId);
        Actor actor = access.actor();
        if (actor.role() == Role.CUSTOMER) {
            access.customer(order.getCustomerId());
            if (target != OrderStatus.CANCELLED) throw new CotizArteForbiddenException("El cliente solo puede cancelar pedidos pendientes.");
        } else if (!access.owns(bakery)) throw new CotizArteForbiddenException("No administras esta repostería.");
        OrderStatus old = order.getStatus();
        boolean valid = new OrderTransitionService().isAllowed(old, target);
        access.conflict(valid, "Transición de estado no permitida: " + old + " -> " + target);
        orderAccess.withDetails(order);
        if (target == OrderStatus.IN_PROGRESS) inventory.consume(order);
        if (target == OrderStatus.CANCELLED) {
            Invoice invoice = invoices.findByOrderId(orderId).orElseThrow(() -> new CotizArteNotFoundException("Factura no encontrada."));
            access.conflict(invoice.getPaymentStatus() == PaymentStatus.PENDING, "No se puede cancelar un pedido ya pagado automáticamente.");
            invoice.setPaymentStatus(PaymentStatus.CANCELLED);
            invoices.save(invoice);
            AvailabilitySlot slot = slots.findById(order.getAvailabilitySlotId()).orElseThrow(() -> new CotizArteNotFoundException("Horario no encontrado."));
            // La FK y el UNIQUE de orders.availability_slot_id impiden reutilizar el mismo cupo.
            slot.setStatus(AvailabilitySlotStatus.BLOCKED);
            slots.save(slot);
        }
        order.setStatus(target);
        order.setUpdatedAt(LocalDateTime.now());
        return orderAccess.withDetails(orders.save(order));
    }
}
