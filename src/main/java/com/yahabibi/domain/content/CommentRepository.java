package com.yahabibi.domain.content;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CommentRepository {

    Optional<Comment> findById(Long id);

    List<Comment> findByPostId(Long postId, int limit);

    int countByAuthorSince(Long authorId, LocalDateTime since);

    Comment save(Comment comment);
}
