package com.albinos.ordering.domain.model.service;

import com.albinos.ordering.domain.model.entity.CustomerTestDataBuilder;
import com.albinos.ordering.domain.model.entity.Order;
import com.albinos.ordering.domain.model.entity.OrderItem;
import com.albinos.ordering.domain.model.entity.OrderTestDataBuilder;
import com.albinos.ordering.domain.model.entity.PaymentMethod;
import com.albinos.ordering.domain.model.entity.ProductTestDataBuilder;
import com.albinos.ordering.domain.model.exception.ProductOutOfStockException;
import com.albinos.ordering.domain.model.valueobject.Billing;
import com.albinos.ordering.domain.model.valueobject.Money;
import com.albinos.ordering.domain.model.valueobject.Product;
import com.albinos.ordering.domain.model.valueobject.Quantity;
import com.albinos.ordering.domain.model.valueobject.Shipping;
import com.albinos.ordering.domain.model.valueobject.id.CustomerId;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class BuyNowServiceTest {

    private final BuyNowService buyNowService = new BuyNowService();

    @Test
    void givenValidProductAndQuantity_whenBuyNow_shouldReturnPlacedOrder() {
        Product product = ProductTestDataBuilder.aProduct().build();
        CustomerId customerId = CustomerTestDataBuilder.DEFAULT_CUSTOMER_ID;
        Billing billing = OrderTestDataBuilder.aBilling();
        Shipping shipping = OrderTestDataBuilder.aShipping();
        Quantity quantity = new Quantity(3);
        PaymentMethod paymentMethod = PaymentMethod.CREDIT_CARD;

        Money expectedItemAmount = product.price().multiply(quantity);
        Money expectedTotalAmount = expectedItemAmount.add(shipping.cost());

        Order order = buyNowService.buyNow(product, customerId, billing, shipping, quantity, paymentMethod);

        assertThat(order).satisfies(
                o -> assertThat(o.id()).isNotNull(),
                o -> assertThat(o.customerId()).isEqualTo(customerId),
                o -> assertThat(o.paymentMethod()).isEqualTo(paymentMethod),
                o -> assertThat(o.billing()).isEqualTo(billing),
                o -> assertThat(o.shippin()).isEqualTo(shipping),
                o -> assertThat(o.isPlaced()).isTrue(),
                o -> assertThat(o.placedAt()).isNotNull(),
                o -> assertThat(o.totalItems()).isEqualTo(quantity),
                o -> assertThat(o.totalAmount()).isEqualTo(expectedTotalAmount),
                o -> assertThat(o.items()).hasSize(1)
        );

        OrderItem item = order.items().iterator().next();
        assertThat(item.productId()).isEqualTo(product.id());
        assertThat(item.productName()).isEqualTo(product.name());
        assertThat(item.price()).isEqualTo(product.price());
        assertThat(item.quantity()).isEqualTo(quantity);
        assertThat(item.totalAmount()).isEqualTo(expectedItemAmount);
        assertThat(item.orderId()).isEqualTo(order.id());
    }

    @Test
    void givenOutOfStockProduct_whenBuyNow_shouldThrowProductOutOfStockException() {
        Product product = ProductTestDataBuilder.aProductUnavailable().build();

        assertThatExceptionOfType(ProductOutOfStockException.class)
                .isThrownBy(() -> buyNowService.buyNow(
                        product,
                        CustomerTestDataBuilder.DEFAULT_CUSTOMER_ID,
                        OrderTestDataBuilder.aBilling(),
                        OrderTestDataBuilder.aShipping(),
                        new Quantity(1),
                        PaymentMethod.CREDIT_CARD
                ));
    }

    @Test
    void givenZeroQuantity_whenBuyNow_shouldThrowIllegalArgumentException() {
        Product product = ProductTestDataBuilder.aProduct().build();

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> buyNowService.buyNow(
                        product,
                        CustomerTestDataBuilder.DEFAULT_CUSTOMER_ID,
                        OrderTestDataBuilder.aBilling(),
                        OrderTestDataBuilder.aShipping(),
                        Quantity.ZERO,
                        PaymentMethod.CREDIT_CARD
                ));
    }
}
