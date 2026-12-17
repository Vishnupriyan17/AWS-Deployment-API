package com.moneymanager.api.account;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<AccountEntity, Long> {
    List<AccountEntity> findByUserIdOrderByCreatedAtAsc(Long userId);

    Optional<AccountEntity> findByIdAndUserId(Long id, Long userId);
}
