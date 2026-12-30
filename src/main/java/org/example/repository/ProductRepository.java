package org.example.repository;

import org.example.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Репозиторий для товаров.
// Наследуемся от JpaRepository, чтобы получить готовые методы save, findById, findAll, deleteById.
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Найти все товары конкретного магазина.
    // Spring сам сделает SQL по имени метода: WHERE shop_id = ?
    List<Product> findByShopId(Long shopId);

    // Найти товары магазина, в имени которых есть часть строки (без учета регистра).
    // Например, searchByNameIgnoreCase("хлеб") найдет "Хлеб" и "Хлебушек".
    // Spring сам разберет имя метода и построит запрос.
    List<Product> findByShopIdAndNameContainingIgnoreCase(Long shopId, String name);
}
