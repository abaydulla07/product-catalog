package com.catalog;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ProductServiceTest {

    private ProductService service;

    @BeforeEach
    void setUp() {
        service = new ProductService();
    }

    @Test
    void addsProductSuccessfully() {
        Product tea = new Product("P1", "Tea", "Food", 150.0, 10);
        service.addProduct(tea);

        assertEquals(1, service.listAll().size());
        assertTrue(service.findByCode("P1").isPresent());
        assertEquals("Tea", service.findByCode("P1").get().getName());
    }

    @Test
    void rejectsDuplicateCode() {
        service.addProduct(new Product("P1", "Tea", "Food", 100.0, 5));

        assertThrows(IllegalArgumentException.class, () ->
                service.addProduct(new Product("P1", "Milk", "Food", 150.0, 3))
        );

        assertEquals("Tea", service.findByCode("P1").orElseThrow().getName());
        assertEquals(1, service.listAll().size());
    }

    @Test
    void rejectsNegativePrice() {
        assertThrows(IllegalArgumentException.class, () ->
                new Product("P2", "Bread", "Food", -50.0, 4)
        );
    }

    @Test
    void rejectsNonFinitePriceAndSemicolon() {
        assertThrows(IllegalArgumentException.class, () ->
                new Product("P3", "Water", "Drinks", Double.NaN, 1)
        );
        assertThrows(IllegalArgumentException.class, () ->
                new Product("P4", "Bad;Name", "Drinks", 100.0, 1)
        );
    }

    @Test
    void calculatesStreamOperationsCorrectly() {
        service.addProduct(new Product("P1", "Tea", "Food", 300.0, 2));
        service.addProduct(new Product("P2", "Coffee", "Food", 500.0, 0));
        service.addProduct(new Product("P3", "Mouse", "Tech", 150.0, 4));

        List<Product> available = service.getAvailableProductsSortedByPrice();
        assertEquals(List.of("P3", "P1"), available.stream().map(Product::getCode).toList());

        assertEquals(1200.0, service.calculateTotalStockValue(), 0.001);

        Map<String, Long> grouped = service.countByCategory();
        assertEquals(2L, grouped.get("Food"));
        assertEquals(1L, grouped.get("Tech"));
    }
}
