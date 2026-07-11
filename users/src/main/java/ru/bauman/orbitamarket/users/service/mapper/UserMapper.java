package ru.bauman.orbitamarket.users.service.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import ru.bauman.orbitamarket.users.entity.User;
import ru.bauman.orbitamarket.users.service.dto.UserDto;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {
    UserDto toDto(User user);
}
