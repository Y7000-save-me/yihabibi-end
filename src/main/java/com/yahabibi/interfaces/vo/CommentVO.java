package com.yahabibi.interfaces.vo;

import java.time.LocalDateTime;

public record CommentVO(
    Long id,
    Long postId,
    Long authorId,
    String content,
    LocalDateTime createdAt,
    UserVO author
) {
}
