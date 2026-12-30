package org.example.repository;

import org.example.entity.AdaptationState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

// Репозиторий для параметров адаптации спроса.
// Здесь только доступ к базе: найти, сохранить, удалить.
// Логика изменения коэффициента будет в сервисе.
public interface AdaptationStateRepository extends JpaRepository<AdaptationState, Long> {

    // Найти коэффициент спроса для конкретного товара в конкретном магазине.
    // Optional нужен, потому что записи может еще не быть.
    // Если записи нет — сервис создаст ее с начальным значением 1.0.
    Optional<AdaptationState> findByShopIdAndProductId(Long shopId, Long productId);

    // Найти коэффициенты для всех товаров магазина.
    List<AdaptationState> findByShopId(Long shopId);
}
