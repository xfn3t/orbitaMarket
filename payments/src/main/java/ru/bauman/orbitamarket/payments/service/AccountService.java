package ru.bauman.orbitamarket.payments.service;

import ru.bauman.orbitamarket.payments.service.dto.AccountDto;
import ru.bauman.orbitamarket.payments.service.dto.CreateAccountDto;
import ru.bauman.orbitamarket.payments.service.dto.TopUpDto;
import ru.bauman.orbitamarket.payments.service.dto.WithdrawDto;

public interface AccountService {
    AccountDto createAccount(CreateAccountDto createAccountDto); // создание счета

    AccountDto topUp(TopUpDto topUpDto); // пополнение счета

    AccountDto withdraw(WithdrawDto withdrawDto); // снятие с баланса

    AccountDto getBalance(String userUid); // получение счета
}
