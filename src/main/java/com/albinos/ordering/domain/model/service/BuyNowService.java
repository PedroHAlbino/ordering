package com.albinos.ordering.domain.model.service;

import com.albinos.ordering.domain.model.entity.Order;
import com.albinos.ordering.domain.model.entity.PaymentMethod;
import com.albinos.ordering.domain.model.utility.DomainService;
import com.albinos.ordering.domain.model.valueobject.Billing;
import com.albinos.ordering.domain.model.valueobject.Product;
import com.albinos.ordering.domain.model.valueobject.Quantity;
import com.albinos.ordering.domain.model.valueobject.Shipping;
import com.albinos.ordering.domain.model.valueobject.id.CustomerId;

import java.util.Objects;

@DomainService
public class BuyNowService {

    public Order buyNow(Product product,
                        CustomerId customerId,
                        Billing billing,
                        Shipping shipping,
                        Quantity quantity,
                        PaymentMethod paymentMethod) {
        Objects.requireNonNull(product);
        Objects.requireNonNull(customerId);
        Objects.requireNonNull(billing);
        Objects.requireNonNull(shipping);
        Objects.requireNonNull(quantity);
        Objects.requireNonNull(paymentMethod);

        product.checkOutOfStock();

        Order order = Order.draft(customerId);
        order.changeBilling(billing);
        order.changeShipping(shipping);
        order.changePaymentMethod(paymentMethod);
        order.addItem(product, quantity);
        order.place();

        return order;
    }
}
