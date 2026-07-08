package ru.bauman.orbitamarket.payments.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.bauman.orbitamarket.payments.controller.mapper.AccountControllerMapper;
import ru.bauman.orbitamarket.payments.controller.request.TopUpRequest;
import ru.bauman.orbitamarket.payments.controller.request.WithdrawRequest;
import ru.bauman.orbitamarket.payments.controller.response.AccountResponse;
import ru.bauman.orbitamarket.payments.service.AccountService;
import ru.bauman.orbitamarket.payments.service.dto.CreateAccountDto;
import ru.bauman.orbitamarket.payments.service.dto.TopUpDto;
import ru.bauman.orbitamarket.payments.service.dto.WithdrawDto;

@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;
    private final AccountControllerMapper controllerMapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse createAccount(
        @RequestHeader("X-User-Uid") String userUid
    ) {
        return controllerMapper.toResponse(
            accountService.createAccount(new CreateAccountDto(userUid))
        );
    }

    @PostMapping("/top-up")
    public AccountResponse topUp(
        @RequestHeader("X-User-Uid") String userUid,
        @Valid @RequestBody TopUpRequest request
    ) {
        return controllerMapper.toResponse(
            accountService.topUp(new TopUpDto(userUid, request.amount()))
        );
    }

    @PostMapping("/withdraw")
    public AccountResponse withdraw(
        @RequestHeader("X-User-Uid") String userUid,
        @Valid @RequestBody WithdrawRequest request
    ) {
        return controllerMapper.toResponse(
            accountService.withdraw(new WithdrawDto(userUid, request.amount()))
        );
    }

    @GetMapping("/balance")
    public AccountResponse getBalance(
        @RequestHeader("X-User-Uid") String userUid
    ) {
        return controllerMapper.toResponse(accountService.getBalance(userUid));
    }
}
