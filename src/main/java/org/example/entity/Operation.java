package org.example.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;

import java.time.LocalDateTime;

// @Entity — таблица в базе.
// @Table(name = "operations") — имя таблицы.
@Entity
@Table(name = "operations")
public class Operation {

    // Первичный ключ, база сама выдает id.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Тип операции: SUPPLY (поставка), SALE (продажа), WITHDRAW (вывод).
    // Храним строкой, а не булеаном, потому что видов три.
    @Column(nullable = false)
    private String type;

    // id магазина, к которому относится операция.
    @Column(nullable = false)
    private Long shopId;

    // id товара. Для вывода денег может быть null, потому что вывод не про товар.
    private Long productId;

    // Количество товара. Для вывода здесь храним сумму вывода.
    @Column(nullable = false)
    private Integer quantity;

    // Сумма денег по операции.
    // Для SALE — сколько пришло.
    // Для SUPPLY — сколько ушло.
    // Для WITHDRAW — сколько игрок забрал.
    @Column(nullable = false)
    private Integer amount;

    // Когда операция была создана.
    private LocalDateTime createdAt;

    // Короткая заметка, например "автоматизация" или "ручная операция".
    private String note;

    // Пустой конструктор нужен JPA.
    public Operation() {
    }

    // Геттеры и сеттеры.
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Long getShopId() {
        return shopId;
    }

    public void setShopId(Long shopId) {
        this.shopId = shopId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Integer getAmount() {
        return amount;
    }

    public void setAmount(Integer amount) {
        this.amount = amount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}