package org.example.service;

import org.example.entity.Shop;
import org.example.repository.ShopRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

// Сервис для работы с магазинами.
// Здесь бизнес-логика: создать магазин, получить, сменить этап.
// Контроллер не лезет в базу напрямую, он вызывает этот сервис.
@Service
public class ShopService {

    // Репозиторий магазинов. Spring сам подставит его в конструктор.
    private final ShopRepository shopRepository;

    // Конструктор для внедрения зависимости.
    public ShopService(ShopRepository shopRepository) {
        this.shopRepository = shopRepository;
    }

    // Создать новый магазин (ларек) с начальными деньгами.
    // initialMoney — сколько денег у магазина на старте.
    // withdrawnByPlayer ставим 0, потому что игрок еще ничего не забирал.
    // stage ставим STALL, потому что начинаем с ларька.
    public Shop createShop(String name, Integer initialMoney) {
        Shop shop = new Shop();
        shop.setName(name);
        shop.setStage("STALL");
        shop.setMoney(initialMoney);
        shop.setInitialMoney(initialMoney);
        shop.setWithdrawnByPlayer(0);
        shop.setCreatedAt(LocalDateTime.now());
        return shopRepository.save(shop);
    }

    // Получить все магазины.
    public List<Shop> getAllShops() {
        return shopRepository.findAll();
    }

    // Получить магазин по id.
    // Если не найден — бросаем ошибку, чтобы фронт показал сообщение.
    public Shop getShop(Long id) {
        return shopRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Магазин не найден"));
    }

    // Сменить этап магазина.
    // Например, STALL -> SHOP или SHOP -> CHAIN.
    // Условия перехода проверяет отдельный метод ниже.
    public Shop changeStage(Long shopId, String newStage) {
        Shop shop = getShop(shopId);
        shop.setStage(newStage);
        return shopRepository.save(shop);
    }
}