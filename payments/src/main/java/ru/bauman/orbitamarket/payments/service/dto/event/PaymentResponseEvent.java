package ru.bauman.orbitamarket.payments.service.dto.event;

import java.math.BigDecimal;
import java.util.UUID;

public record PaymentResponseEvent(
        UUID eventId,
        UUID orderId,
        UUID userId,
        String status,
        BigDecimal newBalance,
        BigDecimal amount,
        String errorCode
) {}
