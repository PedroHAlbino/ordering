package com.albinos.ordering.infrastructure.persistence.disassembler;

import com.albinos.ordering.domain.model.entity.ShoppingCart;
import com.albinos.ordering.domain.model.entity.ShoppingCartItem;
import com.albinos.ordering.domain.model.valueobject.Money;
import com.albinos.ordering.domain.model.valueobject.ProductName;
import com.albinos.ordering.domain.model.valueobject.Quantity;
import com.albinos.ordering.domain.model.valueobject.id.CustomerId;
import com.albinos.ordering.domain.model.valueobject.id.ProductId;
import com.albinos.ordering.domain.model.valueobject.id.ShoppingCartId;
import com.albinos.ordering.domain.model.valueobject.id.ShoppingCartItemId;
import com.albinos.ordering.infrastructure.persistence.entity.ShoppingCartItemPersistenceEntity;
import com.albinos.ordering.infrastructure.persistence.entity.ShoppingCartPersistenceEntity;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class ShoppingCartPersistenceEntityDisassembler {

    public ShoppingCart toDomainEntity(ShoppingCartPersistenceEntity persistenceEntity) {
        return ShoppingCart.existing()
                .id(new ShoppingCartId(persistenceEntity.getId()))
                .customerId(new CustomerId(persistenceEntity.getCustomerId()))
                .totalAmount(new Money(persistenceEntity.getTotalAmount()))
                .totalItems(new Quantity(persistenceEntity.getTotalItems()))
                .createdAt(persistenceEntity.getCreatedAt())
                .items(toItems(persistenceEntity.getItems()))
                .version(persistenceEntity.getVersion())
                .build();
    }

    private Set<ShoppingCartItem> toItems(Set<ShoppingCartItemPersistenceEntity> itemsPersistence) {
        if (itemsPersistence == null || itemsPersistence.isEmpty()) {
            return new HashSet<>();
        }
        return itemsPersistence.stream()
                .map(this::toItem)
                .collect(Collectors.toCollection(HashSet::new));
    }

    private ShoppingCartItem toItem(ShoppingCartItemPersistenceEntity itemPersistence) {
        return ShoppingCartItem.existing()
                .id(new ShoppingCartItemId(itemPersistence.getId()))
                .productId(new ProductId(itemPersistence.getProductId()))
                .productName(new ProductName(itemPersistence.getProductName()))
                .price(new Money(itemPersistence.getPrice()))
                .quantity(new Quantity(itemPersistence.getQuantity()))
                .totalAmount(new Money(itemPersistence.getTotalAmount()))
                .available(itemPersistence.getAvailable())
                .build();
    }
}
