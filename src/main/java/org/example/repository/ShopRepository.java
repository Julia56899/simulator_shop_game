package org.example.repository;


import org.example.entity.Shop;
import org.springframework.data.jpa.repository.JpaRepository;

// Репозиторий для магазинов.
// JpaRepository уже дает готовые методы:
// save, findById, findAll, deleteById и другие.
// Нам не нужно писать SQL вручную для простых операций.
public interface ShopRepository extends JpaRepository<Shop, Long> {
}