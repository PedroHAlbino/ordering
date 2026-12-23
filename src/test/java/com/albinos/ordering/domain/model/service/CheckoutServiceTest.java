package com.albinos.ordering.domain.model.service;

import com.albinos.ordering.domain.model.entity.*;
import com.albinos.ordering.domain.model.exception.ShoppingCartCantProceedToCheckoutException;
import com.albinos.ordering.domain.model.valueobject.Billing;
import com.albinos.ordering.domain.model.valueobject.Money;
import com.albinos.ordering.domain.model.valueobject.Product;
import com.albinos.ordering.domain.model.valueobject.Quantity;
import com.albinos.ordering.domain.model.valueobject.Shipping;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class CheckoutServiceTest {

    private final CheckoutService checkoutService = new CheckoutService();

    @Test
    void givenValidShoppingCart_whenCheckout_shouldReturnPlacedOrderAndEmptyCart() {
        ShoppingCart shoppingCart = ShoppingCartTestDataBuilder.aShoppingCart().withItems(false).build();
        Product notebook = ProductTestDataBuilder.aProduct().build();
        Product ramMemory = ProductTestDataBuilder.aProductAltRamMemory().build();
        shoppingCart.addItem(notebook, new Quantity(2));
        shoppingCart.addItem(ramMemory, new Quantity(1));

        Billing billing = OrderTestDataBuilder.aBilling();
        Shipping shipping = OrderTestDataBuilder.aShipping();
        PaymentMethod paymentMethod = PaymentMethod.CREDIT_CARD;

        Money expectedItemsAmount = notebook.price().multiply(new Quantity(2))
                .add(ramMemory.price().multiply(new Quantity(1)));
        Money expectedTotalAmount = expectedItemsAmount.add(shipping.cost());

        Order order = checkoutService.checkout(shoppingCart, billing, shipping, paymentMethod);

        assertThat(order).satisfies(
                o -> assertThat(o.id()).isNotNull(),
                o -> assertThat(o.customerId()).isEqualTo(shoppingCart.customerId()),
                o -> assertThat(o.paymentMethod()).isEqualTo(paymentMethod),
                o -> assertThat(o.billing()).isEqualTo(billing),
                o -> assertThat(o.shippin()).isEqualTo(shipping),
                o -> assertThat(o.isPlaced()).isTrue(),
                o -> assertThat(o.totalItems()).isEqualTo(new Quantity(3)),
                o -> assertThat(o.totalAmount()).isEqualTo(expectedTotalAmount),
                o -> assertThat(o.items()).hasSize(2)
        );

        OrderItem notebookItem = findItem(order, notebook);
        assertThat(notebookItem.quantity()).isEqualTo(new Quantity(2));
        assertThat(notebookItem.price()).isEqualTo(notebook.price());
        assertThat(notebookItem.productName()).isEqualTo(notebook.name());
        assertThat(notebookItem.totalAmount()).isEqualTo(notebook.price().multiply(new Quantity(2)));

        OrderItem ramMemoryItem = findItem(order, ramMemory);
        assertThat(ramMemoryItem.quantity()).isEqualTo(new Quantity(1));
        assertThat(ramMemoryItem.price()).isEqualTo(ramMemory.price());
        assertThat(ramMemoryItem.totalAmount()).isEqualTo(ramMemory.price());

        assertThat(shoppingCart.isEmpty()).isTrue();
        assertThat(shoppingCart.totalAmount()).isEqualTo(Money.ZERO);
        assertThat(shoppingCart.totalItems()).isEqualTo(Quantity.ZERO);
    }

    @Test
    void givenShoppingCartWithUnavailableItems_whenCheckout_shouldThrowAndKeepCartUnchanged() {
        ShoppingCart shoppingCart = ShoppingCartTestDataBuilder.aShoppingCart().withItems(false).build();
        Product notebook = ProductTestDataBuilder.aProduct().build();
        Product ramMemory = ProductTestDataBuilder.aProductAltRamMemory().build();
        shoppingCart.addItem(notebook, new Quantity(2));
        shoppingCart.addItem(ramMemory, new Quantity(1));

        Product notebookOutOfStock = ProductTestDataBuilder.aProduct().inStock(false).build();
        shoppingCart.refreshItem(notebookOutOfStock);

        Money totalAmountBefore = shoppingCart.totalAmount();
        Quantity totalItemsBefore = shoppingCart.totalItems();

        assertThatExceptionOfType(ShoppingCartCantProceedToCheckoutException.class)
                .isThrownBy(() -> checkoutService.checkout(
                        shoppingCart,
                        OrderTestDataBuilder.aBilling(),
                        OrderTestDataBuilder.aShipping(),
                        PaymentMethod.CREDIT_CARD
                ));

        assertThat(shoppingCart.isEmpty()).isFalse();
        assertThat(shoppingCart.items()).hasSize(2);
        assertThat(shoppingCart.containsUnavailableItems()).isTrue();
        assertThat(shoppingCart.totalAmount()).isEqualTo(totalAmountBefore);
        assertThat(shoppingCart.totalItems()).isEqualTo(totalItemsBefore);
    }

    @Test
    void givenEmptyShoppingCart_whenCheckout_shouldThrowAndKeepCartEmpty() {
        ShoppingCart shoppingCart = ShoppingCartTestDataBuilder.aShoppingCart().withItems(false).build();

        assertThatExceptionOfType(ShoppingCartCantProceedToCheckoutException.class)
                .isThrownBy(() -> checkoutService.checkout(
                        shoppingCart,
                        OrderTestDataBuilder.aBilling(),
                        OrderTestDataBuilder.aShipping(),
                        PaymentMethod.CREDIT_CARD
                ));

        assertThat(shoppingCart.isEmpty()).isTrue();
        assertThat(shoppingCart.totalAmount()).isEqualTo(Money.ZERO);
        assertThat(shoppingCart.totalItems()).isEqualTo(Quantity.ZERO);
    }

    private OrderItem findItem(Order order, Product product) {
        return order.items().stream()
                .filter(i -> i.productId().equals(product.id()))
                .findFirst()
                .orElseThrow();
    }
}
