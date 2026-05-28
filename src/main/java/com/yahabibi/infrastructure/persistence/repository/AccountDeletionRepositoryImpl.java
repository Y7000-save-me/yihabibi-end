package com.yahabibi.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yahabibi.domain.account.AccountDeletion;
import com.yahabibi.domain.account.AccountDeletionRepository;
import com.yahabibi.infrastructure.persistence.converter.AccountDeletionConverter;
import com.yahabibi.infrastructure.persistence.dataobject.AccountDeletionDO;
import com.yahabibi.infrastructure.persistence.mapper.AccountDeletionMapper;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class AccountDeletionRepositoryImpl implements AccountDeletionRepository {

    private final AccountDeletionMapper accountDeletionMapper;
    private final AccountDeletionConverter accountDeletionConverter = new AccountDeletionConverter();

    @Override
    public Optional<AccountDeletion> findPendingByUserId(Long userId) {
        if (userId == null) {
            return Optional.empty();
        }
        AccountDeletionDO dataObject = accountDeletionMapper.selectOne(new LambdaQueryWrapper<AccountDeletionDO>()
            .eq(AccountDeletionDO::getUserId, userId)
            .eq(AccountDeletionDO::getStatus, "pending"));
        return Optional.ofNullable(accountDeletionConverter.toDomain(dataObject));
    }

    @Override
    public List<AccountDeletion> findDuePending(LocalDateTime dueBefore, int limit) {
        if (dueBefore == null) {
            return List.of();
        }
        return accountDeletionMapper.selectPage(Page.of(1, Math.max(1, Math.min(limit, 500))),
                new LambdaQueryWrapper<AccountDeletionDO>()
                    .eq(AccountDeletionDO::getStatus, "pending")
                    .le(AccountDeletionDO::getScheduledDeleteAt, dueBefore)
                    .orderByAsc(AccountDeletionDO::getScheduledDeleteAt))
            .getRecords()
            .stream()
            .map(accountDeletionConverter::toDomain)
            .toList();
    }

    @Override
    public AccountDeletion save(AccountDeletion deletion) {
        AccountDeletionDO dataObject = accountDeletionConverter.toDataObject(Objects.requireNonNull(deletion));
        accountDeletionMapper.insert(dataObject);
        return accountDeletionConverter.toDomain(dataObject);
    }

    @Override
    public AccountDeletion update(AccountDeletion deletion) {
        AccountDeletionDO dataObject = accountDeletionConverter.toDataObject(Objects.requireNonNull(deletion));
        if (dataObject.getId() == null) {
            throw new IllegalArgumentException("Account deletion id is required for update");
        }
        accountDeletionMapper.updateById(dataObject);
        return accountDeletionConverter.toDomain(accountDeletionMapper.selectById(dataObject.getId()));
    }
}
