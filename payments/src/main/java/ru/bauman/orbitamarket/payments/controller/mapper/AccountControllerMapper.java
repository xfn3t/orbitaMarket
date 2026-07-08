package ru.bauman.orbitamarket.payments.controller.mapper;

import org.springframework.stereotype.Component;
import ru.bauman.orbitamarket.payments.controller.response.AccountResponse;
import ru.bauman.orbitamarket.payments.service.dto.AccountDto;

@Component
public class AccountControllerMapper {
    public AccountResponse toResponse(AccountDto dto) {
        return new AccountResponse(dto.uid(), dto.balance(), dto.currency());
    }
}
