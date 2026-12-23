package com.albinos.ordering.domain.model.service;

import com.albinos.ordering.domain.model.entity.ShoppingCart;
import com.albinos.ordering.domain.model.exception.CustomerAlreadyHaveShoppingCartException;
import com.albinos.ordering.domain.model.exception.CustomerNotFoundException;
import com.albinos.ordering.domain.model.repository.Customers;
import com.albinos.ordering.domain.model.repository.ShoppingCarts;
import com.albinos.ordering.domain.model.utility.DomainService;
import com.albinos.ordering.domain.model.valueobject.id.CustomerId;
import lombok.RequiredArgsConstructor;

import java.util.Objects;

@DomainService
@RequiredArgsConstructor
public class ShoppingService {

    private final ShoppingCarts shoppingCarts;
    private final Customers customers;

    public ShoppingCart startShopping(CustomerId customerId) {
        Objects.requireNonNull(customerId);

        if (!customers.exists(customerId)) {
            throw new CustomerNotFoundException(customerId);
        }

        if (shoppingCarts.ofCustomer(customerId).isPresent()) {
            throw new CustomerAlreadyHaveShoppingCartException(customerId);
        }

        return ShoppingCart.startShopping(customerId);
    }
}
