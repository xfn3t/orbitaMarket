package ru.bauman.orbitamarket.orders.controller;

import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.bauman.orbitamarket.orders.controller.mapper.OrderControllerMapper;
import ru.bauman.orbitamarket.orders.controller.request.CreateOrderRequest;
import ru.bauman.orbitamarket.orders.controller.response.OrderResponse;
import ru.bauman.orbitamarket.orders.service.OrderService;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final OrderControllerMapper mapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(
        @RequestHeader("X-User-Uid") String userUid,
        @Valid @RequestBody CreateOrderRequest request
    ) {
        return mapper.toResponse(
            orderService.create(mapper.toDto(UUID.fromString(userUid), request))
        );
    }

    @GetMapping("/{uid}")
    public OrderResponse getByUid(@PathVariable UUID uid) {
        return mapper.toResponse(orderService.getByUid(uid));
    }
}
