package com.albinos.ordering.domain.model.service;

import com.albinos.ordering.domain.model.entity.Customer;
import com.albinos.ordering.domain.model.exception.CustomerEmailIsInUseException;
import com.albinos.ordering.domain.model.repository.Customers;
import com.albinos.ordering.domain.model.utility.DomainService;
import com.albinos.ordering.domain.model.valueobject.*;
import com.albinos.ordering.domain.model.valueobject.id.CustomerId;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@DomainService
public class CustomerRegistrationService {

    private final Customers customers;

    public Customer register(
        FullName fullName, BirthDate birthDate, Email email,
        Phone phone, Document document, Boolean promotionNotificationsAllowed,
        Address address
    ){
        Customer customer = Customer.brandNew()
                .id(new CustomerId())
                .fullName(fullName)
                .birthDate(birthDate)
                .email(email)
                .phone(phone)
                .document(document)
                .promotionNotificationsAllowed(promotionNotificationsAllowed)
                .address(address)
                .build();

        verifyEmailUniqueness(customer.email(), customer.id());

        return customer;
    }

    public void changeEmail(Customer customer, Email newEmail) {
        verifyEmailUniqueness(newEmail, customer.id());
        customer.changeEmail(newEmail);
    }

    private void verifyEmailUniqueness(Email email, CustomerId customerId) {
        if (!customers.isEmailUnique(email, customerId)) {
            throw new CustomerEmailIsInUseException();
        }
    }
}
