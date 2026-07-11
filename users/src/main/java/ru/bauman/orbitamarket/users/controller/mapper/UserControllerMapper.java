package ru.bauman.orbitamarket.users.controller.mapper;

import org.springframework.stereotype.Component;
import ru.bauman.orbitamarket.users.controller.response.UserResponse;
import ru.bauman.orbitamarket.users.service.dto.UserDto;

@Component
public class UserControllerMapper {
    public UserResponse toResponse(UserDto dto) {
        return new UserResponse(dto.uid(), dto.login(), dto.fullName());
    }
}
