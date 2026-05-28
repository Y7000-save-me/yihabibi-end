package com.yahabibi.domain.content;

import com.yahabibi.domain.shared.valueobject.AuditStatus;
import java.time.LocalDateTime;
import lombok.Getter;

@Getter
public class Comment {

    private Long id;
    private Long postId;
    private Long authorId;
    private String content;
    private AuditStatus status;
    private LocalDateTime createdAt;

    private Comment() {
    }

    public static Comment create(Long postId, Long authorId, String content) {
        validate(postId, authorId, content);
        Comment comment = new Comment();
        comment.postId = postId;
        comment.authorId = authorId;
        comment.content = content;
        comment.status = AuditStatus.APPROVED;
        comment.createdAt = LocalDateTime.now();
        return comment;
    }

    public static Comment restore(Long id, Long postId, Long authorId, String content, AuditStatus status,
                                  LocalDateTime createdAt) {
        validate(postId, authorId, content);
        Comment comment = new Comment();
        comment.id = id;
        comment.postId = postId;
        comment.authorId = authorId;
        comment.content = content;
        comment.status = status == null ? AuditStatus.APPROVED : status;
        comment.createdAt = createdAt;
        return comment;
    }

    private static void validate(Long postId, Long authorId, String content) {
        if (postId == null || authorId == null) {
            throw new IllegalArgumentException("Post id and author id are required");
        }
        if (content == null || content.length() < 2 || content.length() > 500) {
            throw new IllegalArgumentException("Comment content must be 2 to 500 characters");
        }
    }
}
