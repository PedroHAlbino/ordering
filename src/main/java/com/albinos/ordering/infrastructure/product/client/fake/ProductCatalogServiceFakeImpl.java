package com.albinos.ordering.infrastructure.product.client.fake;

import com.albinos.ordering.domain.model.product.ProductCatalogService;
import com.albinos.ordering.domain.model.commons.Money;
import com.albinos.ordering.domain.model.product.Product;
import com.albinos.ordering.domain.model.product.ProductName;
import com.albinos.ordering.domain.model.product.ProductId;

import java.util.Optional;

public class ProductCatalogServiceFakeImpl  implements ProductCatalogService {
    @Override
    public Optional<Product> ofId(ProductId productId) {
        Product product = Product.builder().id(productId)
                .inStock(true)
                .name(new ProductName("Notebook"))
                .price(new Money("3000"))
                .build();
        return Optional.empty();
    }
}
