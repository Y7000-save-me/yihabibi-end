package com.yahabibi.domain.favorite;

import java.util.List;
import java.util.Optional;

public interface FavoriteRepository {

    Optional<Favorite> findByUserIdAndRestaurantId(Long userId, Long restaurantId);

    boolean existsByUserIdAndRestaurantId(Long userId, Long restaurantId);

    int countByUserId(Long userId);

    List<Favorite> findByUserId(Long userId, int limit);

    Favorite save(Favorite favorite);

    boolean deleteByUserIdAndRestaurantId(Long userId, Long restaurantId);

    int deleteByUserId(Long userId);
}
