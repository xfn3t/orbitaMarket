package ru.bauman.orbitamarket.orders.service.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import ru.bauman.orbitamarket.orders.entity.Order;
import ru.bauman.orbitamarket.orders.service.dto.OrderDto;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface OrderMapper {
    OrderDto toDto(Order order);
}
