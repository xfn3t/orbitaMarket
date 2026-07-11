package ru.bauman.orbitamarket.orders.service.dto.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentRequestEvent(
        UUID eventId,
        UUID orderId,
        UUID userId,
        BigDecimal amount,
        Instant occurredAt
) {}
