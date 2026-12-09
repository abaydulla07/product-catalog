package com.catalog;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Path DEFAULT_FILE = Paths.get("products.csv");

    public static void main(String[] args) {
        ProductService service = new ProductService();
        CsvStorage storage = new CsvStorage();
        Scanner scanner = new Scanner(System.in);

        if (Files.exists(DEFAULT_FILE)) {
            loadFromCsv(service, storage, DEFAULT_FILE);
        }

        while (true) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> printProducts("Все товары:", service.listAll());
                case "2" -> handleAddProduct(scanner, service);
                case "3" -> handleFindByCode(scanner, service);
                case "4" -> printProducts("Сортировка по цене (убывание):", service.listSortedByPriceDesc());
                case "5" -> printProducts("Сортировка по названию (возрастание):", service.listSortedByNameAsc());
                case "6" -> printAnalytics(service);
                case "7" -> saveToCsv(service, storage, DEFAULT_FILE);
                case "8" -> {
                    service.clear();
                    loadFromCsv(service, storage, DEFAULT_FILE);
                }
                case "0" -> {
                    System.out.println("Выход из программы.");
                    return;
                }
                default -> System.out.println("Неизвестная команда. Выберите пункт от 0 до 8.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n=== КАТАЛОГ ТОВАРОВ ===");
        System.out.println("1. Показать все товары");
        System.out.println("2. Добавить товар");
        System.out.println("3. Найти товар по коду");
        System.out.println("4. Сортировать по цене (по убыванию)");
        System.out.println("5. Сортировать по названию (по возрастанию)");
        System.out.println("6. Аналитика (Stream API)");
        System.out.println("7. Сохранить в products.csv");
        System.out.println("8. Загрузить из products.csv");
        System.out.println("0. Выход");
        System.out.print("Выберите действие: ");
    }

    private static void handleAddProduct(Scanner scanner, ProductService service) {
        try {
            System.out.print("Введите код (code): ");
            String code = scanner.nextLine();

            System.out.print("Введите название (name): ");
            String name = scanner.nextLine();

            System.out.print("Введите категорию (category): ");
            String category = scanner.nextLine();

            System.out.print("Введите цену (price): ");
            double price = Double.parseDouble(scanner.nextLine().trim());

            System.out.print("Введите остаток (stock): ");
            int stock = Integer.parseInt(scanner.nextLine().trim());

            Product product = new Product(code, name, category, price, stock);
            service.addProduct(product);
            System.out.println("Товар успешно добавлен: " + product);
        } catch (NumberFormatException e) {
            System.out.println("Ошибка ввода числа: проверьте корректность цены и остатка.");
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка валидации: " + e.getMessage());
        }
    }

    private static void handleFindByCode(Scanner scanner, ProductService service) {
        System.out.print("Введите код товара для поиска: ");
        String code = scanner.nextLine();
        service.findByCode(code)
                .ifPresentOrElse(
                        p -> System.out.println("Найден товар: " + p),
                        () -> System.out.println("Товар с кодом '" + code + "' не найден.")
                );
    }

    private static void printProducts(String title, List<Product> products) {
        System.out.println("\n" + title);
        if (products.isEmpty()) {
            System.out.println("Список пуст.");
            return;
        }
        products.forEach(System.out::println);
    }

    private static void printAnalytics(ProductService service) {
        System.out.println("\n--- Аналитика каталога ---");
        printProducts("Товары в наличии (stock > 0), отсортированные по цене:",
                service.getAvailableProductsSortedByPrice());

        System.out.printf("Общая стоимость остатков: %.2f тг%n",
                service.calculateTotalStockValue());

        System.out.println("Количество товаров по категориям:");
        Map<String, Long> byCategory = service.countByCategory();
        if (byCategory.isEmpty()) {
            System.out.println("Нет данных.");
        } else {
            byCategory.forEach((cat, count) -> System.out.printf(" - %s: %d шт.%n", cat, count));
        }
    }

    private static void saveToCsv(ProductService service, CsvStorage storage, Path path) {
        try {
            storage.save(path, service.listAll());
            System.out.println("Данные успешно сохранены в файл: " + path.toAbsolutePath());
        } catch (IOException e) {
            System.out.println("Ошибка записи файла: " + e.getMessage());
        }
    }

    private static void loadFromCsv(ProductService service, CsvStorage storage, Path path) {
        try {
            List<Product> loaded = storage.load(path);
            int addedCount = 0;
            for (Product p : loaded) {
                try {
                    service.addProduct(p);
                    addedCount++;
                } catch (IllegalArgumentException e) {
                    System.err.println("Пропущен дубликат из файла: " + e.getMessage());
                }
            }
            System.out.println("Загружено товаров из файла: " + addedCount);
        } catch (IOException e) {
            System.out.println("Ошибка чтения файла: " + e.getMessage());
        }
    }
}
