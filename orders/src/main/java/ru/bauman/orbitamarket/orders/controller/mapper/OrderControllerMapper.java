package ru.bauman.orbitamarket.orders.controller.mapper;

import java.util.UUID;
import org.springframework.stereotype.Component;
import ru.bauman.orbitamarket.orders.controller.request.CreateOrderRequest;
import ru.bauman.orbitamarket.orders.controller.response.OrderResponse;
import ru.bauman.orbitamarket.orders.service.dto.CreateOrderDto;
import ru.bauman.orbitamarket.orders.service.dto.OrderDto;

@Component
public class OrderControllerMapper {

    public CreateOrderDto toDto(UUID userUid, CreateOrderRequest request) {
        return new CreateOrderDto(
            userUid,
            request.product_type(),
            request.price(),
            request.payload()
        );
    }

    public OrderResponse toResponse(OrderDto dto) {
        return new OrderResponse(
            dto.uid(),
            dto.accountUid(),
            dto.productType().name(),
            dto.status().name(),
            dto.price(),
            dto.payload(),
            dto.errorMessage()
        );
    }
}
