package org.example.service;

import org.example.entity.AdaptationState;
import org.example.repository.AdaptationStateRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

// Сервис адаптации спроса.
// Зачем он нужен: чтобы спрос на товар менялся по накопленным продажам.
// Например, если товар хорошо продается, коэффициент растет.
// Важно: адаптация влияет только на будущие продажи, прошлые операции не меняет.
@Service
public class AdaptationService {

    // Репозиторий параметров адаптации.
    private final AdaptationStateRepository adaptationStateRepository;

    // Конструктор для внедрения зависимости.
    public AdaptationService(AdaptationStateRepository adaptationStateRepository) {
        this.adaptationStateRepository = adaptationStateRepository;
    }

    // Получить коэффициент спроса для товара в магазине.
    // Если записи еще нет — создаем ее с начальным значением 1.0.
    // 1.0 значит обычный спрос, без изменений.
    public AdaptationState getOrCreate(Long shopId, Long productId) {
        return adaptationStateRepository.findByShopIdAndProductId(shopId, productId)
                .orElseGet(() -> {
                    AdaptationState state = new AdaptationState();
                    state.setShopId(shopId);
                    state.setProductId(productId);
                    // Начальный коэффициент спроса.
                    state.setDemandFactor(1.0);
                    // Продаж пока нет.
                    state.setSalesCount(0);
                    state.setLastUpdated(LocalDateTime.now());
                    return adaptationStateRepository.save(state);
                });
    }

    // Обновить коэффициент спроса после продажи.
    // Логика простая: чем больше продаж накопили, тем сильнее меняем коэффициент.

    public AdaptationState updateAfterSale(Long shopId, Long productId) {
        AdaptationState state = getOrCreate(shopId, productId);

        // Увеличиваем счетчик продаж.
        int salesCount = state.getSalesCount() + 1;
        state.setSalesCount(salesCount);

        // Коэффициент растет, если продажи идут.
        // Формула: 1.0 + salesCount * 0.01.
        // Например, после 10 продаж коэффициент станет 1.1.
        // Ограничиваем сверху, чтобы не улетел бесконечно.
        double newFactor = 1.0 + salesCount * 0.01;
        if (newFactor > 2.0) {
            newFactor = 2.0;
        }
        state.setDemandFactor(newFactor);
        state.setLastUpdated(LocalDateTime.now());

        return adaptationStateRepository.save(state);
    }

    // Получить все коэффициенты магазина.
    public List<AdaptationState> getByShop(Long shopId) {
        return adaptationStateRepository.findByShopId(shopId);
    }

    // Сбросить коэффициент к начальному значению 1.0.
    // Это нужно, чтобы игрок мог вернуть все как было.
    public AdaptationState reset(Long shopId, Long productId) {
        AdaptationState state = getOrCreate(shopId, productId);
        state.setDemandFactor(1.0);
        state.setSalesCount(0);
        state.setLastUpdated(LocalDateTime.now());
        return adaptationStateRepository.save(state);
    }
}
