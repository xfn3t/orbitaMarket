package ru.bauman.orbitamarket.orders.repository;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.bauman.orbitamarket.orders.entity.Order;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {
}
