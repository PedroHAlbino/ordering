package com.albinos.ordering.domain.model.order;

import com.albinos.ordering.domain.model.shoppingcart.ShoppingCart;
import com.albinos.ordering.domain.model.shoppingcart.ShoppingCartItem;
import com.albinos.ordering.domain.model.shoppingcart.ShoppingCartCantProceedToCheckoutException;
import com.albinos.ordering.domain.model.DomainService;
import com.albinos.ordering.domain.model.product.Product;

import java.util.Objects;

@DomainService
public class CheckoutService {

    public Order checkout(ShoppingCart shoppingCart,
                          Billing billing,
                          Shipping shipping,
                          PaymentMethod paymentMethod) {
        Objects.requireNonNull(shoppingCart);
        Objects.requireNonNull(billing);
        Objects.requireNonNull(shipping);
        Objects.requireNonNull(paymentMethod);

        if (shoppingCart.containsUnavailableItems() || shoppingCart.isEmpty()) {
            throw new ShoppingCartCantProceedToCheckoutException(shoppingCart.id());
        }

        Order order = Order.draft(shoppingCart.customerId());
        order.changeBilling(billing);
        order.changeShipping(shipping);
        order.changePaymentMethod(paymentMethod);

        for (ShoppingCartItem item : shoppingCart.items()) {
            order.addItem(toProduct(item), item.quantity());
        }

        order.place();
        shoppingCart.empty();

        return order;
    }

    private Product toProduct(ShoppingCartItem item) {
        return Product.builder()
                .id(item.productId())
                .name(item.productName())
                .price(item.price())
                .inStock(item.available())
                .build();
    }
}
