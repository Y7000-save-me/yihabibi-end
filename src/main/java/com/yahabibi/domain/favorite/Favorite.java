package com.yahabibi.domain.favorite;

import java.time.LocalDateTime;
import lombok.Getter;

@Getter
public class Favorite {

    private Long id;
    private Long userId;
    private Long restaurantId;
    private LocalDateTime createdAt;

    private Favorite() {
    }

    public static Favorite create(Long userId, Long restaurantId) {
        validate(userId, restaurantId);
        Favorite favorite = new Favorite();
        favorite.userId = userId;
        favorite.restaurantId = restaurantId;
        favorite.createdAt = LocalDateTime.now();
        return favorite;
    }

    public static Favorite restore(Long id, Long userId, Long restaurantId, LocalDateTime createdAt) {
        validate(userId, restaurantId);
        Favorite favorite = new Favorite();
        favorite.id = id;
        favorite.userId = userId;
        favorite.restaurantId = restaurantId;
        favorite.createdAt = createdAt;
        return favorite;
    }

    private static void validate(Long userId, Long restaurantId) {
        if (userId == null || restaurantId == null) {
            throw new IllegalArgumentException("User id and restaurant id are required");
        }
    }
}
