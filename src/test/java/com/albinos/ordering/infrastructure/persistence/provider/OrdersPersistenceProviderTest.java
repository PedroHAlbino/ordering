package com.albinos.ordering.infrastructure.persistence.provider;

import com.albinos.ordering.domain.model.entity.Order;
import com.albinos.ordering.domain.model.entity.OrderStatus;
import com.albinos.ordering.domain.model.entity.OrderTestDataBuilder;
import com.albinos.ordering.domain.model.entity.CustomerTestDataBuilder;
import com.albinos.ordering.domain.model.repository.Customers;
import com.albinos.ordering.infrastructure.persistence.assembler.CustomerPersistenceEntityAssembler;
import com.albinos.ordering.infrastructure.persistence.assembler.OrderPersistenceEntityAssembler;
import com.albinos.ordering.infrastructure.persistence.disassembler.CustomerPersistenceEntityDisassembler;
import com.albinos.ordering.infrastructure.persistence.config.SpringDataAutidingConfig;
import com.albinos.ordering.infrastructure.persistence.disassembler.OrderPersistenceEntityDisassembler;
import com.albinos.ordering.infrastructure.persistence.repository.OrderPersistenceEntityRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
@DataJpaTest
@Import({
        OrdersPersistenceProvider.class,
        OrderPersistenceEntityAssembler.class,
        OrderPersistenceEntityDisassembler.class,
        SpringDataAutidingConfig.class,
        CustomersPersistenceProvider.class,
        CustomerPersistenceEntityAssembler.class,
        CustomerPersistenceEntityDisassembler.class
})
class OrdersPersistenceProviderTest {

    private OrdersPersistenceProvider persistenceProvider;
    private OrderPersistenceEntityRepository entityRepository;
    private Customers customers;

    @Autowired
    public OrdersPersistenceProviderTest(OrdersPersistenceProvider persistenceProvider,
                                         OrderPersistenceEntityRepository entityRepository,
                                         Customers customers) {
        this.persistenceProvider = persistenceProvider;
        this.entityRepository = entityRepository;
        this.customers = customers;
    }

    @BeforeEach
    public void setup() {
        if (!customers.exists(CustomerTestDataBuilder.DEFAULT_CUSTOMER_ID)) {
            customers.add(CustomerTestDataBuilder.existingCustomer()
                    .id(CustomerTestDataBuilder.DEFAULT_CUSTOMER_ID)
                    .build());
        }
    }

    @Test
    public void shouldUpdateAndKeepPersistenceEntityState() {
        Order order = OrderTestDataBuilder.anOrder().status(OrderStatus.PLACED).build();
        long orderId = order.id().valeu().toLong();
        persistenceProvider.add(order);

        var persistenceEntity = entityRepository.findById(orderId).orElseThrow();

        Assertions.assertThat(persistenceEntity.getStatus()).isEqualTo(OrderStatus.PLACED.name());

        Assertions.assertThat(persistenceEntity.getCreatedByUserId()).isNotNull();
        Assertions.assertThat(persistenceEntity.getLastModifiedAt()).isNotNull();
        Assertions.assertThat(persistenceEntity.getLastModifiedByUserId()).isNotNull();

        order = persistenceProvider.ofId(order.id()).orElseThrow();
        order.markAsPaid();
        persistenceProvider.add(order);

        persistenceEntity = entityRepository.findById(orderId).orElseThrow();

        Assertions.assertThat(persistenceEntity.getStatus()).isEqualTo(OrderStatus.PAID.name());

        Assertions.assertThat(persistenceEntity.getCreatedByUserId()).isNotNull();
        Assertions.assertThat(persistenceEntity.getLastModifiedAt()).isNotNull();
        Assertions.assertThat(persistenceEntity.getLastModifiedByUserId()).isNotNull();

    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void shouldAddFindAndNotFaildWhenNoTransaction(){
        Order order = OrderTestDataBuilder.anOrder().build();

        persistenceProvider.add(order);

        Order savedOrder = persistenceProvider.ofId(order.id()).orElseThrow();

        Assertions.assertThat(savedOrder).isNotNull();

    }

}