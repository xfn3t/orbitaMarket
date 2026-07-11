package ru.bauman.orbitamarket.users.service;

import java.util.UUID;
import ru.bauman.orbitamarket.users.service.dto.UserDto;

public interface UserService {
    UserDto register(String login, String password, String fullName);
    UserDto getByUid(UUID uid);
}
