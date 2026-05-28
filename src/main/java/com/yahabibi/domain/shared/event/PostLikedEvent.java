package com.yahabibi.domain.shared.event;

public class PostLikedEvent extends DomainEvent {

    private final Long postId;
    private final Long userId;
    private final Long postAuthorId;
    private final boolean liked;

    public PostLikedEvent(Long postId, Long userId, Long postAuthorId, boolean liked) {
        this.postId = postId;
        this.userId = userId;
        this.postAuthorId = postAuthorId;
        this.liked = liked;
    }

    public Long getPostId() {
        return postId;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getPostAuthorId() {
        return postAuthorId;
    }

    public boolean isLiked() {
        return liked;
    }
}
