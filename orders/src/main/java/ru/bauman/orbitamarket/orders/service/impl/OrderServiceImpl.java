package ru.bauman.orbitamarket.orders.service.impl;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bauman.orbitamarket.orders.entity.Order;
import ru.bauman.orbitamarket.orders.entity.enums.OrderStatus;
import ru.bauman.orbitamarket.orders.entity.enums.ProductType;
import ru.bauman.orbitamarket.orders.exception.OrderNotFoundException;
import ru.bauman.orbitamarket.orders.repository.OrderRepository;
import ru.bauman.orbitamarket.orders.service.OrderService;
import ru.bauman.orbitamarket.orders.service.OrderValidator;
import ru.bauman.orbitamarket.orders.service.dto.CreateOrderDto;
import ru.bauman.orbitamarket.orders.service.dto.OrderDto;
import ru.bauman.orbitamarket.orders.service.mapper.OrderMapper;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    
    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final OrderValidator validator;

    @Override
    @Transactional
    public OrderDto create(CreateOrderDto dto) {
        ProductType productType = validator.parseProductType(dto.productType());
        validator.validatePrice(dto.price());
        validator.validatePayload(productType, dto.payload());

        Order order = new Order(
            UUID.randomUUID(),
            dto.accountUid(),
            productType,
            OrderStatus.CREATED,
            dto.price(),
            dto.payload()
        );
        return orderMapper.toDto(orderRepository.save(order));
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDto getByUid(UUID uid) {
        Order order = orderRepository
            .findById(uid)
            .orElseThrow(() -> new OrderNotFoundException("Order not found: " + uid));

        return orderMapper.toDto(order);
    }
}
