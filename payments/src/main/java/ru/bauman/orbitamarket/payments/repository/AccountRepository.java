package ru.bauman.orbitamarket.payments.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.bauman.orbitamarket.payments.entity.Account;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AccountRepository extends JpaRepository<Account, UUID> {
    Optional<Account> findByUid(UUID uid);
    boolean existsByUid(UUID uid);
}
