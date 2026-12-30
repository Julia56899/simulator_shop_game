package org.example.service;

import org.example.entity.AutomationRule;
import org.example.entity.Product;
import org.example.repository.AutomationRuleRepository;
import org.example.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

// Сервис автоматизации.
// Зачем он нужен: игрок настраивает правило, и магазин сам заказывает товар,
// когда остаток становится низким.
// Этот сервис только проверяет правила и говорит, что нужно заказать.
// Саму операцию поставки создает OperationService.
@Service
public class AutomationService {

    // Репозиторий правил автоматизации.
    private final AutomationRuleRepository automationRuleRepository;

    // Репозиторий товаров, чтобы смотреть остаток.
    private final ProductRepository productRepository;

    // Конструктор для внедрения зависимостей.
    public AutomationService(AutomationRuleRepository automationRuleRepository,
                             ProductRepository productRepository) {
        this.automationRuleRepository = automationRuleRepository;
        this.productRepository = productRepository;
    }

    // Создать правило автоматизации.
    // shopId — в каком магазине.
    // productId — для какого товара.
    // threshold — при каком остатке заказывать.
    // orderQuantity — сколько заказать.
    public AutomationRule createRule(Long shopId, Long productId, Integer threshold, Integer orderQuantity) {
        AutomationRule rule = new AutomationRule();
        rule.setShopId(shopId);
        rule.setProductId(productId);
        rule.setThreshold(threshold);
        rule.setOrderQuantity(orderQuantity);
        rule.setEnabled(true);
        return automationRuleRepository.save(rule);
    }

    // Получить все правила магазина.
    public List<AutomationRule> getRulesByShop(Long shopId) {
        return automationRuleRepository.findByShopId(shopId);
    }

    // Включить или выключить правило.
    public AutomationRule setEnabled(Long ruleId, Boolean enabled) {
        AutomationRule rule = automationRuleRepository.findById(ruleId)
                .orElseThrow(() -> new RuntimeException("Правило не найдено"));
        rule.setEnabled(enabled);
        return automationRuleRepository.save(rule);
    }

    // Проверить все включенные правила магазина.
    // Возвращаем список правил, которые сработали.
    // Сработало — значит правило включено, остаток товара <= threshold.
    public List<AutomationRule> checkRules(Long shopId) {
        List<AutomationRule> triggered = new ArrayList<>();
        List<AutomationRule> rules = automationRuleRepository.findByShopIdAndEnabledTrue(shopId);

        for (AutomationRule rule : rules) {
            // Находим товар по id.
            Product product = productRepository.findById(rule.getProductId()).orElse(null);
            if (product == null) {
                continue;
            }
            // Проверяем условие: остаток меньше или равен порогу.
            if (product.getStock() <= rule.getThreshold()) {
                triggered.add(rule);
            }
        }
        return triggered;
    }
}