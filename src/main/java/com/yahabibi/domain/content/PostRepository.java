package com.yahabibi.domain.content;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PostRepository {

    Optional<Post> findById(Long id);

    List<Post> findFeed(String sort, int limit, int skip);

    List<Post> findByRestaurantId(Long restaurantId, String sort, int limit);

    List<Post> findByAuthorId(Long authorId, int limit);

    List<Post> findApprovedForHotRefresh(int limit);

    int countByAuthorSince(Long authorId, LocalDateTime since);

    Post save(Post post);

    Post update(Post post);
}
