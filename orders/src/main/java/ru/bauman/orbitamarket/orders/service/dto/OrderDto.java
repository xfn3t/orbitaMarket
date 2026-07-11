package ru.bauman.orbitamarket.orders.service.dto;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import ru.bauman.orbitamarket.orders.entity.enums.OrderStatus;
import ru.bauman.orbitamarket.orders.entity.enums.ProductType;

public record OrderDto(
        UUID uid,
        UUID accountUid,
        ProductType productType,
        OrderStatus status,
        BigDecimal price,
        Map<String, Object> payload,
        String errorMessage
) {}
