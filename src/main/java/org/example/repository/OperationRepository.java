package org.example.repository;

import org.example.entity.Operation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

// Репозиторий для операций (поставка, продажа, вывод).
// Наследуемся от JpaRepository, чтобы получить save, findById, findAll и т.д.
public interface OperationRepository extends JpaRepository<Operation, Long> {

    // Все операции магазина, новые сверху.
    // OrderByCreatedAtDesc — сортировка по времени по убыванию.
    List<Operation> findByShopIdOrderByCreatedAtDesc(Long shopId);

    // Операции магазина с фильтром по типу.
    // Например, только SALE или только SUPPLY.
    List<Operation> findByShopIdAndTypeOrderByCreatedAtDesc(Long shopId, String type);

    // Операции магазина по конкретному товару.
    List<Operation> findByShopIdAndProductIdOrderByCreatedAtDesc(Long shopId, Long productId);

    // Сумма денег по операциям магазина определенного типа.
    // Например, сумма всех SALE (выручка) или всех SUPPLY (расходы).
    // COALESCE нужен, чтобы при отсутствии операций вернулся 0, а не null.
    @Query("SELECT COALESCE(SUM(o.amount), 0) FROM Operation o WHERE o.shopId = :shopId AND o.type = :type")
    Integer sumAmountByShopIdAndType(@Param("shopId") Long shopId, @Param("type") String type);

    // Количество операций магазина определенного типа.
    // Пригодится, например, чтобы посчитать, сколько было продаж.
    Long countByShopIdAndType(Long shopId, String type);
}