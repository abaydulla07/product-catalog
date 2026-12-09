package com.catalog;

import java.util.Objects;

public class Product {
    private final String code;
    private String name;
    private String category;
    private double price;
    private int stock;

    public Product(String code, String name, String category, double price, int stock) {
        validateText(code, "Код товара (code)");
        this.code = code.trim();
        setName(name);
        setCategory(category);
        setPrice(price);
        setStock(stock);
    }

    private static void validateText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " не может быть пустым.");
        }
        if (value.contains(";") || value.contains("\n") || value.contains("\r")) {
            throw new IllegalArgumentException(fieldName + " не может содержать символ ';' или перенос строки.");
        }
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        validateText(name, "Название (name)");
        this.name = name.trim();
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        validateText(category, "Категория (category)");
        this.category = category.trim();
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException("Цена должна быть конечным числом >= 0. Передано: " + price);
        }
        this.price = price;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("Остаток (stock) должен быть целым числом >= 0. Передано: " + stock);
        }
        this.stock = stock;
    }

    public String toCsvRow() {
        return code + ";" + name + ";" + category + ";" + price + ";" + stock;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product product)) return false;
        return Objects.equals(code, product.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) — %.2f тг | Остаток: %d шт.",
                code, name, category, price, stock);
    }
}
