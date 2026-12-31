package com.albinos.ordering.domain.model.shoppingcart;

import com.albinos.ordering.domain.model.commons.Money;
import com.albinos.ordering.domain.model.product.ProductId;

public interface ShoppingCartProductAdjustmentService {
    void adjustPrice(ProductId productId, Money updatedPrice);
    void changeAvailability(ProductId productId, boolean available);
}
