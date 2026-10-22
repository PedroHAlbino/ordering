package com.albinos.ordering.infrastructure.persistence.assembler;

import com.albinos.ordering.domain.model.entity.Order;
import com.albinos.ordering.domain.model.valueobject.Address;
import com.albinos.ordering.domain.model.valueobject.Billing;
import com.albinos.ordering.domain.model.valueobject.Recipient;
import com.albinos.ordering.domain.model.valueobject.Shipping;
import com.albinos.ordering.infrastructure.persistence.embeddable.AddressEmbeddable;
import com.albinos.ordering.infrastructure.persistence.embeddable.BillingEmbeddable;
import com.albinos.ordering.infrastructure.persistence.embeddable.RecipientEmbeddable;
import com.albinos.ordering.infrastructure.persistence.embeddable.ShippingEmbeddable;
import com.albinos.ordering.infrastructure.persistence.entity.OrderPersistenceEntity;
import org.springframework.stereotype.Component;

@Component
public class OrderPersistenceEntityAssembler {

    public OrderPersistenceEntity fromDomain(Order order){
        return merge(new OrderPersistenceEntity(), order);
    }

    public OrderPersistenceEntity merge(OrderPersistenceEntity orderPersistenceEntity, Order order){
        orderPersistenceEntity.setId(order.id().valeu().toLong());
        orderPersistenceEntity.setCustomerId(order.customerId().value());
        orderPersistenceEntity.setTotalAmount(order.totalAmount().value());
        orderPersistenceEntity.setTotalItems(order.totalItems().value());
        orderPersistenceEntity.setStatus(order.status().name());
        orderPersistenceEntity.setPaymentMethod(order.paymentMethod() != null ? order.paymentMethod().name() : null);
        orderPersistenceEntity.setPlacedAt(order.placedAt());
        orderPersistenceEntity.setPaidAt(order.paidAt());
        orderPersistenceEntity.setCanceledAt(order.canceledAt());
        orderPersistenceEntity.setReadyAt(order.readyAt());
        orderPersistenceEntity.setVersion(order.version());
        orderPersistenceEntity.setBilling(toBillingEmbeddable(order.billing()));
        orderPersistenceEntity.setShipping(toShippingEmbeddable(order.shippin()));
        return orderPersistenceEntity;
    }

    private BillingEmbeddable toBillingEmbeddable(Billing billing) {
        if (billing == null) {
            return null;
        }
        return BillingEmbeddable.builder()
                .firstName(billing.fullName().firstName())
                .lastName(billing.fullName().lastName())
                .document(billing.document().value())
                .phone(billing.phone().value())
                .email(billing.email().value())
                .address(toAddressEmbeddable(billing.address()))
                .build();
    }

    private ShippingEmbeddable toShippingEmbeddable(Shipping shipping) {
        if (shipping == null) {
            return null;
        }
        return ShippingEmbeddable.builder()
                .cost(shipping.cost().value())
                .expectedDate(shipping.expectedDate())
                .address(toAddressEmbeddable(shipping.address()))
                .recipient(toRecipientEmbeddable(shipping.recipient()))
                .build();
    }

    private AddressEmbeddable toAddressEmbeddable(Address address) {
        if (address == null) {
            return null;
        }
        return AddressEmbeddable.builder()
                .street(address.street())
                .number(address.number())
                .complement(address.complement())
                .neighborhood(address.neighborhood())
                .city(address.city())
                .state(address.state())
                .zipCode(address.zipCode() != null ? address.zipCode().value() : null)
                .build();
    }

    private RecipientEmbeddable toRecipientEmbeddable(Recipient recipient) {
        if (recipient == null) {
            return null;
        }
        return RecipientEmbeddable.builder()
                .firstName(recipient.fullName().firstName())
                .lastName(recipient.fullName().lastName())
                .document(recipient.document().value())
                .phone(recipient.phone().value())
                .build();
    }
}
