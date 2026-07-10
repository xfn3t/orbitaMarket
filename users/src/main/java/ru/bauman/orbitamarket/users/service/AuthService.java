package ru.bauman.orbitamarket.users.service;

import ru.bauman.orbitamarket.users.service.dto.TokenPairDto;
import ru.bauman.orbitamarket.users.service.dto.UserDto;

public interface AuthService {
    UserDto register(String login, String password, String fullName);
    TokenPairDto login(String login, String password);
    TokenPairDto refresh(String refreshToken);
}
