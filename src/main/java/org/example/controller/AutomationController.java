package org.example.controller;


import org.example.entity.AutomationRule;
import org.example.service.AutomationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// REST-контроллер для правил автоматизации.
// Принимает запросы от фронта и вызывает AutomationService.
@RestController
@RequestMapping("/api/automation")
public class AutomationController {

    // Сервис автоматизации.
    private final AutomationService automationService;

    // Конструктор для внедрения зависимости.
    public AutomationController(AutomationService automationService) {
        this.automationService = automationService;
    }

    // Получить все правила магазина.
    // GET /api/automation/rules?shopId=1
    @GetMapping("/rules")
    public List<AutomationRule> getRules(@RequestParam Long shopId) {
        return automationService.getRulesByShop(shopId);
    }

    // Создать правило.
    // POST /api/automation/rules?shopId=1&productId=2&threshold=5&orderQuantity=20
    @PostMapping("/rules")
    public AutomationRule createRule(@RequestParam Long shopId,
                                     @RequestParam Long productId,
                                     @RequestParam Integer threshold,
                                     @RequestParam Integer orderQuantity) {
        return automationService.createRule(shopId, productId, threshold, orderQuantity);
    }

    // Включить или выключить правило.
    // PUT /api/automation/rules/{ruleId}/enabled?enabled=true
    @PutMapping("/rules/{ruleId}/enabled")
    public AutomationRule setEnabled(@PathVariable Long ruleId,
                                     @RequestParam Boolean enabled) {
        return automationService.setEnabled(ruleId, enabled);
    }
}