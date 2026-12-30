package org.example.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;


// Это таблица правил автоматизации.
// Зачем она нужна: игрок настраивает правило, и магазин сам заказывает товар,
// когда остаток становится низким. Это избавляет от ручных закупок.


// @Entity — таблица в базе.
// @Table(name = "automation_rules") — имя таблицы.
@Entity
@Table(name = "automation_rules")
public class AutomationRule {

    // Первичный ключ, база сама выдает id.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // id магазина, в котором работает правило.
    @Column(nullable = false)
    private Long shopId;

    // id товара, для которого работает правило.
    @Column(nullable = false)
    private Long productId;

    // Порог остатка. Если stock <= threshold, правило срабатывает.
    // stock — остаток товара на складе.
// threshold — порог, при котором правило срабатывает (например, если остаток стал
// 5 или меньше — заказать товар)
    @Column(nullable = false)
    private Integer threshold;

    // Сколько штук заказать, когда правило сработало.
    @Column(nullable = false)
    private Integer orderQuantity;

    // Включено правило или нет.
    // Если false — правило не проверяется.
    @Column(nullable = false)
    private Boolean enabled;

    // Пустой конструктор нужен JPA.
    public AutomationRule() {
    }

    // Геттеры и сеттеры.
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Integer getThreshold() {
        return threshold;
    }

    public void setThreshold(Integer threshold) {
        this.threshold = threshold;
    }

    public Integer getOrderQuantity() {
        return orderQuantity;
    }

    public void setOrderQuantity(Integer orderQuantity) {
        this.orderQuantity = orderQuantity;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }
}