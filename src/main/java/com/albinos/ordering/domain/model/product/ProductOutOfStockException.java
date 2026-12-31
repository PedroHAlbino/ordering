package com.albinos.ordering.domain.model.product;

import com.albinos.ordering.domain.model.ErrorMessages;

import com.albinos.ordering.domain.model.DomainException;

public class ProductOutOfStockException extends DomainException {

    public ProductOutOfStockException(ProductId id) {
        super(String.format(ErrorMessages.ERROR_PRODUCT_IS_OUT_OF_STOCK, id));
    }
}
