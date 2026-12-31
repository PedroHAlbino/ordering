package com.albinos.ordering.domain.model.factory;

import com.albinos.ordering.domain.model.order.Shipping;
import com.albinos.ordering.domain.model.order.OrderFactory;

import com.albinos.ordering.domain.model.order.Order;
import com.albinos.ordering.domain.model.entity.OrderTestDataBuilder;
import com.albinos.ordering.domain.model.order.Orders;
import com.albinos.ordering.domain.model.order.PaymentMethod;
import com.albinos.ordering.domain.model.entity.ProductTestDataBuilder;
import com.albinos.ordering.domain.model.order.Billing;
import com.albinos.ordering.domain.model.product.Product;
import com.albinos.ordering.domain.model.commons.Quantity;
import com.albinos.ordering.domain.model.customer.CustomerId;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class OrderFactoryTest {

    @Test
    public void shouldGenerateFilledOrderThatCanBePlaced() {
        Shipping shipping = OrderTestDataBuilder.aShipping();
        Billing billing = OrderTestDataBuilder.aBilling();

        Product product = ProductTestDataBuilder.aProduct().build();
        PaymentMethod paymentMethod = PaymentMethod.GATEWAY_BALANCE;

        Quantity quantity = new Quantity(1);
        CustomerId customerId = new CustomerId();

        Order order = OrderFactory.filled(
                customerId, shipping, billing, paymentMethod, product, quantity
        );

        Assertions.assertWith(order,
                o-> Assertions.assertThat(o.shippin()).isEqualTo(shipping),
                o-> Assertions.assertThat(o.billing()).isEqualTo(billing),
                o-> Assertions.assertThat(o.paymentMethod()).isEqualTo(paymentMethod),
                o-> Assertions.assertThat(o.items()).isNotEmpty(),
                o-> Assertions.assertThat(o.customerId()).isNotNull(),
                o-> Assertions.assertThat(o.isDraft()).isTrue()
        );

        order.place();

        Assertions.assertThat(order.isPlaced()).isTrue();

    }

}