package ru.bauman.orbitamarket.users.controller;

import jakarta.validation.Valid;
import java.security.Principal;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.bauman.orbitamarket.users.controller.mapper.UserControllerMapper;
import ru.bauman.orbitamarket.users.controller.request.LoginRequest;
import ru.bauman.orbitamarket.users.controller.request.RefreshRequest;
import ru.bauman.orbitamarket.users.controller.request.RegisterRequest;
import ru.bauman.orbitamarket.users.controller.response.AuthorizeResponse;
import ru.bauman.orbitamarket.users.controller.response.UserResponse;
import ru.bauman.orbitamarket.users.service.AuthService;
import ru.bauman.orbitamarket.users.service.dto.TokenPairDto;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserControllerMapper controllerMapper;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return controllerMapper.toResponse(
                authService.register(request.login(), request.password(), request.fullName())
        );
    }

    @PostMapping("/login")
    public TokenPairDto login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request.login(), request.password());
    }

    @PostMapping("/refresh")
    public TokenPairDto refresh(@Valid @RequestBody RefreshRequest request) {
        return authService.refresh(request.refreshToken());
    }

    @PostMapping("/authorize")
    public AuthorizeResponse authorize(Principal principal, @RequestBody Map<String, String> body) {
        UUID uid = UUID.fromString(principal.getName());
        String path = body.get("path");
        return authService.authorize(uid, path);
    }
}
