package ru.bauman.orbitamarket.orders.service.dto;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

public record CreateOrderDto(
        UUID accountUid,
        String productType,
        BigDecimal price,
        Map<String, Object> payload
) {}
