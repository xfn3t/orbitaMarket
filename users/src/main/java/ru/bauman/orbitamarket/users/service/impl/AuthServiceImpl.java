package ru.bauman.orbitamarket.users.service.impl;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bauman.orbitamarket.users.entity.User;
import ru.bauman.orbitamarket.users.exception.InvalidCredentialsException;
import ru.bauman.orbitamarket.users.exception.UserNotFoundException;
import ru.bauman.orbitamarket.users.repository.UserRepository;
import ru.bauman.orbitamarket.users.service.AuthService;
import ru.bauman.orbitamarket.users.service.JwtService;
import ru.bauman.orbitamarket.users.service.UserService;
import ru.bauman.orbitamarket.users.service.dto.TokenPairDto;
import ru.bauman.orbitamarket.users.service.dto.UserDto;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserService userService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    public UserDto register(String login, String password, String fullName) {
        return userService.register(login, password, fullName);
    }

    @Override
    @Transactional(readOnly = true)
    public TokenPairDto login(String login, String password) {
        User user = userRepository
            .findByLogin(login)
            .orElseThrow(() ->
                new InvalidCredentialsException("Invalid login or password")
            );
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new InvalidCredentialsException("Invalid login or password");
        }
        return buildTokens(user.getUid(), user.getLogin());
    }

    @Override
    @Transactional(readOnly = true)
    public TokenPairDto refresh(String refreshToken) {
        UUID uid = UUID.fromString(
            jwtService.parseToken(refreshToken).getSubject()
        );
        User user = userRepository
            .findById(uid)
            .orElseThrow(() ->
                new UserNotFoundException("User not found: " + uid)
            );
        return buildTokens(user.getUid(), user.getLogin());
    }

    private TokenPairDto buildTokens(UUID uid, String login) {
        return new TokenPairDto(
            jwtService.generateAccessToken(uid, login),
            jwtService.generateRefreshToken(uid, login)
        );
    }
}
