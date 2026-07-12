package ru.bauman.orbitamarket.users.controller.response;

import java.util.UUID;

public record AuthorizeResponse(
        boolean allowed,
        UUID uid
) {}
