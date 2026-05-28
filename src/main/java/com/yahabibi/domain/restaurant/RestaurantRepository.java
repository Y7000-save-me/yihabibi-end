package com.yahabibi.domain.restaurant;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RestaurantRepository {

    Optional<Restaurant> findById(Long id);

    List<Restaurant> findByIds(Collection<Long> ids);

    List<Restaurant> search(String keyword, List<String> filters, String sort, GeoLocation userLocation, int limit);

    List<Restaurant> findPending(int limit);

    boolean existsByNameAndDistrict(String name, String district);

    Restaurant save(Restaurant restaurant);

    Restaurant update(Restaurant restaurant);
}
