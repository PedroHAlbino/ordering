package com.albinos.ordering.infrastructure.persistence.assembler;

import com.albinos.ordering.domain.model.shoppingcart.ShoppingCart;
import com.albinos.ordering.domain.model.shoppingcart.ShoppingCartItem;
import com.albinos.ordering.infrastructure.persistence.entity.ShoppingCartItemPersistenceEntity;
import com.albinos.ordering.infrastructure.persistence.entity.ShoppingCartPersistenceEntity;
import com.albinos.ordering.infrastructure.persistence.repository.CustomerPersistenceEntityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ShoppingCartPersistenceEntityAssembler {

    private final CustomerPersistenceEntityRepository customerPersistenceEntityRepository;

    public ShoppingCartPersistenceEntity fromDomain(ShoppingCart shoppingCart) {
        return merge(new ShoppingCartPersistenceEntity(), shoppingCart);
    }

    public ShoppingCartPersistenceEntity merge(ShoppingCartPersistenceEntity persistenceEntity,
                                               ShoppingCart shoppingCart) {
        persistenceEntity.setId(shoppingCart.id().value().toLong());
        persistenceEntity.setCustomer(
                customerPersistenceEntityRepository.getReferenceById(shoppingCart.customerId().value())
        );
        persistenceEntity.setTotalAmount(shoppingCart.totalAmount().value());
        persistenceEntity.setTotalItems(shoppingCart.totalItems().value());
        persistenceEntity.setCreatedAt(shoppingCart.createdAt());
        persistenceEntity.setVersion(shoppingCart.version());
        persistenceEntity.replaceItems(mergeItems(shoppingCart, persistenceEntity));
        return persistenceEntity;
    }

    private Set<ShoppingCartItemPersistenceEntity> mergeItems(ShoppingCart shoppingCart,
                                                              ShoppingCartPersistenceEntity persistenceEntity) {
        Set<ShoppingCartItem> newOrUpdatedItems = shoppingCart.items();
        if (newOrUpdatedItems == null || newOrUpdatedItems.isEmpty()) {
            return new HashSet<>();
        }

        Set<ShoppingCartItemPersistenceEntity> existingItems = persistenceEntity.getItems();
        if (existingItems == null || existingItems.isEmpty()) {
            return newOrUpdatedItems.stream()
                    .map(this::fromDomain)
                    .collect(Collectors.toSet());
        }

        Map<Long, ShoppingCartItemPersistenceEntity> existingMap = existingItems.stream()
                .collect(Collectors.toMap(ShoppingCartItemPersistenceEntity::getId, item -> item));

        return newOrUpdatedItems.stream()
                .map(item -> {
                    ShoppingCartItemPersistenceEntity itemPersistence = existingMap.getOrDefault(
                            item.id().value().toLong(), new ShoppingCartItemPersistenceEntity()
                    );
                    return mergeItem(itemPersistence, item);
                })
                .collect(Collectors.toSet());
    }

    public ShoppingCartItemPersistenceEntity fromDomain(ShoppingCartItem item) {
        return mergeItem(new ShoppingCartItemPersistenceEntity(), item);
    }

    private ShoppingCartItemPersistenceEntity mergeItem(ShoppingCartItemPersistenceEntity itemPersistence,
                                                        ShoppingCartItem item) {
        itemPersistence.setId(item.id().value().toLong());
        itemPersistence.setProductId(item.productId().value());
        itemPersistence.setProductName(item.productName().value());
        itemPersistence.setPrice(item.price().value());
        itemPersistence.setQuantity(item.quantity().value());
        itemPersistence.setTotalAmount(item.totalAmount().value());
        itemPersistence.setAvailable(item.available());
        return itemPersistence;
    }
}
