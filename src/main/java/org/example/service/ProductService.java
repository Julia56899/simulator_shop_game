package org.example.service;

import org.example.entity.Product;
import org.example.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

// Сервис для работы с товарами.
// Здесь бизнес-логика: создать товар, получить товары магазина, поиск по имени.
@Service
public class ProductService {

    // Репозиторий товаров. Spring подставит его в конструктор.
    private final ProductRepository productRepository;

    // Конструктор для внедрения зависимости.
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Создать товар в магазине.
    // shopId — в каком магазине товар.
    // name — имя товара.
    // price — цена продажи.
    // cost — закупочная цена.
    // stock — начальный остаток.
    public Product createProduct(Long shopId, String name, Integer price, Integer cost, Integer stock) {
        Product product = new Product();
        product.setShopId(shopId);
        product.setName(name);
        product.setPrice(price);
        product.setCost(cost);
        product.setStock(stock);
        return productRepository.save(product);
    }

    // Получить все товары магазина.
    public List<Product> getProductsByShop(Long shopId) {
        return productRepository.findByShopId(shopId);
    }

    // Поиск товаров магазина по части имени.
    // Если строка пустая — возвращаем все товары магазина.
    public List<Product> searchProducts(Long shopId, String name) {
        if (name == null || name.isBlank()) {
            return productRepository.findByShopId(shopId);
        }
        return productRepository.findByShopIdAndNameContainingIgnoreCase(shopId, name);
    }

    // Получить товар по id.
    // Если не найден — бросаем ошибку.
    public Product getProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Товар не найден"));
    }
}