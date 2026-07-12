package ru.bauman.orbitamarket.users.service;

import io.jsonwebtoken.Claims;
import java.util.UUID;

public interface JwtService {
    String generateAccessToken(UUID uid, String login);
    String generateRefreshToken(UUID uid, String login);
    Claims parseToken(String token);
}
