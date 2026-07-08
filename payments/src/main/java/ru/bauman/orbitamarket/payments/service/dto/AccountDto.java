package ru.bauman.orbitamarket.payments.service.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record AccountDto(
        UUID uid,
        BigDecimal balance,
        String currency
) {}
