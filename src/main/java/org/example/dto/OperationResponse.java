package org.example.dto;

// DTO для ответа после операции.
// Бэкенд сам считает все суммы и отдает готовый результат фронту.
// Фронт только показывает эти числа, ничего не пересчитывает.
public class OperationResponse {

    // id созданной операции в базе
    private Long operationId;

    // тип операции: SUPPLY, SALE, WITHDRAW
    private String type;

    // сообщение для игрока, например "Поставка выполнена" или "Не хватает денег"
    private String message;

    // сколько денег было у магазина до операции
    private Integer moneyBefore;

    // сколько денег стало у магазина после операции
    private Integer moneyAfter;

    // сколько товара было до операции
    private Integer stockBefore;

    // сколько товара стало после операции
    private Integer stockAfter;

    // сработала ли автоматизация после этой операции
    private Boolean automationTriggered;

    // текст о том, что изменила автоматизация, если она сработала
    private String automationMessage;

    // пустой конструктор для Jackson
    public OperationResponse() {
    }

    // геттеры и сеттеры
    public Long getOperationId() {
        return operationId;
    }

    public void setOperationId(Long operationId) {
        this.operationId = operationId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Integer getMoneyBefore() {
        return moneyBefore;
    }

    public void setMoneyBefore(Integer moneyBefore) {
        this.moneyBefore = moneyBefore;
    }

    public Integer getMoneyAfter() {
        return moneyAfter;
    }

    public void setMoneyAfter(Integer moneyAfter) {
        this.moneyAfter = moneyAfter;
    }

    public Integer getStockBefore() {
        return stockBefore;
    }

    public void setStockBefore(Integer stockBefore) {
        this.stockBefore = stockBefore;
    }

    public Integer getStockAfter() {
        return stockAfter;
    }

    public void setStockAfter(Integer stockAfter) {
        this.stockAfter = stockAfter;
    }

    public Boolean getAutomationTriggered() {
        return automationTriggered;
    }

    public void setAutomationTriggered(Boolean automationTriggered) {
        this.automationTriggered = automationTriggered;
    }

    public String getAutomationMessage() {
        return automationMessage;
    }

    public void setAutomationMessage(String automationMessage) {
        this.automationMessage = automationMessage;
    }
}