package com.albinos.ordering.infrastructure.persistence.repository;

import com.albinos.ordering.infrastructure.persistence.config.SpringDataAutidingConfig;
import com.albinos.ordering.infrastructure.persistence.entity.CustomerPersistenceEntity;
import com.albinos.ordering.infrastructure.persistence.entity.CustomerPersistenceEntityTestDataBuilder;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import(SpringDataAutidingConfig.class)
class CustomerPersistenceEntityRepositoryIT {

    private final CustomerPersistenceEntityRepository repository;

    @Autowired
    CustomerPersistenceEntityRepositoryIT(CustomerPersistenceEntityRepository repository) {
        this.repository = repository;
    }

    @Test
    public void shouldPersist() {
        CustomerPersistenceEntity entity = CustomerPersistenceEntityTestDataBuilder.existingCustomer().build();

        repository.saveAndFlush(entity);

        Assertions.assertThat(repository.existsById(entity.getId())).isTrue();

        CustomerPersistenceEntity saved = repository.findById(entity.getId()).orElseThrow();
        Assertions.assertThat(saved.getFirstName()).isEqualTo("John");
        Assertions.assertThat(saved.getAddress().getZipCode()).isEqualTo("12345");
        Assertions.assertThat(saved.getVersion()).isNotNull();
    }

    @Test
    public void shouldCount() {
        Assertions.assertThat(repository.count()).isZero();
    }

    @Test
    public void shouldSetAuditingValues() {
        CustomerPersistenceEntity entity = CustomerPersistenceEntityTestDataBuilder.existingCustomer().build();
        entity = repository.saveAndFlush(entity);

        Assertions.assertThat(entity.getCreatedByUserId()).isNotNull();
        Assertions.assertThat(entity.getLastModifiedAt()).isNotNull();
        Assertions.assertThat(entity.getLastModifiedByUserId()).isNotNull();
    }
}
