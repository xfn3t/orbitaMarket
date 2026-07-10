package ru.bauman.orbitamarket.users.controller.request;

import jakarta.validation.constraints.NotBlank;

public record RefreshRequest(
        @NotBlank 
        String refreshToken
) {}
