package org.example.dto;

// DTO для запроса операции.
// Используется когда фронт отправляет данные на бэкенд:
// - поставка товара
// - продажа товара
// - вывод денег игроком
public class OperationRequest {

    // id магазина, в котором проводится операция
    private Long shopId;

    // id товара. Для вывода денег может быть null, потому что вывод не привязан к товару
    private Long productId;

    // количество товара. Для вывода денег здесь передаем сумму вывода
    private Integer quantity;

    // тип операции: SUPPLY, SALE, WITHDRAW
    private String type;

    // пустой конструктор нужен, чтобы Jackson мог создать объект из JSON
    public OperationRequest() {
    }

    // геттеры и сеттеры нужны, чтобы Jackson мог читать и записывать поля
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

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}