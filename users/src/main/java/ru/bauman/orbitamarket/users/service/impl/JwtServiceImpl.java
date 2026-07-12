package ru.bauman.orbitamarket.users.service.impl;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;
import ru.bauman.orbitamarket.users.config.JwtProperties;
import ru.bauman.orbitamarket.users.service.JwtService;

@Service
public class JwtServiceImpl implements JwtService {

    private final JwtProperties jwtProperties;
    private final SecretKey secretKey;

    public JwtServiceImpl(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
        this.secretKey = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public String generateAccessToken(UUID uid, String login) {
        return buildToken(uid, login, jwtProperties.getAccessTokenExpiration() * 1000);
    }

    @Override
    public String generateRefreshToken(UUID uid, String login) {
        return buildToken(uid, login, jwtProperties.getRefreshTokenExpiration() * 1000);
    }

    @Override
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private String buildToken(UUID uid, String login, long expirationMs) {
        Date now = new Date();
        return Jwts.builder()
                .subject(uid.toString())
                .claim("login", login)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expirationMs))
                .signWith(secretKey)
                .compact();
    }
}
