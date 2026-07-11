package ru.bauman.orbitamarket.users.service.dto;

import java.util.UUID;

public record UserDto(
        UUID uid,
        String login,
        String fullName
) {
}
