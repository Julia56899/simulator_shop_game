package org.example.controller;


import org.example.entity.AdaptationState;
import org.example.service.AdaptationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// REST-контроллер для параметров адаптации спроса.
// Принимает запросы от фронта и вызывает AdaptationService.
@RestController
@RequestMapping("/api/adaptation")
public class AdaptationController {

    // Сервис адаптации.
    private final AdaptationService adaptationService;

    // Конструктор для внедрения зависимости.
    public AdaptationController(AdaptationService adaptationService) {
        this.adaptationService = adaptationService;
    }

    // Получить коэффициенты спроса всех товаров магазина.
    // GET /api/adaptation?shopId=1
    @GetMapping
    public List<AdaptationState> getByShop(@RequestParam Long shopId) {
        return adaptationService.getByShop(shopId);
    }

    // Сбросить коэффициент спроса для товара.
    // POST /api/adaptation/reset?shopId=1&productId=2
    @PostMapping("/reset")
    public AdaptationState reset(@RequestParam Long shopId,
                                 @RequestParam Long productId) {
        return adaptationService.reset(shopId, productId);
    }
}