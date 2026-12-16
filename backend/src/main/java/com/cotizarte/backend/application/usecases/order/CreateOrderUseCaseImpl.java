package com.cotizarte.backend.application.usecases.order;

import com.cotizarte.backend.domain.model.*;
import com.cotizarte.backend.domain.enums.*;
import com.cotizarte.backend.domain.exception.*;
import com.cotizarte.backend.application.port.out.*;
import com.cotizarte.backend.application.dto.*;
import com.cotizarte.backend.application.port.in.order.ICreateOrderUseCase;
import com.cotizarte.backend.application.services.OperationsAccessService;
import java.util.*;
import java.time.LocalDateTime;
import java.math.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service @RequiredArgsConstructor
@Transactional
public class CreateOrderUseCaseImpl implements ICreateOrderUseCase {
    private final OperationsAccessService access;
    private final com.cotizarte.backend.application.services.InventoryConsumptionService inventory;
    private final CustomerRepositoryPort customers;
    private final AddressRepositoryPort addresses;
    private final AvailabilitySlotRepositoryPort slots;
    private final ProductRepositoryPort products;
    private final ProductVariantRepositoryPort variants;
    private final SizeRepositoryPort sizes;
    private final RecipeRepositoryPort recipes;
    private final OrderRepositoryPort orders;
    private final OrderDetailRepositoryPort orderDetails;
    private final InvoiceRepositoryPort invoices;
    private final InvoiceDetailRepositoryPort invoiceDetails;
    @Override public Order createOrder(Long bakeryId, CheckoutCommand command) {
        Actor actor = access.actor();
        access.customer(actor.id());
        access.conflict(customers.findById(actor.id()).isPresent(), "La cuenta no tiene un perfil de cliente.");
        Bakery bakery = access.lockBakery(bakeryId);
        access.conflict(bakery.isActive(), "La repostería no está disponible.");
        Address address = addresses.findById(command.addressId()).orElseThrow(() -> new CotizArteNotFoundException("Dirección no encontrada."));
        access.sameScope(address.getCustomerId(), actor.id());
        AvailabilitySlot slot = slots.findById(command.availabilitySlotId()).orElseThrow(() -> new CotizArteNotFoundException("Horario no encontrado."));
        access.sameScope(slot.getBakeryId(), bakeryId);
        LocalDateTime now = LocalDateTime.now();
        access.conflict(slot.getStatus() == AvailabilitySlotStatus.AVAILABLE && slot.getStartDatetime().isAfter(now)
                && orders.findByAvailabilitySlotId(slot.getId()).isEmpty(), "Horario no disponible.");
        access.require(command.items() != null && !command.items().isEmpty() && command.items().size() <= 100, "El pedido debe contener de 1 a 100 líneas.");
        Set<Long> unique = new HashSet<>();
        List<OrderDetail> details = new ArrayList<>();
        List<InvoiceDetail> billDetails = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO.setScale(2);
        for (OrderLineCommand line : command.items()) {
            access.require(line != null && line.productVariantId() != null && line.quantity() != null && line.quantity() > 0 && line.quantity() <= 1000,
                    "Cantidad de producto inválida.");
            access.require(unique.add(line.productVariantId()), "No repitas una variante: indica la cantidad total en una sola línea.");
            ProductVariant v = variants.findById(line.productVariantId()).orElseThrow(() -> new CotizArteNotFoundException("Variante no encontrada."));
            Product p = products.findById(v.getProductId()).orElseThrow(() -> new CotizArteNotFoundException("Producto no encontrado."));
            access.sameScope(p.getBakeryId(), bakeryId);
            access.conflict(p.isActive() && v.isActive(), "Producto o variante no disponible.");
            Recipe recipe = recipes.findById(v.getRecipeId()).orElseThrow(() -> new CotizArteNotFoundException("Receta no encontrada."));
            access.sameScope(recipe.getBakeryId(), bakeryId);
            access.conflict(recipe.isActive(), "La receta no está disponible.");
            BigDecimal weight = v.getWeight();
            if (v.getSizeId() != null) {
                Size size = sizes.findById(v.getSizeId()).orElseThrow(() -> new CotizArteNotFoundException("Tamaño no encontrado."));
                access.sameScope(size.getBakeryId(), bakeryId);
                access.conflict(size.isActive(), "El tamaño no está disponible.");
                weight = size.getWeight();
            }
            access.require(weight != null && weight.signum() > 0 && v.getPrice() != null && v.getPrice().signum() >= 0
                    && v.getUnits() != null && v.getUnits() > 0, "Variante inválida.");
            BigDecimal unitPrice = v.getPrice().setScale(2, RoundingMode.UNNECESSARY);
            BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(line.quantity()));
            total = total.add(subtotal);
            access.require(total.compareTo(new BigDecimal("9999999999.99")) <= 0, "El total excede el límite permitido.");
            details.add(OrderDetail.builder().productVariantId(v.getId()).unitPrice(unitPrice).quantity(line.quantity())
                    .unitsPerVariant(v.getUnits()).finalWeight(weight).subtotal(subtotal).build());
            billDetails.add(InvoiceDetail.builder().productVariantId(v.getId()).description(invoiceDescription(p.getName(), v.getName()))
                    .quantity(line.quantity()).unitPrice(unitPrice).subtotal(subtotal).build());
        }
        inventory.checkAvailable(Order.builder().bakeryId(bakeryId).details(details).build());
        slot.setStatus(AvailabilitySlotStatus.RESERVED);
        slots.save(slot);
        Order order = orders.save(Order.builder().customerId(actor.id()).bakeryId(bakeryId).addressId(address.getId())
                .availabilitySlotId(slot.getId()).status(OrderStatus.PENDING).totalAmount(total).deliveryAddress(address.getRawAddress())
                .createdAt(now).updatedAt(now).build());
        details.forEach(detail -> detail.setOrderId(order.getId()));
        order.setDetails(orderDetails.saveAll(details));
        Invoice invoice = invoices.save(Invoice.builder().orderId(order.getId()).bakeryId(bakeryId)
                .invoiceNumber("CT-" + UUID.randomUUID().toString().replace("-", "").substring(0, 26))
                .totalAmount(total).paymentStatus(PaymentStatus.PENDING).issuedAt(now).build());
        billDetails.forEach(detail -> detail.setInvoiceId(invoice.getId()));
        invoiceDetails.saveAll(billDetails);
        return order;
    }
    private String invoiceDescription(String product, String variant) {
        String description = product + " - " + variant;
        int points = description.codePointCount(0, description.length());
        return points <= 200 ? description : description.substring(0, description.offsetByCodePoints(0, 200));
    }
}
