package com.albinos.ordering.domain.model.exception;

import com.albinos.ordering.domain.model.valueobject.id.ShoppingCartId;

import static com.albinos.ordering.domain.model.exception.ErrorMessages.ERROR_SHOPPING_CART_CANT_PROCEED_TO_CHECKOUT;

public class ShoppingCartCantProceedToCheckoutException extends DomainException {

    public ShoppingCartCantProceedToCheckoutException(ShoppingCartId id) {
        super(String.format(ERROR_SHOPPING_CART_CANT_PROCEED_TO_CHECKOUT, id));
    }
}
