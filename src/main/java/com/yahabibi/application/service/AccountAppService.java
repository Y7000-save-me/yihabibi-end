package com.yahabibi.application.service;

import com.yahabibi.common.BizException;
import com.yahabibi.common.ErrorCode;
import com.yahabibi.domain.account.AccountDeletion;
import com.yahabibi.domain.account.AccountDeletionRepository;
import com.yahabibi.domain.user.User;
import com.yahabibi.domain.user.UserRepository;
import com.yahabibi.infrastructure.auth.UserContext;
import com.yahabibi.interfaces.vo.AccountDeleteVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AccountAppService {

    private final AccountDeletionRepository accountDeletionRepository;
    private final UserRepository userRepository;

    @Transactional
    public AccountDeleteVO requestDeletion() {
        Long userId = UserContext.require();
        return accountDeletionRepository.findPendingByUserId(userId)
            .map(deletion -> new AccountDeleteVO(deletion.getScheduledDeleteAt(), true))
            .orElseGet(() -> createDeletion(userId));
    }

    private AccountDeleteVO createDeletion(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND, "User not found"));
        AccountDeletion deletion = accountDeletionRepository.save(AccountDeletion.request(userId));
        user.requestDeletion();
        userRepository.update(user);
        return new AccountDeleteVO(deletion.getScheduledDeleteAt(), false);
    }
}
