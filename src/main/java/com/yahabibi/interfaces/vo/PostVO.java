package com.yahabibi.interfaces.vo;

import java.time.LocalDateTime;
import java.util.List;

public record PostVO(
    Long id,
    Long restaurantId,
    Long authorId,
    String type,
    String title,
    String summary,
    List<String> images,
    String cover,
    String coverAlt,
    List<String> tags,
    List<String> dishes,
    int likes,
    int commentCount,
    int hotScore,
    boolean pinned,
    boolean recommended,
    LocalDateTime createdAt,
    RestaurantVO restaurant,
    List<RestaurantVO> comparedRestaurants,
    UserVO author
) {
}
