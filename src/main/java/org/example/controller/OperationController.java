package org.example.controller;


import org.example.dto.OperationRequest;
import org.example.dto.OperationResponse;
import org.example.dto.SummaryResponse;
import org.example.entity.Operation;
import org.example.repository.OperationRepository;
import org.example.service.OperationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// REST-контроллер для операций.
// Принимает запросы от фронта и вызывает OperationService.
@RestController
@RequestMapping("/api/operations")
public class OperationController {

    // Сервис операций.
    private final OperationService operationService;

    // Репозиторий операций нужен для истории и фильтрации.
    // Это простая выборка, поэтому можно обращаться напрямую.
    private final OperationRepository operationRepository;

    // Конструктор для внедрения зависимостей.
    public OperationController(OperationService operationService,
                               OperationRepository operationRepository) {
        this.operationService = operationService;
        this.operationRepository = operationRepository;
    }

    // Выполнить операцию: поставка, продажа или вывод.
    // POST /api/operations
    // Тело запроса — JSON с полями shopId, productId, quantity, type.
    @PostMapping
    public OperationResponse performOperation(@RequestBody OperationRequest request) {
        // В зависимости от типа вызываем нужный метод сервиса.
        switch (request.getType()) {
            case "SUPPLY":
                return operationService.supply(request.getShopId(), request.getProductId(), request.getQuantity());
            case "SALE":
                return operationService.sale(request.getShopId(), request.getProductId(), request.getQuantity());
            case "WITHDRAW":
                return operationService.withdraw(request.getShopId(), request.getQuantity());
            default:
                throw new RuntimeException("Неизвестный тип операции: " + request.getType());
        }
    }

    // История операций магазина.
    // GET /api/operations?shopId=1
    // Можно фильтровать по типу: ?shopId=1&type=SALE
    // И по товару: ?shopId=1&productId=2
    @GetMapping
    public List<Operation> getOperations(@RequestParam Long shopId,
                                         @RequestParam(required = false) String type,
                                         @RequestParam(required = false) Long productId) {
        if (type != null && !type.isBlank()) {
            return operationRepository.findByShopIdAndTypeOrderByCreatedAtDesc(shopId, type);
        }
        if (productId != null) {
            return operationRepository.findByShopIdAndProductIdOrderByCreatedAtDesc(shopId, productId);
        }
        return operationRepository.findByShopIdOrderByCreatedAtDesc(shopId);
    }

    // Сверка итогов магазина.
    // GET /api/operations/summary?shopId=1
    @GetMapping("/summary")
    public SummaryResponse getSummary(@RequestParam Long shopId) {
        return operationService.getSummary(shopId);
    }
}