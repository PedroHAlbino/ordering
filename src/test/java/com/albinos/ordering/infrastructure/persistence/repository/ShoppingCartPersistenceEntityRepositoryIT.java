package com.albinos.ordering.infrastructure.persistence.repository;

import com.albinos.ordering.domain.model.entity.CustomerTestDataBuilder;
import com.albinos.ordering.infrastructure.persistence.config.SpringDataAutidingConfig;
import com.albinos.ordering.infrastructure.persistence.entity.CustomerPersistenceEntity;
import com.albinos.ordering.infrastructure.persistence.entity.CustomerPersistenceEntityTestDataBuilder;
import com.albinos.ordering.infrastructure.persistence.entity.ShoppingCartPersistenceEntity;
import com.albinos.ordering.infrastructure.persistence.entity.ShoppingCartPersistenceEntityTestDataBuilder;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.util.UUID;

@DataJpaTest
@Import(SpringDataAutidingConfig.class)
class ShoppingCartPersistenceEntityRepositoryIT {

    private final ShoppingCartPersistenceEntityRepository repository;
    private final CustomerPersistenceEntityRepository customerRepository;

    private CustomerPersistenceEntity customer;

    @Autowired
    ShoppingCartPersistenceEntityRepositoryIT(ShoppingCartPersistenceEntityRepository repository,
                                              CustomerPersistenceEntityRepository customerRepository) {
        this.repository = repository;
        this.customerRepository = customerRepository;
    }

    @BeforeEach
    public void setup() {
        UUID customerId = CustomerTestDataBuilder.DEFAULT_CUSTOMER_ID.value();
        customer = customerRepository.findById(customerId)
                .orElseGet(() -> customerRepository.saveAndFlush(
                        CustomerPersistenceEntityTestDataBuilder.aCustomer().id(customerId).build()
                ));
    }

    @Test
    public void shouldPersistWithItems() {
        ShoppingCartPersistenceEntity entity = ShoppingCartPersistenceEntityTestDataBuilder.existingShoppingCart()
                .customer(customer)
                .build();

        repository.saveAndFlush(entity);

        Assertions.assertThat(repository.existsById(entity.getId())).isTrue();

        ShoppingCartPersistenceEntity saved = repository.findById(entity.getId()).orElseThrow();
        Assertions.assertThat(saved.getItems()).hasSize(2);
        Assertions.assertThat(saved.getItems())
                .allSatisfy(i -> Assertions.assertThat(i.getShoppingCartId()).isEqualTo(entity.getId()));
    }

    @Test
    public void shouldSetAuditingValues() {
        ShoppingCartPersistenceEntity entity = ShoppingCartPersistenceEntityTestDataBuilder.existingShoppingCart()
                .customer(customer)
                .createdAt(null)
                .build();

        entity = repository.saveAndFlush(entity);

        Assertions.assertThat(entity.getCreatedByUserId()).isNotNull();
        Assertions.assertThat(entity.getCreatedAt()).isNotNull();
        Assertions.assertThat(entity.getLastModifiedAt()).isNotNull();
        Assertions.assertThat(entity.getLastModifiedByUserId()).isNotNull();

        Assertions.assertThat(entity.getItems()).allSatisfy(i -> {
            Assertions.assertThat(i.getCreatedByUserId()).isNotNull();
            Assertions.assertThat(i.getCreatedAt()).isNotNull();
            Assertions.assertThat(i.getLastModifiedAt()).isNotNull();
            Assertions.assertThat(i.getLastModifiedByUserId()).isNotNull();
        });
    }

    @Test
    public void shouldCount() {
        Assertions.assertThat(repository.count()).isZero();

        repository.saveAndFlush(ShoppingCartPersistenceEntityTestDataBuilder.existingShoppingCart()
                .customer(customer)
                .build());

        Assertions.assertThat(repository.count()).isEqualTo(1L);
    }

    @Test
    public void shouldFindByCustomerId() {
        ShoppingCartPersistenceEntity entity = ShoppingCartPersistenceEntityTestDataBuilder.existingShoppingCart()
                .customer(customer)
                .build();
        repository.saveAndFlush(entity);

        Assertions.assertThat(repository.findByCustomer_Id(customer.getId()))
                .isPresent()
                .get()
                .satisfies(c -> Assertions.assertThat(c.getId()).isEqualTo(entity.getId()));

        Assertions.assertThat(repository.findByCustomer_Id(UUID.randomUUID())).isEmpty();
    }
}
