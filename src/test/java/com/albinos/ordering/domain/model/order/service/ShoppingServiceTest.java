package com.albinos.ordering.domain.model.order.service;

import com.albinos.ordering.domain.model.customer.Customer;
import com.albinos.ordering.domain.model.entity.CustomerTestDataBuilder;
import com.albinos.ordering.domain.model.shoppingcart.ShoppingCart;
import com.albinos.ordering.domain.model.entity.ShoppingCartTestDataBuilder;
import com.albinos.ordering.domain.model.customer.CustomerAlreadyHaveShoppingCartException;
import com.albinos.ordering.domain.model.customer.CustomerNotFoundException;
import com.albinos.ordering.domain.model.customer.Customers;
import com.albinos.ordering.domain.model.shoppingcart.ShoppingCarts;
import com.albinos.ordering.domain.model.commons.Money;
import com.albinos.ordering.domain.model.commons.Quantity;
import com.albinos.ordering.domain.model.customer.CustomerId;
import com.albinos.ordering.domain.model.shoppingcart.ShoppingService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShoppingServiceTest {

    @Mock
    private ShoppingCarts shoppingCarts;

    @Mock
    private Customers customers;

    @InjectMocks
    private ShoppingService shoppingService;

    @Test
    void givenExistingCustomerWithoutShoppingCart_whenStartShopping_shouldReturnNewShoppingCart() {
        Customer customer = CustomerTestDataBuilder.existingCustomer().build();
        CustomerId customerId = customer.id();

        when(customers.exists(customerId)).thenReturn(true);
        when(shoppingCarts.ofCustomer(customerId)).thenReturn(Optional.empty());

        ShoppingCart shoppingCart = shoppingService.startShopping(customerId);

        assertThat(shoppingCart).satisfies(
                c -> assertThat(c.id()).isNotNull(),
                c -> assertThat(c.customerId()).isEqualTo(customerId),
                c -> assertThat(c.isEmpty()).isTrue(),
                c -> assertThat(c.totalAmount()).isEqualTo(Money.ZERO),
                c -> assertThat(c.totalItems()).isEqualTo(Quantity.ZERO),
                c -> assertThat(c.createdAt()).isNotNull()
        );

        verify(customers).exists(customerId);
        verify(shoppingCarts).ofCustomer(customerId);
    }

    @Test
    void givenNonExistingCustomer_whenStartShopping_shouldThrowCustomerNotFoundException() {
        CustomerId customerId = new CustomerId();

        when(customers.exists(customerId)).thenReturn(false);

        assertThatExceptionOfType(CustomerNotFoundException.class)
                .isThrownBy(() -> shoppingService.startShopping(customerId));

        verify(customers).exists(customerId);
        verify(shoppingCarts, never()).ofCustomer(any());
    }

    @Test
    void givenCustomerWithShoppingCart_whenStartShopping_shouldThrowCustomerAlreadyHaveShoppingCartException() {
        Customer customer = CustomerTestDataBuilder.existingCustomer().build();
        CustomerId customerId = customer.id();
        ShoppingCart existingCart = ShoppingCartTestDataBuilder.aShoppingCart().customerId(customerId).build();

        when(customers.exists(customerId)).thenReturn(true);
        when(shoppingCarts.ofCustomer(customerId)).thenReturn(Optional.of(existingCart));

        assertThatExceptionOfType(CustomerAlreadyHaveShoppingCartException.class)
                .isThrownBy(() -> shoppingService.startShopping(customerId));

        verify(customers).exists(customerId);
        verify(shoppingCarts).ofCustomer(customerId);
    }
}
