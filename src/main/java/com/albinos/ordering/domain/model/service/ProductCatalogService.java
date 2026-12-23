package com.albinos.ordering.domain.model.service;

import com.albinos.ordering.domain.model.valueobject.Product;
import com.albinos.ordering.domain.model.valueobject.id.ProductId;

import java.util.Optional;


public interface ProductCatalogService {
    Optional<Product> ofId(ProductId productId);
}
