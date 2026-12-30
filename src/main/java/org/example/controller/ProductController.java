package org.example.controller;


import org.example.entity.Product;
import org.example.service.ProductService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// REST-контроллер для товаров.
// Принимает HTTP-запросы от фронта и вызывает ProductService.
@RestController
@RequestMapping("/api/products")
public class ProductController {

    // Сервис товаров.
    private final ProductService productService;

    // Конструктор для внедрения зависимости.
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // Получить товары магазина.
    // GET /api/products?shopId=1
    @GetMapping
    public List<Product> getProducts(@RequestParam Long shopId) {
        return productService.getProductsByShop(shopId);
    }

    // Поиск товаров магазина по имени.
    // GET /api/products/search?shopId=1&name=хлеб
    @GetMapping("/search")
    public List<Product> searchProducts(@RequestParam Long shopId,
                                        @RequestParam(required = false) String name) {
        return productService.searchProducts(shopId, name);
    }

    // Получить товар по id.
    // GET /api/products/{id}
    @GetMapping("/{id}")
    public Product getProduct(@PathVariable Long id) {
        return productService.getProduct(id);
    }

    // Создать товар.
    // POST /api/products?shopId=1&name=Хлеб&price=50&cost=30&stock=10
    @PostMapping
    public Product createProduct(@RequestParam Long shopId,
                                 @RequestParam String name,
                                 @RequestParam Integer price,
                                 @RequestParam Integer cost,
                                 @RequestParam Integer stock) {
        return productService.createProduct(shopId, name, price, cost, stock);
    }
}