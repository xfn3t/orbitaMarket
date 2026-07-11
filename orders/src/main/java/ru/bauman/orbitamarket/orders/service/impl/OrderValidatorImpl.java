package ru.bauman.orbitamarket.orders.service.impl;

import java.math.BigDecimal;
import java.util.Map;
import org.springframework.stereotype.Component;
import ru.bauman.orbitamarket.orders.entity.enums.ProductType;
import ru.bauman.orbitamarket.orders.exception.OrderValidationException;
import ru.bauman.orbitamarket.orders.service.OrderValidator;

@Component
public class OrderValidatorImpl implements OrderValidator {

    @Override
    public ProductType parseProductType(String value) {
        try {
            return ProductType.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new OrderValidationException("Invalid product_type: " + value + ". Allowed: ARCHIVE, TASKING, MONITORING");
        }
    }

    @Override
    public void validatePrice(BigDecimal price) {
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new OrderValidationException("Price must be greater than 0");
        }
    }

    @Override
    public void validatePayload(ProductType type, Map<String, Object> payload) {
        if (payload == null) {
            throw new OrderValidationException("Payload is required");
        }

        requireNonBlank(payload, "aoi");

        if (!isPolygon((String) payload.get("aoi"))) {
            throw new OrderValidationException("AOI must be a valid POLYGON string");
        }
        
        switch (type) {
            case ARCHIVE -> {
                requireNonBlank(payload, "capture_date");
                requireNonBlank(payload, "sensor_type");
            }
            case TASKING -> {
                requireNonBlank(payload, "time_window");
                requireNonBlank(payload, "sensor_type");
            }
            case MONITORING -> {
                requireNonBlank(payload, "sensor_type");
                requireNonBlank(payload, "cadence");
                requireValidCadence((String) payload.get("cadence"));
                requireNonBlank(payload, "duration_days");
            }
        }
    }

    private void requireNonBlank(Map<String, Object> payload, String field) {
        Object value = payload.get(field);
        if (!(value instanceof String str) || str.isBlank()) {
            throw new OrderValidationException("Payload must contain non-blank field: " + field);
        }
    }

    private void requireValidCadence(String cadence) {
        if (!"DAILY".equalsIgnoreCase(cadence) && !"WEEKLY".equalsIgnoreCase(cadence)) {
            throw new OrderValidationException("cadence must be DAILY or WEEKLY, got: " + cadence);
        }
    }

    private boolean isPolygon(String value) {
        return value != null && value.toUpperCase().trim().startsWith("POLYGON");
    }
}
