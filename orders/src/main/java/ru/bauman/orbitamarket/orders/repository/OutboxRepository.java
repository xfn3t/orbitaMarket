package ru.bauman.orbitamarket.orders.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.bauman.orbitamarket.orders.entity.OutboxMessage;

public interface OutboxRepository extends JpaRepository<OutboxMessage, Long> {
    List<OutboxMessage> findByStatus(OutboxMessage.OutboxStatus status);
}
