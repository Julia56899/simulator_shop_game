package org.example.service;


import org.example.dto.OperationResponse;
import org.example.dto.SummaryResponse;
import org.example.entity.*;
import org.example.repository.OperationRepository;
import org.example.repository.ProductRepository;
import org.example.repository.ShopRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

// Сервис операций.
// Здесь вся логика: поставка, продажа, вывод денег, сверка итогов, генерация потока продаж.
// Важно: деньги магазина и деньги игрока не смешиваются.
@Service
public class OperationService {

    private final OperationRepository operationRepository;
    private final ProductRepository productRepository;
    private final ShopRepository shopRepository;
    private final AutomationService automationService;
    private final AdaptationService adaptationService;

    // Конструктор для внедрения зависимостей.
    public OperationService(OperationRepository operationRepository,
                            ProductRepository productRepository,
                            ShopRepository shopRepository,
                            AutomationService automationService,
                            AdaptationService adaptationService) {
        this.operationRepository = operationRepository;
        this.productRepository = productRepository;
        this.shopRepository = shopRepository;
        this.automationService = automationService;
        this.adaptationService = adaptationService;
    }

    // ПОСТАВКА (SUPPLY).
    // Поставка увеличивает запас и уменьшает деньги магазина.
    // Если денег не хватает — операция не проводится, возвращаем сообщение.
    public OperationResponse supply(Long shopId, Long productId, Integer quantity) {
        Shop shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new RuntimeException("Магазин не найден"));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Товар не найден"));

        // Сумма закупки = закупочная цена * количество.
        int amount = product.getCost() * quantity;

        // Запоминаем деньги и остаток до операции.
        int moneyBefore = shop.getMoney();
        int stockBefore = product.getStock();

        // Проверяем, хватает ли денег.
        if (shop.getMoney() < amount) {
            OperationResponse response = new OperationResponse();
            response.setType("SUPPLY");
            response.setMessage("Не хватает денег на поставку");
            response.setMoneyBefore(moneyBefore);
            response.setMoneyAfter(moneyBefore);
            response.setStockBefore(stockBefore);
            response.setStockAfter(stockBefore);
            return response;
        }

        // Уменьшаем деньги магазина.
        shop.setMoney(shop.getMoney() - amount);
        // Увеличиваем остаток товара.
        product.setStock(product.getStock() + quantity);

        shopRepository.save(shop);
        productRepository.save(product);

        // Создаем запись операции.
        Operation op = new Operation();
        op.setType("SUPPLY");
        op.setShopId(shopId);
        op.setProductId(productId);
        op.setQuantity(quantity);
        op.setAmount(amount);
        op.setCreatedAt(LocalDateTime.now());
        op.setNote("Ручная поставка");
        operationRepository.save(op);

        // После поставки проверяем автоматизацию.
        String automationMessage = checkAndRunAutomation(shopId);

        // Формируем ответ для фронта.
        OperationResponse response = new OperationResponse();
        response.setOperationId(op.getId());
        response.setType("SUPPLY");
        response.setMessage("Поставка выполнена");
        response.setMoneyBefore(moneyBefore);
        response.setMoneyAfter(shop.getMoney());
        response.setStockBefore(stockBefore);
        response.setStockAfter(product.getStock());
        response.setAutomationTriggered(automationMessage != null);
        response.setAutomationMessage(automationMessage);
        return response;
    }

    // ПРОДАЖА (SALE).
    // Продажа уменьшает запас и увеличивает деньги магазина.
    // Нельзя продать товар, которого нет.
    public OperationResponse sale(Long shopId, Long productId, Integer quantity) {
        Shop shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new RuntimeException("Магазин не найден"));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Товар не найден"));

        // Сумма продажи = цена продажи * количество.
        int amount = product.getPrice() * quantity;

        int moneyBefore = shop.getMoney();
        int stockBefore = product.getStock();

        // Проверяем, хватает ли товара на складе.
        if (product.getStock() < quantity) {
            OperationResponse response = new OperationResponse();
            response.setType("SALE");
            response.setMessage("Недостаточно товара на складе");
            response.setMoneyBefore(moneyBefore);
            response.setMoneyAfter(moneyBefore);
            response.setStockBefore(stockBefore);
            response.setStockAfter(stockBefore);
            return response;
        }

        // Уменьшаем остаток, увеличиваем деньги.
        product.setStock(product.getStock() - quantity);
        shop.setMoney(shop.getMoney() + amount);

        productRepository.save(product);
        shopRepository.save(shop);

        // Создаем запись операции.
        Operation op = new Operation();
        op.setType("SALE");
        op.setShopId(shopId);
        op.setProductId(productId);
        op.setQuantity(quantity);
        op.setAmount(amount);
        op.setCreatedAt(LocalDateTime.now());
        op.setNote("Ручная продажа");
        operationRepository.save(op);

        // После продажи обновляем коэффициент спроса.
        adaptationService.updateAfterSale(shopId, productId);

        // Проверяем автоматизацию.
        String automationMessage = checkAndRunAutomation(shopId);

        OperationResponse response = new OperationResponse();
        response.setOperationId(op.getId());
        response.setType("SALE");
        response.setMessage("Продажа выполнена");
        response.setMoneyBefore(moneyBefore);
        response.setMoneyAfter(shop.getMoney());
        response.setStockBefore(stockBefore);
        response.setStockAfter(product.getStock());
        response.setAutomationTriggered(automationMessage != null);
        response.setAutomationMessage(automationMessage);
        return response;
    }

    // ГЕНЕРАЦИЯ ПОТОКА ПРОДАЖ.
    // Создает несколько случайных продаж за один вызов.
    // Учитывает коэффициент спроса: чем выше demandFactor, тем больше продаж генерируется.
    public String generateSalesFlow(Long shopId, Integer baseCount) {
        Shop shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new RuntimeException("Магазин не найден"));

        List<Product> products = productRepository.findByShopId(shopId);
        if (products.isEmpty()) {
            return "Нет товаров для продажи";
        }

        Random random = new Random();
        StringBuilder report = new StringBuilder();
        int totalGenerated = 0;

        for (Product product : products) {
            if (product.getStock() <= 0) {
                continue;
            }

            // Получаем коэффициент спроса для этого товара.
            AdaptationState state = adaptationService.getOrCreate(shopId, product.getId());

            // Считаем, сколько продаж сгенерировать с учетом коэффициента.
            // baseCount — базовое число продаж.
            // demandFactor — коэффициент спроса.
            // Например, baseCount = 5 и demandFactor = 1.5 дадут около 7-8 продаж.
            int count = (int) Math.round(baseCount * state.getDemandFactor());

            // Ограничиваем количество продаж остатком товара.
            count = Math.min(count, product.getStock());

            for (int i = 0; i < count; i++) {
                // Случайное количество для продажи, но не больше остатка.
                int qty = 1 + random.nextInt(Math.min(3, product.getStock()));
                if (qty <= 0) {
                    continue;
                }

                // Выполняем продажу.
                OperationResponse response = sale(shopId, product.getId(), qty);
                if (response.getMessage() != null && response.getMessage().contains("Недостаточно")) {
                    break;
                }

                totalGenerated++;
                report.append("Продано ").append(product.getName())
                        .append(" в количестве ").append(qty).append(". ");
            }
        }

        return "Сгенерировано продаж: " + totalGenerated + ". " + report.toString();
    }

    // ВЫВОД ДЕНЕГ (WITHDRAW).
    // Игрок забирает часть денег магазина себе.
    public OperationResponse withdraw(Long shopId, Integer amount) {
        Shop shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new RuntimeException("Магазин не найден"));

        int moneyBefore = shop.getMoney();

        if (shop.getMoney() < amount) {
            OperationResponse response = new OperationResponse();
            response.setType("WITHDRAW");
            response.setMessage("Недостаточно денег в магазине");
            response.setMoneyBefore(moneyBefore);
            response.setMoneyAfter(moneyBefore);
            return response;
        }

        shop.setMoney(shop.getMoney() - amount);
        shop.setWithdrawnByPlayer(shop.getWithdrawnByPlayer() + amount);
        shopRepository.save(shop);

        Operation op = new Operation();
        op.setType("WITHDRAW");
        op.setShopId(shopId);
        op.setQuantity(amount);
        op.setAmount(amount);
        op.setCreatedAt(LocalDateTime.now());
        op.setNote("Вывод игроком");
        operationRepository.save(op);

        OperationResponse response = new OperationResponse();
        response.setOperationId(op.getId());
        response.setType("WITHDRAW");
        response.setMessage("Деньги выведены");
        response.setMoneyBefore(moneyBefore);
        response.setMoneyAfter(shop.getMoney());
        return response;
    }

    // СВЕРКА ИТОГОВ.
    // Формула: initialMoney + totalSales - totalSupply - totalWithdrawn = currentMoney.
    public SummaryResponse getSummary(Long shopId) {
        Shop shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new RuntimeException("Магазин не найден"));

        int totalSales = operationRepository.sumAmountByShopIdAndType(shopId, "SALE");
        int totalSupply = operationRepository.sumAmountByShopIdAndType(shopId, "SUPPLY");
        int totalWithdrawn = operationRepository.sumAmountByShopIdAndType(shopId, "WITHDRAW");

        // Считаем, сколько должно быть денег по формуле.
        int expectedMoney = shop.getInitialMoney() + totalSales - totalSupply - totalWithdrawn;
        boolean consistent = expectedMoney == shop.getMoney();

        SummaryResponse response = new SummaryResponse();
        response.setShopId(shopId);
        response.setInitialMoney(shop.getInitialMoney());
        response.setTotalSales(totalSales);
        response.setTotalSupply(totalSupply);
        response.setTotalWithdrawn(totalWithdrawn);
        response.setCurrentMoney(shop.getMoney());
        response.setPlayerWithdrawn(shop.getWithdrawnByPlayer());
        response.setConsistent(consistent);
        return response;
    }

    // Проверка автоматизации после операции.
    // Возвращает текст, если что-то сработало, иначе null.
    private String checkAndRunAutomation(Long shopId) {
        List<AutomationRule> triggered = automationService.checkRules(shopId);
        if (triggered.isEmpty()) {
            return null;
        }

        StringBuilder message = new StringBuilder();
        for (AutomationRule rule : triggered) {
            Product product = productRepository.findById(rule.getProductId()).orElse(null);
            if (product == null) continue;

            // Считаем сумму заказа для автоматической поставки.
            // amount = закупочная цена товара * количество, которое нужно заказать.
            int amount = product.getCost() * rule.getOrderQuantity();
            Shop shop = shopRepository.findById(shopId).orElse(null);
            if (shop == null) continue;

            if (shop.getMoney() < amount) {
                message.append("Автоматизация: не хватает денег на заказ ").append(product.getName()).append(". ");
                continue;
            }

            shop.setMoney(shop.getMoney() - amount);
            product.setStock(product.getStock() + rule.getOrderQuantity());
            shopRepository.save(shop);
            productRepository.save(product);

            Operation op = new Operation();
            op.setType("SUPPLY");
            op.setShopId(shopId);
            op.setProductId(product.getId());
            op.setQuantity(rule.getOrderQuantity());
            op.setAmount(amount);
            op.setCreatedAt(LocalDateTime.now());
            op.setNote("Автоматизация");
            operationRepository.save(op);

            message.append("Автоматизация: заказан ").append(product.getName())
                    .append(" в количестве ").append(rule.getOrderQuantity()).append(". ");
        }
        return message.toString().trim();
    }
}