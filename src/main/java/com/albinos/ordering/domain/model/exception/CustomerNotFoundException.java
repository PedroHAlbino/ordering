package com.albinos.ordering.domain.model.exception;

import com.albinos.ordering.domain.model.valueobject.id.CustomerId;

import static com.albinos.ordering.domain.model.exception.ErrorMessages.ERROR_CUSTOMER_NOT_FOUND;

public class CustomerNotFoundException extends DomainException {

    public CustomerNotFoundException(CustomerId customerId) {
        super(String.format(ERROR_CUSTOMER_NOT_FOUND, customerId));
    }
}
