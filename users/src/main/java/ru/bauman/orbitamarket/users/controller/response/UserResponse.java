package ru.bauman.orbitamarket.users.controller.response;

import java.util.UUID;

public record UserResponse(
        UUID uid,
        String login,
        String fullName
) {}
