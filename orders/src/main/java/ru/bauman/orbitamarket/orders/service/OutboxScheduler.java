package ru.bauman.orbitamarket.orders.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.bauman.orbitamarket.orders.entity.OutboxMessage;
import ru.bauman.orbitamarket.orders.repository.OutboxRepository;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxScheduler {

    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Scheduled(fixedDelayString = "${outbox.scheduler.fixed-delay-ms}")
    @Transactional
    public void processOutbox() {
        List<OutboxMessage> pending = outboxRepository.findByStatus(OutboxMessage.OutboxStatus.PENDING);
        for (OutboxMessage msg : pending) {
            try {
                kafkaTemplate.send(msg.getTopic(), msg.getEventId().toString(), msg.getPayload()).get();
                msg.markSent();
                outboxRepository.save(msg);
                log.info("Outbox event {} sent to topic {}", msg.getEventId(), msg.getTopic());
            } catch (Exception e) {
                log.error("Failed to send outbox event {}: {}", msg.getEventId(), e.getMessage());
            }
        }
    }
}
