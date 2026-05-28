package com.yahabibi.infrastructure.task;

import com.yahabibi.domain.account.AccountDeletionRepository;
import com.yahabibi.domain.content.PostRepository;
import com.yahabibi.domain.favorite.FavoriteRepository;
import com.yahabibi.domain.user.UserRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class AccountCleanupTask {

    private final AccountDeletionRepository accountDeletionRepository;
    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final FavoriteRepository favoriteRepository;

    @Scheduled(cron = "0 0 3 * * ?")
    @Transactional
    public void cleanExpiredAccounts() {
        int count = 0;
        for (var deletion : accountDeletionRepository.findDuePending(LocalDateTime.now(), 500)) {
            Long userId = deletion.getUserId();
            postRepository.findByAuthorId(userId, 500).forEach(post -> {
                post.reject();
                postRepository.update(post);
            });
            favoriteRepository.deleteByUserId(userId);
            userRepository.deleteById(userId);
            deletion.execute();
            accountDeletionRepository.update(deletion);
            count++;
        }
        log.info("Account cleanup completed, users={}", count);
    }
}
