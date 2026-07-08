package ru.bauman.orbitamarket.payments.service.impl;

import java.math.BigDecimal;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bauman.orbitamarket.payments.entity.Account;
import ru.bauman.orbitamarket.payments.exception.AccountAlreadyExistsException;
import ru.bauman.orbitamarket.payments.exception.AccountNotFoundException;
import ru.bauman.orbitamarket.payments.exception.InsufficientFundsException;
import ru.bauman.orbitamarket.payments.exception.InvalidAmountException;
import ru.bauman.orbitamarket.payments.exception.MissingUserIdException;
import ru.bauman.orbitamarket.payments.repository.AccountRepository;
import ru.bauman.orbitamarket.payments.service.AccountService;
import ru.bauman.orbitamarket.payments.service.dto.AccountDto;
import ru.bauman.orbitamarket.payments.service.dto.CreateAccountDto;
import ru.bauman.orbitamarket.payments.service.dto.TopUpDto;
import ru.bauman.orbitamarket.payments.service.dto.WithdrawDto;
import ru.bauman.orbitamarket.payments.service.mapper.AccountMapper;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;

    @Override
    @Transactional
    public AccountDto createAccount(CreateAccountDto dto) {
        UUID uid = parseUid(dto.userUid());
        if (accountRepository.existsByUid(uid)) {
            throw new AccountAlreadyExistsException("Account already exists for user: " + uid);
        }

        Account account = Account.builder()
            .uid(uid)
            .balance(BigDecimal.ZERO)
            .currency("GEOCREDITS")
            .build();

        return accountMapper.toDto(accountRepository.save(account));
    }

    @Override
    @Transactional
    public AccountDto topUp(TopUpDto dto) {
        if (dto.amount().compareTo(BigDecimal.ONE) < 0) {
            throw new InvalidAmountException("Top-up amount must be at least 1. Provided: " + dto.amount());
        }

        UUID uid = parseUid(dto.userUid());
        Account account = accountRepository
            .findByUid(uid)
            .orElseThrow(() -> new AccountNotFoundException("Account not found for user: " + uid));

        account.setBalance(account.getBalance().add(dto.amount()));
        return accountMapper.toDto(accountRepository.save(account));
    }

    @Override
    @Transactional
    @Retryable(
        retryFor = OptimisticLockingFailureException.class,
        backoff = @Backoff(delay = 50)
    )
    public AccountDto withdraw(WithdrawDto dto) {
        if (dto.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Withdraw amount must be greater than 0. Provided: " + dto.amount());
        }

        UUID uid = parseUid(dto.userUid());
        Account account = accountRepository
            .findByUid(uid)
            .orElseThrow(() ->
                    new AccountNotFoundException("Account not found for user: " + uid)
            );

        if (account.getBalance().compareTo(dto.amount()) < 0) {
            throw new InsufficientFundsException(
                "Insufficient funds. Balance: " + account.getBalance() + ", requested: " + dto.amount()
            );
        }

        account.setBalance(account.getBalance().subtract(dto.amount()));
        return accountMapper.toDto(accountRepository.save(account));
    }

    @Override
    @Transactional(readOnly = true)
    public AccountDto getBalance(String userUid) {
        UUID uid = parseUid(userUid);
        Account account = accountRepository
            .findByUid(uid)
            .orElseThrow(() -> new AccountNotFoundException("Account not found for user: " + uid));

        return accountMapper.toDto(account);
    }

    private UUID parseUid(String userUid) {
        if (userUid == null || userUid.isBlank()) {
            throw new MissingUserIdException("X-User-Uid header is required");
        }
        try {
            return UUID.fromString(userUid);
        } catch (IllegalArgumentException e) {
            throw new MissingUserIdException("Invalid X-User-Uid format: " + userUid);
        }
    }
}
