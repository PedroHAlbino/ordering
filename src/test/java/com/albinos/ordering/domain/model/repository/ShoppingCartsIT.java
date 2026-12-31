package com.albinos.ordering.domain.model.repository;

import com.albinos.ordering.domain.model.shoppingcart.ShoppingCarts;

import com.albinos.ordering.domain.model.customer.Customers;
import com.albinos.ordering.domain.model.entity.CustomerTestDataBuilder;
import com.albinos.ordering.domain.model.entity.ProductTestDataBuilder;
import com.albinos.ordering.domain.model.shoppingcart.ShoppingCart;
import com.albinos.ordering.domain.model.shoppingcart.ShoppingCartItem;
import com.albinos.ordering.domain.model.entity.ShoppingCartTestDataBuilder;
import com.albinos.ordering.domain.model.commons.Quantity;
import com.albinos.ordering.domain.model.customer.CustomerId;
import com.albinos.ordering.infrastructure.persistence.assembler.CustomerPersistenceEntityAssembler;
import com.albinos.ordering.infrastructure.persistence.assembler.ShoppingCartPersistenceEntityAssembler;
import com.albinos.ordering.infrastructure.persistence.config.SpringDataAutidingConfig;
import com.albinos.ordering.infrastructure.persistence.disassembler.CustomerPersistenceEntityDisassembler;
import com.albinos.ordering.infrastructure.persistence.disassembler.ShoppingCartPersistenceEntityDisassembler;
import com.albinos.ordering.infrastructure.persistence.provider.CustomersPersistenceProvider;
import com.albinos.ordering.infrastructure.persistence.provider.ShoppingCartsPersistenceProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import({
        ShoppingCartsPersistenceProvider.class,
        ShoppingCartPersistenceEntityAssembler.class,
        ShoppingCartPersistenceEntityDisassembler.class,
        CustomersPersistenceProvider.class,
        CustomerPersistenceEntityAssembler.class,
        CustomerPersistenceEntityDisassembler.class,
        SpringDataAutidingConfig.class
})
class ShoppingCartsIT {

    private final ShoppingCarts shoppingCarts;
    private final Customers customers;

    @Autowired
    ShoppingCartsIT(ShoppingCarts shoppingCarts, Customers customers) {
        this.shoppingCarts = shoppingCarts;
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
    public void shouldPersistAndFindByCustomer() {
        ShoppingCart original = ShoppingCartTestDataBuilder.aShoppingCart().build();
        shoppingCarts.add(original);

        assertThat(original.version()).isNotNull();

        ShoppingCart saved = shoppingCarts.ofCustomer(CustomerTestDataBuilder.DEFAULT_CUSTOMER_ID).orElseThrow();

        assertThat(saved.id()).isEqualTo(original.id());
        assertThat(saved.customerId()).isEqualTo(original.customerId());
        assertThat(saved.totalAmount()).isEqualTo(original.totalAmount());
        assertThat(saved.totalItems()).isEqualTo(original.totalItems());
        assertThat(saved.items()).hasSize(2);

        for (ShoppingCartItem item : original.items()) {
            ShoppingCartItem savedItem = saved.findItem(item.id());
            assertThat(savedItem.productId()).isEqualTo(item.productId());
            assertThat(savedItem.productName()).isEqualTo(item.productName());
            assertThat(savedItem.price()).isEqualTo(item.price());
            assertThat(savedItem.quantity()).isEqualTo(item.quantity());
            assertThat(savedItem.totalAmount()).isEqualTo(item.totalAmount());
            assertThat(savedItem.available()).isEqualTo(item.available());
        }

        assertThat(shoppingCarts.ofCustomer(new CustomerId())).isEmpty();
    }

    @Test
    public void shouldUpdateExistingShoppingCart() {
        ShoppingCart shoppingCart = ShoppingCartTestDataBuilder.aShoppingCart().build();
        shoppingCarts.add(shoppingCart);
        Long firstVersion = shoppingCart.version();

        shoppingCart = shoppingCarts.ofId(shoppingCart.id()).orElseThrow();
        ShoppingCartItem notebook = shoppingCart.findItem(ProductTestDataBuilder.aProduct().build().id());
        ShoppingCartItem ramMemory = shoppingCart.findItem(ProductTestDataBuilder.aProductAltRamMemory().build().id());

        shoppingCart.removeItem(ramMemory.id());
        shoppingCart.changeItemQuantity(notebook.id(), new Quantity(5));
        shoppingCarts.add(shoppingCart);

        ShoppingCart saved = shoppingCarts.ofId(shoppingCart.id()).orElseThrow();

        assertThat(saved.items()).hasSize(1);
        assertThat(saved.findItem(notebook.id()).quantity()).isEqualTo(new Quantity(5));
        assertThat(saved.totalItems()).isEqualTo(new Quantity(5));
        assertThat(saved.version()).isGreaterThan(firstVersion);
        assertThat(shoppingCart.version()).isEqualTo(saved.version());
    }

    @Test
    public void shouldRemoveShoppingCart() {
        ShoppingCart shoppingCart = ShoppingCartTestDataBuilder.aShoppingCart().build();
        shoppingCarts.add(shoppingCart);
        assertThat(shoppingCarts.exists(shoppingCart.id())).isTrue();

        shoppingCarts.remove(shoppingCart);

        assertThat(shoppingCarts.exists(shoppingCart.id())).isFalse();
        assertThat(shoppingCarts.ofId(shoppingCart.id())).isEmpty();
    }

    @Test
    public void shouldRemoveShoppingCartById() {
        ShoppingCart shoppingCart = ShoppingCartTestDataBuilder.aShoppingCart().build();
        shoppingCarts.add(shoppingCart);

        shoppingCarts.remove(shoppingCart.id());

        assertThat(shoppingCarts.ofCustomer(CustomerTestDataBuilder.DEFAULT_CUSTOMER_ID)).isEmpty();
    }

    @Test
    public void shouldCount() {
        assertThat(shoppingCarts.count()).isZero();

        shoppingCarts.add(ShoppingCartTestDataBuilder.aShoppingCart().build());

        assertThat(shoppingCarts.count()).isEqualTo(1L);
    }
}
