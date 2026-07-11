package ru.bauman.orbitamarket.users.controller;

import java.security.Principal;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.bauman.orbitamarket.users.controller.mapper.UserControllerMapper;
import ru.bauman.orbitamarket.users.controller.response.UserResponse;
import ru.bauman.orbitamarket.users.service.UserService;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final UserControllerMapper controllerMapper;

    @GetMapping("/me")
    public UserResponse me(Principal principal) {
        return controllerMapper.toResponse(
                userService.getByUid(UUID.fromString(principal.getName()))
        );
    }
}
