package com.yahabibi.infrastructure.persistence.repository;

import com.yahabibi.domain.content.Post;
import com.yahabibi.domain.content.PostRepository;
import com.yahabibi.infrastructure.persistence.converter.PostConverter;
import com.yahabibi.infrastructure.persistence.dataobject.PostDO;
import com.yahabibi.infrastructure.persistence.mapper.PostMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class PostRepositoryImpl implements PostRepository {

    private final PostMapper postMapper;
    private final PostConverter postConverter = new PostConverter();

    @Override
    public Optional<Post> findById(Long id) {
        return Optional.ofNullable(id)
            .map(postMapper::selectById)
            .map(postConverter::toDomain);
    }

    @Override
    public List<Post> findFeed(String sort, int limit, int skip) {
        int safeLimit = Math.max(1, Math.min(limit, 50));
        int safeSkip = Math.max(0, skip);
        LambdaQueryWrapper<PostDO> wrapper = approvedWrapper();
        applyFeedSort(wrapper, sort);
        wrapper.last("LIMIT " + safeLimit + " OFFSET " + safeSkip);
        return postMapper.selectList(wrapper).stream()
            .map(postConverter::toDomain)
            .toList();
    }

    @Override
    public List<Post> findByRestaurantId(Long restaurantId, String sort, int limit) {
        if (restaurantId == null) {
            return List.of();
        }
        int safeLimit = Math.max(1, Math.min(limit, 30));
        LambdaQueryWrapper<PostDO> wrapper = approvedWrapper()
            .eq(PostDO::getRestaurantId, restaurantId);
        if ("update".equalsIgnoreCase(sort) || "dish".equalsIgnoreCase(sort)) {
            wrapper.eq(PostDO::getType, sort.toLowerCase());
        }
        if ("hot".equalsIgnoreCase(sort)) {
            wrapper.orderByDesc(PostDO::getHotScore)
                .orderByDesc(PostDO::getLikes)
                .orderByDesc(PostDO::getCreatedAt);
        } else {
            wrapper.orderByDesc(PostDO::getCreatedAt);
        }
        wrapper.last("LIMIT " + safeLimit);
        return postMapper.selectList(wrapper).stream()
            .map(postConverter::toDomain)
            .toList();
    }

    @Override
    public List<Post> findByAuthorId(Long authorId, int limit) {
        if (authorId == null) {
            return List.of();
        }
        int safeLimit = Math.max(1, Math.min(limit, 30));
        return postMapper.selectList(approvedWrapper()
                .eq(PostDO::getAuthorId, authorId)
                .orderByDesc(PostDO::getCreatedAt)
                .last("LIMIT " + safeLimit))
            .stream()
            .map(postConverter::toDomain)
            .toList();
    }

    @Override
    public List<Post> findApprovedForHotRefresh(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 1000));
        return postMapper.selectList(approvedWrapper()
                .orderByAsc(PostDO::getUpdatedAt)
                .last("LIMIT " + safeLimit))
            .stream()
            .map(postConverter::toDomain)
            .toList();
    }

    @Override
    public int countByAuthorSince(Long authorId, LocalDateTime since) {
        if (authorId == null || since == null) {
            return 0;
        }
        Long count = postMapper.selectCount(new LambdaQueryWrapper<PostDO>()
            .eq(PostDO::getAuthorId, authorId)
            .ge(PostDO::getCreatedAt, since));
        return count == null ? 0 : Math.toIntExact(count);
    }

    @Override
    public Post save(Post post) {
        PostDO dataObject = postConverter.toDataObject(Objects.requireNonNull(post));
        postMapper.insert(dataObject);
        return postConverter.toDomain(dataObject);
    }

    @Override
    public Post update(Post post) {
        PostDO dataObject = postConverter.toDataObject(Objects.requireNonNull(post));
        if (dataObject.getId() == null) {
            throw new IllegalArgumentException("Post id is required for update");
        }
        postMapper.updateById(dataObject);
        return postConverter.toDomain(postMapper.selectById(dataObject.getId()));
    }

    private static LambdaQueryWrapper<PostDO> approvedWrapper() {
        return new LambdaQueryWrapper<PostDO>()
            .eq(PostDO::getStatus, "approved");
    }

    private static void applyFeedSort(LambdaQueryWrapper<PostDO> wrapper, String sort) {
        wrapper.orderByDesc(PostDO::getPinned);
        if ("latest".equalsIgnoreCase(sort)) {
            wrapper.orderByDesc(PostDO::getCreatedAt);
            return;
        }
        wrapper.orderByDesc(PostDO::getHotScore)
            .orderByDesc(PostDO::getLikes)
            .orderByDesc(PostDO::getCreatedAt);
    }
}
