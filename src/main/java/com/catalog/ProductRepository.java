package com.catalog;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {
    void addProduct(Product product);
    Optional<Product> findByCode(String code);
    List<Product> listAll();
}
