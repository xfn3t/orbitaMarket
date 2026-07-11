package ru.bauman.orbitamarket.users.controller.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Size(min = 3, max = 128) 
        String login,
        
        @NotBlank @Size(min = 6, max = 255) 
        String password,
        
        @NotBlank @Size(max = 255) 
        String fullName
) {}
