package org.example.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;

import java.time.LocalDateTime;

// @Entity говорит Hibernate, что этот класс — таблица в базе.
// @Table(name = "shops") задает имя таблицы.
@Entity
@Table(name = "shops")
public class Shop {

    // @Id — первичный ключ.
    // @GeneratedValue(strategy = GenerationType.IDENTITY) — база сама выдает id.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Имя магазина, например "Ларек у дома".
    @Column(nullable = false)
    private String name;

    // Этап развития: STALL (ларек), SHOP (магазин), CHAIN (сеть).
    // Храним строкой, чтобы не усложнять.
    @Column(nullable = false)
    private String stage;

    // Деньги магазина. Это не деньги игрока.
    @Column(nullable = false)
    private Integer money;

    // Сколько игрок забрал себе за все время.
    // Храним отдельно от money, чтобы не смешивать.
    @Column(nullable = false)
    private Integer withdrawnByPlayer;

    // Начальные деньги магазина. Нужны для сверки итогов.
    @Column(nullable = false)
    private Integer initialMoney;

    // Когда магазин создан.
    private LocalDateTime createdAt;

    // Пустой конструктор нужен JPA.
    public Shop() {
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

    public String getStage() {
        return stage;
    }

    public void setStage(String stage) {
        this.stage = stage;
    }

    public Integer getMoney() {
        return money;
    }

    public void setMoney(Integer money) {
        this.money = money;
    }

    public Integer getWithdrawnByPlayer() {
        return withdrawnByPlayer;
    }

    public void setWithdrawnByPlayer(Integer withdrawnByPlayer) {
        this.withdrawnByPlayer = withdrawnByPlayer;
    }

    public Integer getInitialMoney() {
        return initialMoney;
    }

    public void setInitialMoney(Integer initialMoney) {
        this.initialMoney = initialMoney;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}