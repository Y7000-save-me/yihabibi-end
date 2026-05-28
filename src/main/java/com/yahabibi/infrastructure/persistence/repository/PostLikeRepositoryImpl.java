package com.yahabibi.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yahabibi.domain.content.PostLikeRepository;
import com.yahabibi.infrastructure.persistence.dataobject.PostLikeDO;
import com.yahabibi.infrastructure.persistence.mapper.PostLikeMapper;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class PostLikeRepositoryImpl implements PostLikeRepository {

    private final PostLikeMapper postLikeMapper;

    @Override
    public boolean existsByPostIdAndUserId(Long postId, Long userId) {
        if (postId == null || userId == null) {
            return false;
        }
        return postLikeMapper.selectCount(wrapper(postId, userId)) > 0;
    }

    @Override
    public void save(Long postId, Long userId) {
        PostLikeDO like = new PostLikeDO();
        like.setPostId(postId);
        like.setUserId(userId);
        like.setCreatedAt(LocalDateTime.now());
        postLikeMapper.insert(like);
    }

    @Override
    public boolean deleteByPostIdAndUserId(Long postId, Long userId) {
        if (postId == null || userId == null) {
            return false;
        }
        return postLikeMapper.delete(wrapper(postId, userId)) > 0;
    }

    private static LambdaQueryWrapper<PostLikeDO> wrapper(Long postId, Long userId) {
        return new LambdaQueryWrapper<PostLikeDO>()
            .eq(PostLikeDO::getPostId, postId)
            .eq(PostLikeDO::getUserId, userId);
    }
}
