package ru.bauman.orbitamarket.users.controller.request;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank 
        String login,

        @NotBlank 
        String password
) {}
