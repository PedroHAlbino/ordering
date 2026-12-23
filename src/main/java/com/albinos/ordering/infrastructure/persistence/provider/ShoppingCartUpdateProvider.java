package com.albinos.ordering.infrastructure.persistence.provider;

import com.albinos.ordering.domain.model.service.ShoppingCartProductAdjustmentService;
import com.albinos.ordering.domain.model.valueobject.Money;
import com.albinos.ordering.domain.model.valueobject.id.ProductId;
import com.albinos.ordering.infrastructure.persistence.repository.ShoppingCartPersistenceEntityRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ShoppingCartUpdateProvider implements ShoppingCartProductAdjustmentService {

    private final ShoppingCartPersistenceEntityRepository shoppingCartPersistenceEntityRepository;

    @Override
    @Transactional
    public void adjustPrice(ProductId productId, Money updatedPrice) {

        shoppingCartPersistenceEntityRepository.updateItemPrice(productId.value(), updatedPrice.value());
        shoppingCartPersistenceEntityRepository.recalculateTotalsForCartsWithProduct(productId.value());
    }

    @Override
    public void changeAvailability(ProductId productId, boolean available) {
        shoppingCartPersistenceEntityRepository.updateItemAvailability(productId.value(), available);
    }
}
