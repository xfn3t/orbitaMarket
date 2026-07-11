package ru.bauman.orbitamarket.orders.service;

import java.math.BigDecimal;
import java.util.Map;
import ru.bauman.orbitamarket.orders.entity.enums.ProductType;

public interface OrderValidator {
    ProductType parseProductType(String value);

    void validatePrice(BigDecimal price);
    void validatePayload(ProductType type, Map<String, Object> payload);
}
