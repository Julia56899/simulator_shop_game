package org.example.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;

// Это таблица параметров адаптации спроса.
// Зачем она нужна: чтобы поведение магазина менялось по накопленным данным.
// Например, если товар хорошо продается, коэффициент спроса растет,
// и в будущем покупатели чаще его берут.
// Важно: адаптация влияет только на будущие действия,
// уже проведенные операции она не меняет.
@Entity
@Table(name = "adaptation_states")
public class AdaptationState {

    // id записи, база сама выдает.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // id магазина, к которому относится эта адаптация.
    @Column(nullable = false)
    private Long shopId;

    // id товара, для которого считаем спрос.
    @Column(nullable = false)
    private Long productId;

    // Коэффициент спроса.
    // Начальное значение 1.0.
    // Если продажи идут хорошо, коэффициент растет (например, 1.2).
    // Если плохо — падает (например, 0.8).
    // Влияет на будущие продажи, но не меняет прошлые операции.
    @Column(nullable = false)
    private Double demandFactor;

    // Сколько продаж накопили для расчета.
    // Нужно, чтобы понимать, на основе скольких данных меняем коэффициент.
    @Column(nullable = false)
    private Integer salesCount;

    // Когда последний раз обновляли коэффициент.
    private java.time.LocalDateTime lastUpdated;

    // Пустой конструктор нужен JPA.
    public AdaptationState() {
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

    public Double getDemandFactor() {
        return demandFactor;
    }

    public void setDemandFactor(Double demandFactor) {
        this.demandFactor = demandFactor;
    }

    public Integer getSalesCount() {
        return salesCount;
    }

    public void setSalesCount(Integer salesCount) {
        this.salesCount = salesCount;
    }

    public java.time.LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(java.time.LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}