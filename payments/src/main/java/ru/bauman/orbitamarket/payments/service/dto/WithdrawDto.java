package ru.bauman.orbitamarket.payments.service.dto;

import java.math.BigDecimal;

public record WithdrawDto(
        String userUid,
        BigDecimal amount
) {}
