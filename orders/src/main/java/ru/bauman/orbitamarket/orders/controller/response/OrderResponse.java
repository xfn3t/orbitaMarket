package ru.bauman.orbitamarket.orders.controller.response;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

public record OrderResponse(
        UUID uid,
        UUID accountUid,
        String productType,
        String status,
        BigDecimal price,
        Map<String, Object> payload,
        String errorMessage
) {}
