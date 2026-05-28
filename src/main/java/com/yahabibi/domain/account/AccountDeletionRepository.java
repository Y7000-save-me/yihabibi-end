package com.yahabibi.domain.account;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AccountDeletionRepository {

    Optional<AccountDeletion> findPendingByUserId(Long userId);

    List<AccountDeletion> findDuePending(LocalDateTime dueBefore, int limit);

    AccountDeletion save(AccountDeletion deletion);

    AccountDeletion update(AccountDeletion deletion);
}
