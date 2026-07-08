package ru.bauman.orbitamarket.payments.controller.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record TopUpRequest(
        @NotNull(message = "Amount must not be null")
        @DecimalMin(value = "1.00", message = "Amount must be at least 1")
        BigDecimal amount
) {}
