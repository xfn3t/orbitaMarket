package ru.bauman.orbitamarket.users.service.dto;

public record TokenPairDto(
        String accessToken,
        String refreshToken
) {
}
