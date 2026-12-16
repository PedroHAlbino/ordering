package com.albinos.ordering.infrastructure.persistence.disassembler;

import com.albinos.ordering.domain.model.entity.Order;
import com.albinos.ordering.domain.model.entity.OrderItem;
import com.albinos.ordering.domain.model.entity.OrderStatus;
import com.albinos.ordering.domain.model.entity.PaymentMethod;
import com.albinos.ordering.domain.model.valueobject.Address;
import com.albinos.ordering.domain.model.valueobject.Billing;
import com.albinos.ordering.domain.model.valueobject.Document;
import com.albinos.ordering.domain.model.valueobject.Email;
import com.albinos.ordering.domain.model.valueobject.FullName;
import com.albinos.ordering.domain.model.valueobject.Money;
import com.albinos.ordering.domain.model.valueobject.Phone;
import com.albinos.ordering.domain.model.valueobject.ProductName;
import com.albinos.ordering.domain.model.valueobject.Quantity;
import com.albinos.ordering.domain.model.valueobject.Recipient;
import com.albinos.ordering.domain.model.valueobject.Shipping;
import com.albinos.ordering.domain.model.valueobject.ZipCode;
import com.albinos.ordering.domain.model.valueobject.id.CustomerId;
import com.albinos.ordering.domain.model.valueobject.id.OrderId;
import com.albinos.ordering.domain.model.valueobject.id.OrderItemId;
import com.albinos.ordering.domain.model.valueobject.id.ProductId;
import com.albinos.ordering.infrastructure.persistence.embeddable.AddressEmbeddable;
import com.albinos.ordering.infrastructure.persistence.embeddable.BillingEmbeddable;
import com.albinos.ordering.infrastructure.persistence.embeddable.RecipientEmbeddable;
import com.albinos.ordering.infrastructure.persistence.embeddable.ShippingEmbeddable;
import com.albinos.ordering.infrastructure.persistence.entity.OrderItemPersistenceEntity;
import com.albinos.ordering.infrastructure.persistence.entity.OrderPersistenceEntity;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class OrderPersistenceEntityDisassembler {

    public Order toDomainEntity(OrderPersistenceEntity persistenceEntity){
        return Order.existing()
                .id(new OrderId(persistenceEntity.getId()))
                .customerId(new CustomerId(persistenceEntity.getCustomer().getId()))
                .totalAmount(new Money(persistenceEntity.getTotalAmount()))
                .totalItems(new Quantity(persistenceEntity.getTotalItems()))
                .status(OrderStatus.valueOf(persistenceEntity.getStatus()))
                .paymentMethod(persistenceEntity.getPaymentMethod() != null
                        ? PaymentMethod.valueOf(persistenceEntity.getPaymentMethod()) : null)
                .placedAt(persistenceEntity.getPlacedAt())
                .paidAt(persistenceEntity.getPaidAt())
                .canceledAt(persistenceEntity.getCanceledAt())
                .readyAt(persistenceEntity.getReadyAt())
                .items(toOrderItems(persistenceEntity.getItems()))
                .version(persistenceEntity.getVersion())
                .billing(toBilling(persistenceEntity.getBilling()))
                .shippin(toShipping(persistenceEntity.getShipping()))
                .build();
    }

    private Set<OrderItem> toOrderItems(Set<OrderItemPersistenceEntity> itemsPersistence) {
        if (itemsPersistence == null || itemsPersistence.isEmpty()) {
            return new HashSet<>();
        }
        return itemsPersistence.stream()
                .map(this::toOrderItem)
                .collect(Collectors.toCollection(HashSet::new));
    }

    private OrderItem toOrderItem(OrderItemPersistenceEntity itemPersistence) {
        return OrderItem.existing()
                .id(new OrderItemId(itemPersistence.getId()))
                .orderId(new OrderId(itemPersistence.getOrderId()))
                .productId(new ProductId(itemPersistence.getProductId()))
                .productName(new ProductName(itemPersistence.getProductName()))
                .price(new Money(itemPersistence.getPrice()))
                .quantity(new Quantity(itemPersistence.getQuantity()))
                .totalAmount(new Money(itemPersistence.getTotalAmount()))
                .build();
    }

    private Billing toBilling(BillingEmbeddable billingEmbeddable) {
        if (billingEmbeddable == null) {
            return null;
        }
        return Billing.builder()
                .fullName(new FullName(billingEmbeddable.getFirstName(), billingEmbeddable.getLastName()))
                .document(new Document(billingEmbeddable.getDocument()))
                .phone(new Phone(billingEmbeddable.getPhone()))
                .email(new Email(billingEmbeddable.getEmail()))
                .address(toAddress(billingEmbeddable.getAddress()))
                .build();
    }

    private Shipping toShipping(ShippingEmbeddable shippingEmbeddable) {
        if (shippingEmbeddable == null) {
            return null;
        }
        return Shipping.builder()
                .cost(new Money(shippingEmbeddable.getCost()))
                .expectedDate(shippingEmbeddable.getExpectedDate())
                .address(toAddress(shippingEmbeddable.getAddress()))
                .recipient(toRecipient(shippingEmbeddable.getRecipient()))
                .build();
    }

    private Address toAddress(AddressEmbeddable addressEmbeddable) {
        if (addressEmbeddable == null) {
            return null;
        }
        return Address.builder()
                .street(addressEmbeddable.getStreet())
                .number(addressEmbeddable.getNumber())
                .complement(addressEmbeddable.getComplement())
                .neighborhood(addressEmbeddable.getNeighborhood())
                .city(addressEmbeddable.getCity())
                .state(addressEmbeddable.getState())
                .zipCode(addressEmbeddable.getZipCode() != null ? new ZipCode(addressEmbeddable.getZipCode()) : null)
                .build();
    }

    private Recipient toRecipient(RecipientEmbeddable recipientEmbeddable) {
        if (recipientEmbeddable == null) {
            return null;
        }
        return Recipient.builder()
                .fullName(new FullName(recipientEmbeddable.getFirstName(), recipientEmbeddable.getLastName()))
                .document(new Document(recipientEmbeddable.getDocument()))
                .phone(new Phone(recipientEmbeddable.getPhone()))
                .build();
    }
}
