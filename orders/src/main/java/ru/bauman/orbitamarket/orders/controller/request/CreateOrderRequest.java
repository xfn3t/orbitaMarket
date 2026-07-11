package ru.bauman.orbitamarket.orders.controller.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Map;

public record CreateOrderRequest(
        @NotBlank
        String product_type,

        @NotNull @DecimalMin(value = "0.01")
        BigDecimal price,

        @NotNull
        Map<String, Object> payload
) {}
