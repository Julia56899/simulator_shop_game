package org.example.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;

// @Entity — таблица в базе.
// @Table(name = "products") — имя таблицы.
@Entity
@Table(name = "products")
public class Product {

    // Первичный ключ, база сама выдает id.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Имя товара, например "Хлеб".
    @Column(nullable = false)
    private String name;

    // Цена продажи покупателю.
    @Column(nullable = false)
    private Integer price;

    // Закупочная цена у поставщика.
    @Column(nullable = false)
    private Integer cost;

    // Сколько штук сейчас на складе.
    @Column(nullable = false)
    private Integer stock;

    // id магазина, к которому относится товар.

    @Column(nullable = false)
    private Long shopId;

    // Пустой конструктор нужен JPA.
    public Product() {
    }

    // Геттеры и сеттеры.
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getPrice() {
        return price;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }

    public Integer getCost() {
        return cost;
    }

    public void setCost(Integer cost) {
        this.cost = cost;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public Long getShopId() {
        return shopId;
    }

    public void setShopId(Long shopId) {
        this.shopId = shopId;
    }
}