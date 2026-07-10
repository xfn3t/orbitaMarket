package ru.bauman.orbitamarket.users.service;

import io.jsonwebtoken.Claims;
import java.util.UUID;

// Вряд-ли они когда-то будут расширяться, но для красоты, почему бы и нет
public interface JwtService {
    String generateAccessToken(UUID uid, String login);
    String generateRefreshToken(UUID uid, String login);
    Claims parseToken(String token);
}
