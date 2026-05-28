package com.yahabibi.domain.content;

public interface PostLikeRepository {

    boolean existsByPostIdAndUserId(Long postId, Long userId);

    void save(Long postId, Long userId);

    boolean deleteByPostIdAndUserId(Long postId, Long userId);
}
