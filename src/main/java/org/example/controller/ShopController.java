package org.example.controller;


import org.example.entity.Shop;
import org.example.service.ShopService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// REST-контроллер для магазинов.
// Он принимает HTTP-запросы от фронта и вызывает ShopService.
// Возвращает JSON.
@RestController
@RequestMapping("/api/shops")
public class ShopController {

    // Сервис магазинов. Spring подставит его в конструктор.
    private final ShopService shopService;

    // Конструктор для внедрения зависимости.
    public ShopController(ShopService shopService) {
        this.shopService = shopService;
    }

    // Получить все магазины.
    // GET /api/shops
    @GetMapping
    public List<Shop> getAllShops() {
        return shopService.getAllShops();
    }

    // Получить магазин по id.
    // GET /api/shops/{id}
    @GetMapping("/{id}")
    public Shop getShop(@PathVariable Long id) {
        return shopService.getShop(id);
    }

    // Создать магазин.
    // POST /api/shops?name=Ларек&initialMoney=1000
    // Параметры передаются в query string, чтобы не делать отдельный DTO.
    @PostMapping
    public Shop createShop(@RequestParam String name, @RequestParam Integer initialMoney) {
        return shopService.createShop(name, initialMoney);
    }

    // Сменить этап магазина.
    // PUT /api/shops/{id}/stage?stage=SHOP
    @PutMapping("/{id}/stage")
    public Shop changeStage(@PathVariable Long id, @RequestParam String stage) {
        return shopService.changeStage(id, stage);
    }
}