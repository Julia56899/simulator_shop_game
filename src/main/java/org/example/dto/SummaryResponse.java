package org.example.dto;

// DTO для ответа со сверкой итогов.
// Бэкенд считает все суммы и отдает готовые числа фронту.
// Фронт только показывает их и не пересчитывает.
public class SummaryResponse {

    // id магазина, по которому считаем итоги
    private Long shopId;

    // начальные деньги магазина (с которыми он стартовал)
    private Integer initialMoney;

    // сумма всех продаж (доход)
    private Integer totalSales;

    // сумма всех поставок (расход)
    private Integer totalSupply;

    // сумма всех выводов денег игроком
    private Integer totalWithdrawn;

    // текущие деньги магазина (должны совпадать с формулой ниже)
    // Формула: initialMoney + totalSales - totalSupply - totalWithdrawn = currentMoney
    private Integer currentMoney;

    // сколько всего игрок забрал себе (хранится отдельно от денег магазина)
    private Integer playerWithdrawn;

    // проверка сходимости: true если формула выше дает currentMoney
    private Boolean consistent;

    // пустой конструктор для Jackson
    public SummaryResponse() {
    }

    // геттеры и сеттеры
    public Long getShopId() {
        return shopId;
    }

    public void setShopId(Long shopId) {
        this.shopId = shopId;
    }

    public Integer getInitialMoney() {
        return initialMoney;
    }

    public void setInitialMoney(Integer initialMoney) {
        this.initialMoney = initialMoney;
    }

    public Integer getTotalSales() {
        return totalSales;
    }

    public void setTotalSales(Integer totalSales) {
        this.totalSales = totalSales;
    }

    public Integer getTotalSupply() {
        return totalSupply;
    }

    public void setTotalSupply(Integer totalSupply) {
        this.totalSupply = totalSupply;
    }

    public Integer getTotalWithdrawn() {
        return totalWithdrawn;
    }

    public void setTotalWithdrawn(Integer totalWithdrawn) {
        this.totalWithdrawn = totalWithdrawn;
    }

    public Integer getCurrentMoney() {
        return currentMoney;
    }

    public void setCurrentMoney(Integer currentMoney) {
        this.currentMoney = currentMoney;
    }

    public Integer getPlayerWithdrawn() {
        return playerWithdrawn;
    }

    public void setPlayerWithdrawn(Integer playerWithdrawn) {
        this.playerWithdrawn = playerWithdrawn;
    }

    public Boolean getConsistent() {
        return consistent;
    }

    public void setConsistent(Boolean consistent) {
        this.consistent = consistent;
    }
}