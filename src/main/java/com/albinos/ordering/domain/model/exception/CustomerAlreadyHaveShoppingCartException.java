package com.albinos.ordering.domain.model.exception;

import com.albinos.ordering.domain.model.valueobject.id.CustomerId;

import static com.albinos.ordering.domain.model.exception.ErrorMessages.ERROR_CUSTOMER_ALREADY_HAVE_SHOPPING_CART;

public class CustomerAlreadyHaveShoppingCartException extends DomainException {

    public CustomerAlreadyHaveShoppingCartException(CustomerId customerId) {
        super(String.format(ERROR_CUSTOMER_ALREADY_HAVE_SHOPPING_CART, customerId));
    }
}
