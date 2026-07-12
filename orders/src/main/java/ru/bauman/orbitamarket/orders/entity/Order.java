package ru.bauman.orbitamarket.orders.entity;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;
import ru.bauman.orbitamarket.orders.entity.enums.OrderStatus;
import ru.bauman.orbitamarket.orders.entity.enums.ProductType;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Order {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Id
    @Column(name = "uid", nullable = false, updatable = false)
    private UUID uid;

    @Column(name = "account_uid", nullable = false)
    private UUID accountUid;

    @Enumerated(EnumType.STRING)
    @Column(name = "product_type", nullable = false, length = 32)
    private ProductType productType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private OrderStatus status;

    @Column(name = "price", nullable = false, precision = 19, scale = 2)
    private BigDecimal price;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "payload", nullable = false, columnDefinition = "jsonb")
    private String payload;

    @Column(name = "error_message")
    private String errorMessage;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Order(UUID uid, UUID accountUid, ProductType productType,
                 OrderStatus status, BigDecimal price, Map<String, Object> payload) {
        this(uid, accountUid, productType, status, price, toJson(payload));
    }

    public Order(UUID uid, UUID accountUid, ProductType productType,
                 OrderStatus status, BigDecimal price, String payload) {
        Instant now = Instant.now();
        this.uid = uid;
        this.accountUid = accountUid;
        this.productType = productType;
        this.status = status;
        this.price = price;
        this.payload = payload;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public Map<String, Object> getPayloadAsMap() {
        try {
            return objectMapper.readValue(payload, new TypeReference<>() {});
        } catch (Exception e) {
            return Map.of();
        }
    }

    private static String toJson(Map<String, Object> map) {
        try {
            return objectMapper.writeValueAsString(map);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
