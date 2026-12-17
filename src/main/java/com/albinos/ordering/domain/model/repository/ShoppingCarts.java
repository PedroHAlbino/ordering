package com.albinos.ordering.domain.model.repository;

import com.albinos.ordering.domain.model.entity.ShoppingCart;
import com.albinos.ordering.domain.model.valueobject.id.CustomerId;
import com.albinos.ordering.domain.model.valueobject.id.ShoppingCartId;

import java.util.Optional;

public interface ShoppingCarts extends RemoveCapableRepositoy<ShoppingCart, ShoppingCartId> {

    Optional<ShoppingCart> ofCustomer(CustomerId customerId);
}
