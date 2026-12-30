package org.example.repository;

import org.example.entity.AutomationRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Репозиторий для правил автоматизации.
// Здесь только доступ к базе: сохранить, найти, удалить правило.
// Проверка условия (stock <= threshold) и создание заказа будут в сервисе.
public interface AutomationRuleRepository extends JpaRepository<AutomationRule, Long> {

    // Все правила магазина.
    List<AutomationRule> findByShopId(Long shopId);

    // Все правила магазина для конкретного товара.
    List<AutomationRule> findByShopIdAndProductId(Long shopId, Long productId);

    // Только включенные правила магазина.
    // Используем, когда проверяем, что сработало после операции.
    List<AutomationRule> findByShopIdAndEnabledTrue(Long shopId);
}
