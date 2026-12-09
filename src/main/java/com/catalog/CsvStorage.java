package com.catalog;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class CsvStorage {

    public void save(Path filePath, Collection<Product> products) throws IOException {
        List<String> lines = products.stream()
                .map(Product::toCsvRow)
                .toList();
        Files.write(filePath, lines, StandardCharsets.UTF_8);
    }

    public List<Product> load(Path filePath) throws IOException {
        List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
        List<Product> loadedProducts = new ArrayList<>();

        for (int i = 0; i < lines.size(); i++) {
            int lineNumber = i + 1;
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                continue;
            }

            String[] parts = line.split(";", -1);
            if (parts.length != 5) {
                System.err.printf("Ошибка в строке %d: ожидалось 5 полей, получено %d (%s)%n",
                        lineNumber, parts.length, line);
                continue;
            }

            try {
                String code = parts[0];
                String name = parts[1];
                String category = parts[2];
                double price = Double.parseDouble(parts[3].trim());
                int stock = Integer.parseInt(parts[4].trim());

                loadedProducts.add(new Product(code, name, category, price, stock));
            } catch (NumberFormatException e) {
                System.err.printf("Ошибка в строке %d: неверный числовой формат (%s)%n",
                        lineNumber, e.getMessage());
            } catch (IllegalArgumentException e) {
                System.err.printf("Ошибка в строке %d: %s%n",
                        lineNumber, e.getMessage());
            }
        }
        return loadedProducts;
    }
}
