package com.yahabibi.infrastructure.task;

import com.yahabibi.domain.content.PostRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class HotScoreRefreshTask {

    private final PostRepository postRepository;

    @Scheduled(cron = "0 0 * * * ?")
    @Transactional
    public void refreshHotScores() {
        int count = postRepository.findApprovedForHotRefresh(1000).stream()
            .map(post -> {
                post.refreshHotScore();
                return postRepository.update(post);
            })
            .toList()
            .size();
        log.info("Hot score refresh completed, posts={}", count);
    }
}
