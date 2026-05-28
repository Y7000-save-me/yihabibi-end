package com.yahabibi.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yahabibi.domain.restaurant.Restaurant;
import com.yahabibi.domain.restaurant.RestaurantRepository;
import com.yahabibi.domain.restaurant.GeoLocation;
import com.yahabibi.infrastructure.persistence.converter.RestaurantConverter;
import com.yahabibi.infrastructure.persistence.dataobject.RestaurantDO;
import com.yahabibi.infrastructure.persistence.mapper.RestaurantMapper;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class RestaurantRepositoryImpl implements RestaurantRepository {

    private final RestaurantMapper restaurantMapper;
    private final RestaurantConverter restaurantConverter = new RestaurantConverter();

    @Override
    public Optional<Restaurant> findById(Long id) {
        return Optional.ofNullable(id)
            .map(restaurantMapper::selectById)
            .map(restaurantConverter::toDomain);
    }

    @Override
    public List<Restaurant> findByIds(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return restaurantMapper.selectList(new LambdaQueryWrapper<RestaurantDO>()
                .in(RestaurantDO::getId, ids))
            .stream()
            .map(restaurantConverter::toDomain)
            .toList();
    }

    @Override
    public List<Restaurant> search(String keyword, List<String> filters, String sort, GeoLocation userLocation,
                                   int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 50));
        LambdaQueryWrapper<RestaurantDO> wrapper = approvedSearchWrapper(keyword, filters);
        if ("distance".equalsIgnoreCase(sort) && userLocation != null) {
            int prefetch = Math.max(safeLimit, Math.min(safeLimit * 4, 200));
            return restaurantMapper.selectPage(Page.of(1, prefetch), wrapper)
                .getRecords()
                .stream()
                .map(restaurantConverter::toDomain)
                .sorted(Comparator.comparingInt(restaurant -> distanceMeters(restaurant, userLocation)))
                .limit(safeLimit)
                .toList();
        }

        if ("hot".equalsIgnoreCase(sort)) {
            wrapper.orderByDesc(RestaurantDO::getHotDiscussions)
                .orderByDesc(RestaurantDO::getLastActiveAt)
                .orderByDesc(RestaurantDO::getUpdatedAt);
        } else {
            wrapper.orderByDesc(RestaurantDO::getLastActiveAt)
                .orderByDesc(RestaurantDO::getUpdatedAt)
                .orderByDesc(RestaurantDO::getHotDiscussions);
        }
        return restaurantMapper.selectPage(Page.of(1, safeLimit), wrapper)
            .getRecords()
            .stream()
            .map(restaurantConverter::toDomain)
            .toList();
    }

    @Override
    public List<Restaurant> findPending(int limit) {
        return restaurantMapper.selectPage(Page.of(1, Math.max(1, Math.min(limit, 100))),
                new LambdaQueryWrapper<RestaurantDO>()
                    .eq(RestaurantDO::getStatus, "pending")
                    .orderByAsc(RestaurantDO::getUpdatedAt))
            .getRecords()
            .stream()
            .map(restaurantConverter::toDomain)
            .toList();
    }

    @Override
    public boolean existsByNameAndDistrict(String name, String district) {
        if (name == null || name.isBlank() || district == null || district.isBlank()) {
            return false;
        }
        return restaurantMapper.selectCount(new LambdaQueryWrapper<RestaurantDO>()
            .eq(RestaurantDO::getName, name.trim())
            .eq(RestaurantDO::getDistrict, district.trim())) > 0;
    }

    @Override
    public Restaurant save(Restaurant restaurant) {
        RestaurantDO dataObject = restaurantConverter.toDataObject(Objects.requireNonNull(restaurant));
        restaurantMapper.insert(dataObject);
        return restaurantConverter.toDomain(dataObject);
    }

    @Override
    public Restaurant update(Restaurant restaurant) {
        RestaurantDO dataObject = restaurantConverter.toDataObject(Objects.requireNonNull(restaurant));
        if (dataObject.getId() == null) {
            throw new IllegalArgumentException("Restaurant id is required for update");
        }
        restaurantMapper.updateById(dataObject);
        return restaurantConverter.toDomain(restaurantMapper.selectById(dataObject.getId()));
    }

    private static LambdaQueryWrapper<RestaurantDO> approvedSearchWrapper(String keyword, List<String> filters) {
        LambdaQueryWrapper<RestaurantDO> wrapper = new LambdaQueryWrapper<RestaurantDO>()
            .eq(RestaurantDO::getStatus, "approved");
        if (keyword != null && !keyword.isBlank()) {
            String value = keyword.trim();
            wrapper.and(query -> query.like(RestaurantDO::getName, value)
                .or()
                .like(RestaurantDO::getDistrict, value)
                .or()
                .like(RestaurantDO::getAddress, value)
                .or()
                .like(RestaurantDO::getTags, value)
                .or()
                .like(RestaurantDO::getDishes, value));
        }
        if (filters != null) {
            filters.stream()
                .filter(filter -> filter != null && !filter.isBlank())
                .map(String::trim)
                .forEach(filter -> wrapper.like(RestaurantDO::getTags, filter));
        }
        return wrapper;
    }

    private static int distanceMeters(Restaurant restaurant, GeoLocation userLocation) {
        if (restaurant.getLocation() == null) {
            return Integer.MAX_VALUE;
        }
        return restaurant.getLocation().distanceTo(userLocation);
    }
}
