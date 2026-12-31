package com.albinos.ordering.domain.model.repository;

import com.albinos.ordering.domain.model.customer.Customer;
import com.albinos.ordering.domain.model.customer.Customers;
import com.albinos.ordering.domain.model.entity.CustomerTestDataBuilder;
import com.albinos.ordering.domain.model.commons.Email;
import com.albinos.ordering.domain.model.commons.FullName;
import com.albinos.ordering.domain.model.customer.LoyaltyPoints;
import com.albinos.ordering.domain.model.customer.CustomerId;
import com.albinos.ordering.infrastructure.persistence.assembler.CustomerPersistenceEntityAssembler;
import com.albinos.ordering.infrastructure.persistence.config.SpringDataAutidingConfig;
import com.albinos.ordering.infrastructure.persistence.disassembler.CustomerPersistenceEntityDisassembler;
import com.albinos.ordering.infrastructure.persistence.provider.CustomersPersistenceProvider;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

@DataJpaTest
@Import({
        CustomersPersistenceProvider.class,
        CustomerPersistenceEntityAssembler.class,
        CustomerPersistenceEntityDisassembler.class,
        SpringDataAutidingConfig.class
})
class CustomersIT {

    private final Customers customers;

    @Autowired
    CustomersIT(Customers customers) {
        this.customers = customers;
    }

    @Test
    public void shouldPersistAndFind() {
        Customer original = CustomerTestDataBuilder.existingCustomer().build();
        CustomerId customerId = original.id();

        customers.add(original);

        Customer saved = customers.ofId(customerId).orElseThrow();

        assertThat(saved).satisfies(
                c -> assertThat(c.id()).isEqualTo(customerId),
                c -> assertThat(c.fullName()).isEqualTo(original.fullName()),
                c -> assertThat(c.birthDate()).isEqualTo(original.birthDate()),
                c -> assertThat(c.email()).isEqualTo(original.email()),
                c -> assertThat(c.phone()).isEqualTo(original.phone()),
                c -> assertThat(c.document()).isEqualTo(original.document()),
                c -> assertThat(c.isPromotionNotificationsAllowed()).isEqualTo(original.isPromotionNotificationsAllowed()),
                c -> assertThat(c.isArchived()).isEqualTo(original.isArchived()),
                c -> assertThat(c.loyaltyPoints()).isEqualTo(original.loyaltyPoints()),
                c -> assertThat(c.address()).isEqualTo(original.address()),
                c -> assertThat(c.version()).isNotNull()
        );
    }

    @Test
    public void shouldUpdateExistingCustomerAndIncrementVersion() {
        Customer customer = CustomerTestDataBuilder.existingCustomer().build();
        customers.add(customer);
        Long firstVersion = customer.version();

        customer = customers.ofId(customer.id()).orElseThrow();
        customer.changeName(new FullName("Mary", "Jane"));
        customer.addLoyaltyPoints(new LoyaltyPoints(10));
        customers.add(customer);

        Customer saved = customers.ofId(customer.id()).orElseThrow();

        assertThat(saved.fullName()).isEqualTo(new FullName("Mary", "Jane"));
        assertThat(saved.loyaltyPoints().value()).isEqualTo(10);
        assertThat(saved.version()).isGreaterThan(firstVersion);
        assertThat(customer.version()).isEqualTo(saved.version());
    }

    @Test
    public void shouldNotAllowStaleUpdates() {
        Customer customer = CustomerTestDataBuilder.existingCustomer().build();
        customers.add(customer);

        Customer customerT1 = customers.ofId(customer.id()).orElseThrow();
        Customer customerT2 = customers.ofId(customer.id()).orElseThrow();

        customerT1.changeName(new FullName("Mary", "Jane"));
        customers.add(customerT1);

        customerT2.changeName(new FullName("Peter", "Parker"));

        assertThatExceptionOfType(ObjectOptimisticLockingFailureException.class)
                .isThrownBy(() -> customers.add(customerT2));

        Customer saved = customers.ofId(customer.id()).orElseThrow();
        assertThat(saved.fullName()).isEqualTo(new FullName("Mary", "Jane"));
    }

    @Test
    public void shouldCountAndCheckExistence() {
        Customer customer = CustomerTestDataBuilder.existingCustomer().build();

        assertThat(customers.exists(customer.id())).isFalse();
        assertThat(customers.count()).isZero();

        customers.add(customer);

        assertThat(customers.exists(customer.id())).isTrue();
        assertThat(customers.exists(new CustomerId())).isFalse();
        assertThat(customers.count()).isEqualTo(1L);
    }

    @Test
    public void shouldFindByEmail() {
        Customer customer = CustomerTestDataBuilder.brandNewCustomer().build();
        customers.add(customer);

        Optional<Customer> customerOptional = customers.ofEmail(customer.email());

        Assertions.assertThat(customerOptional).isPresent();
    }

    @Test
    public void shouldReturnIfEmailIsInUse() {
        Customer customer = CustomerTestDataBuilder.brandNewCustomer().build();
        customers.add(customer);

        Assertions.assertThat(customers.isEmailUnique(customer.email(), customer.id())).isTrue();
        Assertions.assertThat(customers.isEmailUnique(customer.email(), new CustomerId())).isFalse();
        Assertions.assertThat(customers.isEmailUnique(new Email("alex@gmail.com"), new CustomerId())).isTrue();
    }


}
