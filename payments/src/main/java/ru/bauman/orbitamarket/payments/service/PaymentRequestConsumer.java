package ru.bauman.orbitamarket.payments.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.bauman.orbitamarket.payments.entity.Account;
import ru.bauman.orbitamarket.payments.exception.AccountNotFoundException;
import ru.bauman.orbitamarket.payments.exception.InsufficientFundsException;
import ru.bauman.orbitamarket.payments.repository.AccountRepository;
import ru.bauman.orbitamarket.payments.service.dto.event.PaymentRequestEvent;
import ru.bauman.orbitamarket.payments.service.dto.event.PaymentResponseEvent;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentRequestConsumer {

    @Value("${app.kafka.topics.payment-response}")
    private String paymentResponseTopic;

    private final AccountRepository accountRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @KafkaListener(
        topics = "${app.kafka.topics.payment-request}",
        groupId = "${spring.kafka.consumer.group-id}"
    )
    @Transactional
    public void handlePaymentRequest(String message) {
        try {
            PaymentRequestEvent request = objectMapper.readValue(
                message,
                PaymentRequestEvent.class
            );

            PaymentResponseEvent response;
            
            try {
                Account account = accountRepository
                    .findByUid(request.userId())
                    .orElseThrow(() ->
                        new AccountNotFoundException("Account not found: " + request.userId())
                    );
                    
                if (account.getBalance().compareTo(request.amount()) < 0) {
                    throw new InsufficientFundsException("Insufficient funds");
                }
                
                account.setBalance(account.getBalance().subtract(request.amount()));
                accountRepository.save(account);

                response = new PaymentResponseEvent(
                    request.eventId(),
                    request.orderId(),
                    request.userId(),
                    "SUCCESS",
                    account.getBalance(),
                    request.amount(),
                    null
                );
                
                log.info(
                    "Payment succeeded for order {}: new balance {}",
                    request.orderId(),
                    account.getBalance()
                );
                
            } catch (AccountNotFoundException | InsufficientFundsException e) {
                response = new PaymentResponseEvent(
                    request.eventId(),
                    request.orderId(),
                    request.userId(),
                    "FAILED",
                    null,
                    request.amount(),
                    e.getClass().getSimpleName()
                );
                log.warn(
                    "Payment failed for order {}: {}",
                    request.orderId(),
                    e.getMessage()
                );
            }
            
            kafkaTemplate.send(
                paymentResponseTopic,
                request.eventId().toString(),
                objectMapper.writeValueAsString(response)
            );
            
        } catch (JsonProcessingException e) {
            log.error("Failed to process payment request: {}", e.getMessage());
        }
    }
}
