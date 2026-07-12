package ru.bauman.orbitamarket.orders.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bauman.orbitamarket.orders.entity.Order;
import ru.bauman.orbitamarket.orders.entity.OutboxMessage;
import ru.bauman.orbitamarket.orders.entity.enums.OrderStatus;
import ru.bauman.orbitamarket.orders.entity.enums.ProductType;
import ru.bauman.orbitamarket.orders.exception.OrderNotFoundException;
import ru.bauman.orbitamarket.orders.repository.OrderRepository;
import ru.bauman.orbitamarket.orders.repository.OutboxRepository;
import ru.bauman.orbitamarket.orders.service.OrderService;
import ru.bauman.orbitamarket.orders.service.OrderValidator;
import ru.bauman.orbitamarket.orders.service.dto.CreateOrderDto;
import ru.bauman.orbitamarket.orders.service.dto.OrderDto;
import ru.bauman.orbitamarket.orders.service.dto.event.PaymentRequestEvent;
import ru.bauman.orbitamarket.orders.service.mapper.OrderMapper;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    @Value("${app.kafka.topics.payment-request}")
    private String paymentRequestTopic;

    private final OrderRepository orderRepository;
    private final OutboxRepository outboxRepository;
    private final OrderMapper orderMapper;
    private final OrderValidator validator;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public OrderDto create(CreateOrderDto dto) {
        ProductType productType = validator.parseProductType(dto.productType());
        validator.validatePrice(dto.price());
        validator.validatePayload(productType, dto.payload());

        UUID orderId = UUID.randomUUID();
        Order order = new Order(
            orderId,
            dto.accountUid(),
            productType,
            OrderStatus.CREATED,
            dto.price(),
            dto.payload()
        );
        orderRepository.save(order);

        PaymentRequestEvent event = new PaymentRequestEvent(
            UUID.randomUUID(),
            orderId,
            dto.accountUid(),
            dto.price(),
            Instant.now()
        );
        try {
            String payload = objectMapper.writeValueAsString(event);
            outboxRepository.save(
                new OutboxMessage(event.eventId(), paymentRequestTopic, payload)
            );
            order.setStatus(OrderStatus.PAYMENT_PENDING);
            orderRepository.save(order);
            log.info(
                "Payment request event {} persisted to outbox for order {}, status updated to PAYMENT_PENDING",
                event.eventId(),
                orderId
            );
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                "Failed to serialize payment request event",
                e
            );
        }

        return orderMapper.toDto(order);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDto getByUid(UUID uid) {
        Order order = orderRepository
            .findById(uid)
            .orElseThrow(() ->
                new OrderNotFoundException("Order not found: " + uid)
            );
        return orderMapper.toDto(order);
    }
}
