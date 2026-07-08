package ru.bauman.orbitamarket.payments.service.dto;

import java.math.BigDecimal;

public record TopUpDto(
        String userUid,
        BigDecimal amount
) {}
