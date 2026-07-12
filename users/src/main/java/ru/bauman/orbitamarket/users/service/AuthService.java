package ru.bauman.orbitamarket.users.service;

import java.util.UUID;
import ru.bauman.orbitamarket.users.controller.response.AuthorizeResponse;
import ru.bauman.orbitamarket.users.service.dto.TokenPairDto;
import ru.bauman.orbitamarket.users.service.dto.UserDto;

public interface AuthService {
    UserDto register(String login, String password, String fullName);
    TokenPairDto login(String login, String password);
    TokenPairDto refresh(String refreshToken);
    AuthorizeResponse authorize(UUID uid, String path);
}
