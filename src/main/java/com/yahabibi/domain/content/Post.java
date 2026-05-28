package com.yahabibi.domain.content;

import com.yahabibi.domain.shared.valueobject.AuditStatus;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.Getter;

@Getter
public class Post {

    private Long id;
    private Long restaurantId;
    private List<Long> relatedRestaurantIds;
    private Long authorId;
    private String type;
    private String title;
    private String summary;
    private List<String> images;
    private String cover;
    private String coverAlt;
    private List<String> tags;
    private List<String> dishes;
    private int likes;
    private int commentCount;
    private int hotScore;
    private boolean pinned;
    private boolean recommended;
    private AuditStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Post() {
    }

    public static Post create(Long restaurantId, Long authorId, String type, String title, String summary,
                              List<String> images, List<String> tags, List<String> dishes) {
        validate(restaurantId, authorId, title, summary, images);
        Post post = new Post();
        post.restaurantId = restaurantId;
        post.relatedRestaurantIds = List.of();
        post.authorId = authorId;
        post.type = valueOrDefault(type, "review");
        post.title = title;
        post.summary = summary;
        post.images = immutableList(images);
        post.cover = post.images.isEmpty() ? "" : post.images.get(0);
        post.coverAlt = post.images.size() > 1 ? post.images.get(1) : "";
        post.tags = immutableList(tags);
        post.dishes = immutableList(dishes);
        post.likes = 0;
        post.commentCount = 0;
        post.hotScore = 0;
        post.pinned = false;
        post.recommended = false;
        post.status = AuditStatus.APPROVED;
        post.createdAt = LocalDateTime.now();
        post.updatedAt = post.createdAt;
        return post;
    }

    public static Post restore(Long id, Long restaurantId, List<Long> relatedRestaurantIds, Long authorId,
                               String type, String title, String summary, List<String> images, String cover,
                               String coverAlt, List<String> tags, List<String> dishes, int likes,
                               int commentCount, int hotScore, boolean pinned, boolean recommended,
                               AuditStatus status, LocalDateTime createdAt, LocalDateTime updatedAt) {
        validate(restaurantId, authorId, title, summary, images);
        Post post = new Post();
        post.id = id;
        post.restaurantId = restaurantId;
        post.relatedRestaurantIds = relatedRestaurantIds == null ? List.of() : List.copyOf(relatedRestaurantIds);
        post.authorId = authorId;
        post.type = valueOrDefault(type, "review");
        post.title = title;
        post.summary = summary;
        post.images = immutableList(images);
        post.cover = valueOrEmpty(cover);
        post.coverAlt = valueOrEmpty(coverAlt);
        post.tags = immutableList(tags);
        post.dishes = immutableList(dishes);
        post.likes = Math.max(0, likes);
        post.commentCount = Math.max(0, commentCount);
        post.hotScore = Math.max(0, hotScore);
        post.pinned = pinned;
        post.recommended = recommended;
        post.status = status == null ? AuditStatus.APPROVED : status;
        post.createdAt = createdAt;
        post.updatedAt = updatedAt;
        return post;
    }

    public void receiveLike() {
        this.likes++;
        this.updatedAt = LocalDateTime.now();
    }

    public void removeLike() {
        if (this.likes > 0) {
            this.likes--;
            this.updatedAt = LocalDateTime.now();
        }
    }

    public void addComment() {
        this.commentCount++;
        this.updatedAt = LocalDateTime.now();
    }

    public void refreshHotScore() {
        LocalDateTime baseTime = createdAt == null ? LocalDateTime.now() : createdAt;
        long hoursAge = ChronoUnit.HOURS.between(baseTime, LocalDateTime.now());
        this.hotScore = Math.max(0, likes * 2 + commentCount * 3 - (int) (hoursAge / 6));
        this.updatedAt = LocalDateTime.now();
    }

    public void reject() {
        this.status = AuditStatus.REJECTED;
        this.updatedAt = LocalDateTime.now();
    }

    private static void validate(Long restaurantId, Long authorId, String title, String summary, List<String> images) {
        if (restaurantId == null || authorId == null) {
            throw new IllegalArgumentException("Restaurant id and author id are required");
        }
        if (title == null || title.isBlank() || title.length() > 60) {
            throw new IllegalArgumentException("Post title must be 1 to 60 characters");
        }
        if (summary == null || summary.isBlank() || summary.length() > 1000) {
            throw new IllegalArgumentException("Post summary must be 1 to 1000 characters");
        }
        if (images != null && images.size() > 3) {
            throw new IllegalArgumentException("Post images cannot exceed 3");
        }
    }

    private static List<String> immutableList(List<String> values) {
        return values == null ? List.of() : List.copyOf(values);
    }

    private static String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }

    private static String valueOrDefault(String value, String defaultValue) {
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
