package com.albinos.ordering.domain.model.shoppingcart;

import com.albinos.ordering.domain.model.customer.CustomerAlreadyHaveShoppingCartException;
import com.albinos.ordering.domain.model.customer.CustomerNotFoundException;
import com.albinos.ordering.domain.model.customer.Customers;
import com.albinos.ordering.domain.model.DomainService;
import com.albinos.ordering.domain.model.customer.CustomerId;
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
