package com.yahabibi.domain.shared.event;

public class PostPublishedEvent extends DomainEvent {

    private final Long postId;
    private final Long restaurantId;
    private final Long authorId;

    public PostPublishedEvent(Long postId, Long restaurantId, Long authorId) {
        this.postId = postId;
        this.restaurantId = restaurantId;
        this.authorId = authorId;
    }

    public Long getPostId() {
        return postId;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public Long getAuthorId() {
        return authorId;
    }
}
