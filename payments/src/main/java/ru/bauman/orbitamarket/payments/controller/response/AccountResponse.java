package ru.bauman.orbitamarket.payments.controller.response;

import java.math.BigDecimal;
import java.util.UUID;

public record AccountResponse(
        UUID uid,
        BigDecimal balance,
        String currency
) {}
