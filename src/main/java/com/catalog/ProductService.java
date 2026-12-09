package com.catalog;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class ProductService implements ProductRepository {
    private final Map<String, Product> byCode = new LinkedHashMap<>();

    @Override
    public void addProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Товар не может быть null.");
        }
        if (byCode.containsKey(product.getCode())) {
            throw new IllegalArgumentException(
                    "Товар с кодом '" + product.getCode() + "' уже существует. Старый товар сохранён.");
        }
        byCode.put(product.getCode(), product);
    }

    @Override
    public Optional<Product> findByCode(String code) {
        if (code == null || code.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(byCode.get(code.trim()));
    }

    @Override
    public List<Product> listAll() {
        return new ArrayList<>(byCode.values());
    }

    public void clear() {
        byCode.clear();
    }

    public List<Product> listSortedByPriceDesc() {
        Comparator<Product> byPriceDesc = Comparator.comparingDouble(Product::getPrice).reversed();
        return byCode.values().stream()
                .sorted(byPriceDesc)
                .toList();
    }

    public List<Product> listSortedByNameAsc() {
        Comparator<Product> byNameAsc = Comparator.comparing(Product::getName, String.CASE_INSENSITIVE_ORDER);
        return byCode.values().stream()
                .sorted(byNameAsc)
                .toList();
    }

    public List<Product> getAvailableProductsSortedByPrice() {
        return byCode.values().stream()
                .filter(p -> p.getStock() > 0)
                .sorted(Comparator.comparingDouble(Product::getPrice))
                .toList();
    }

    public double calculateTotalStockValue() {
        return byCode.values().stream()
                .mapToDouble(p -> p.getPrice() * p.getStock())
                .sum();
    }

    public Map<String, Long> countByCategory() {
        return byCode.values().stream()
                .collect(Collectors.groupingBy(Product::getCategory, Collectors.counting()));
    }
}
