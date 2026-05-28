package com.yahabibi.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yahabibi.domain.content.Comment;
import com.yahabibi.domain.content.CommentRepository;
import com.yahabibi.infrastructure.persistence.converter.PostConverter;
import com.yahabibi.infrastructure.persistence.dataobject.PostCommentDO;
import com.yahabibi.infrastructure.persistence.mapper.PostCommentMapper;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class CommentRepositoryImpl implements CommentRepository {

    private final PostCommentMapper postCommentMapper;
    private final PostConverter postConverter = new PostConverter();

    @Override
    public Optional<Comment> findById(Long id) {
        return Optional.ofNullable(id)
            .map(postCommentMapper::selectById)
            .map(postConverter::toDomain);
    }

    @Override
    public List<Comment> findByPostId(Long postId, int limit) {
        if (postId == null) {
            return List.of();
        }
        int safeLimit = Math.max(1, Math.min(limit, 100));
        return postCommentMapper.selectList(new LambdaQueryWrapper<PostCommentDO>()
                .eq(PostCommentDO::getPostId, postId)
                .eq(PostCommentDO::getStatus, "approved")
                .orderByAsc(PostCommentDO::getCreatedAt)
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
        Long count = postCommentMapper.selectCount(new LambdaQueryWrapper<PostCommentDO>()
            .eq(PostCommentDO::getAuthorId, authorId)
            .ge(PostCommentDO::getCreatedAt, since));
        return count == null ? 0 : Math.toIntExact(count);
    }

    @Override
    public Comment save(Comment comment) {
        PostCommentDO dataObject = postConverter.toDataObject(Objects.requireNonNull(comment));
        postCommentMapper.insert(dataObject);
        return postConverter.toDomain(dataObject);
    }
}
