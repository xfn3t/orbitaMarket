package ru.bauman.orbitamarket.users.service.impl;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bauman.orbitamarket.users.entity.User;
import ru.bauman.orbitamarket.users.entity.UserRole;
import ru.bauman.orbitamarket.users.exception.UserAlreadyExistsException;
import ru.bauman.orbitamarket.users.exception.UserNotFoundException;
import ru.bauman.orbitamarket.users.repository.UserRepository;
import ru.bauman.orbitamarket.users.service.UserService;
import ru.bauman.orbitamarket.users.service.dto.UserDto;
import ru.bauman.orbitamarket.users.service.mapper.UserMapper;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserDto register(String login, String password, String fullName) {
        if (userRepository.existsByLogin(login)) {
            throw new UserAlreadyExistsException("User with login '" + login + "' already exists");
        }
        User user = User.builder()
                .uid(UUID.randomUUID())
                .login(login)
                .password(passwordEncoder.encode(password))
                .fullName(fullName)
                .role(UserRole.USER)
                .build();
        return userMapper.toDto(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto getByUid(UUID uid) {
        User user = userRepository.findById(uid)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + uid));
        return userMapper.toDto(user);
    }
}
