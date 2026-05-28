package com.yahabibi.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yahabibi.domain.favorite.Favorite;
import com.yahabibi.domain.favorite.FavoriteRepository;
import com.yahabibi.infrastructure.persistence.converter.FavoriteConverter;
import com.yahabibi.infrastructure.persistence.dataobject.FavoriteDO;
import com.yahabibi.infrastructure.persistence.mapper.FavoriteMapper;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class FavoriteRepositoryImpl implements FavoriteRepository {

    private final FavoriteMapper favoriteMapper;
    private final FavoriteConverter favoriteConverter = new FavoriteConverter();

    @Override
    public Optional<Favorite> findByUserIdAndRestaurantId(Long userId, Long restaurantId) {
        if (userId == null || restaurantId == null) {
            return Optional.empty();
        }
        FavoriteDO dataObject = favoriteMapper.selectOne(wrapper(userId, restaurantId));
        return Optional.ofNullable(favoriteConverter.toDomain(dataObject));
    }

    @Override
    public boolean existsByUserIdAndRestaurantId(Long userId, Long restaurantId) {
        if (userId == null || restaurantId == null) {
            return false;
        }
        return favoriteMapper.selectCount(wrapper(userId, restaurantId)) > 0;
    }

    @Override
    public int countByUserId(Long userId) {
        if (userId == null) {
            return 0;
        }
        Long count = favoriteMapper.selectCount(new LambdaQueryWrapper<FavoriteDO>()
            .eq(FavoriteDO::getUserId, userId));
        return count == null ? 0 : Math.toIntExact(count);
    }

    @Override
    public List<Favorite> findByUserId(Long userId, int limit) {
        if (userId == null) {
            return List.of();
        }
        int safeLimit = Math.max(1, Math.min(limit, 100));
        return favoriteMapper.selectList(new LambdaQueryWrapper<FavoriteDO>()
                .eq(FavoriteDO::getUserId, userId)
                .orderByDesc(FavoriteDO::getCreatedAt)
                .last("LIMIT " + safeLimit))
            .stream()
            .map(favoriteConverter::toDomain)
            .toList();
    }

    @Override
    public Favorite save(Favorite favorite) {
        FavoriteDO dataObject = favoriteConverter.toDataObject(Objects.requireNonNull(favorite));
        favoriteMapper.insert(dataObject);
        return favoriteConverter.toDomain(dataObject);
    }

    @Override
    public boolean deleteByUserIdAndRestaurantId(Long userId, Long restaurantId) {
        if (userId == null || restaurantId == null) {
            return false;
        }
        return favoriteMapper.delete(wrapper(userId, restaurantId)) > 0;
    }

    @Override
    public int deleteByUserId(Long userId) {
        if (userId == null) {
            return 0;
        }
        return favoriteMapper.delete(new LambdaQueryWrapper<FavoriteDO>()
            .eq(FavoriteDO::getUserId, userId));
    }

    private static LambdaQueryWrapper<FavoriteDO> wrapper(Long userId, Long restaurantId) {
        return new LambdaQueryWrapper<FavoriteDO>()
            .eq(FavoriteDO::getUserId, userId)
            .eq(FavoriteDO::getRestaurantId, restaurantId);
    }
}
