package ru.bauman.orbitamarket.payments.service.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import ru.bauman.orbitamarket.payments.entity.Account;
import ru.bauman.orbitamarket.payments.service.dto.AccountDto;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AccountMapper {
    AccountDto toDto(Account account);
}
