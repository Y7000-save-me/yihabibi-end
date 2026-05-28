package com.yahabibi.domain.shared.event;

public class CommentCreatedEvent extends DomainEvent {

    private final Long commentId;
    private final Long postId;
    private final Long authorId;

    public CommentCreatedEvent(Long commentId, Long postId, Long authorId) {
        this.commentId = commentId;
        this.postId = postId;
        this.authorId = authorId;
    }

    public Long getCommentId() {
        return commentId;
    }

    public Long getPostId() {
        return postId;
    }

    public Long getAuthorId() {
        return authorId;
    }
}
