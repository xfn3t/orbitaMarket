package ru.bauman.orbitamarket.orders.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.bauman.orbitamarket.orders.entity.Order;
import ru.bauman.orbitamarket.orders.entity.enums.OrderStatus;
import ru.bauman.orbitamarket.orders.exception.OrderNotFoundException;
import ru.bauman.orbitamarket.orders.repository.OrderRepository;
import ru.bauman.orbitamarket.orders.service.dto.event.PaymentResponseEvent;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentResponseConsumer {

    private final OrderRepository orderRepository;
    private final ObjectMapper objectMapper;

    @KafkaListener(
        topics = "${app.kafka.topics.payment-response}",
        groupId = "${spring.kafka.consumer.group-id}"
    )
    @Transactional
    public void handlePaymentResponse(String message) {
        try {
            PaymentResponseEvent event = objectMapper.readValue(
                message,
                PaymentResponseEvent.class
            );
            Order order = orderRepository
                .findById(event.orderId())
                .orElseThrow(() ->
                    new OrderNotFoundException(
                        "Order not found: " + event.orderId()
                    )
                );

            if ("SUCCESS".equals(event.status())) {
                order.setStatus(OrderStatus.PAID);
            } else {
                order.setStatus(OrderStatus.PAYMENT_FAILED);
                order.setErrorMessage(event.errorCode());
            }
            orderRepository.save(order);
            log.info(
                "Order {} updated to status {} after payment response",
                event.orderId(),
                order.getStatus()
            );
        } catch (JsonProcessingException e) {
            log.error(
                "Failed to deserialize payment response: {}",
                e.getMessage()
            );
        }
    }
}
