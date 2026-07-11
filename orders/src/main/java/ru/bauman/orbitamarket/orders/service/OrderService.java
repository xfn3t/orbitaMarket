package ru.bauman.orbitamarket.orders.service;

import java.util.UUID;
import ru.bauman.orbitamarket.orders.service.dto.CreateOrderDto;
import ru.bauman.orbitamarket.orders.service.dto.OrderDto;

public interface OrderService {
    OrderDto create(CreateOrderDto dto);
    OrderDto getByUid(UUID uid);
}
