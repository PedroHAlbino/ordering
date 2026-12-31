package com.albinos.ordering.domain.model.customer;

import com.albinos.ordering.domain.model.IdGenerator;

import java.util.Objects;
import java.util.UUID;

public record CustomerId(UUID value) {

    public CustomerId{

        Objects.requireNonNull(value);
    }

    public CustomerId(){
        this(IdGenerator.generateTimeBasedUUID());
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
