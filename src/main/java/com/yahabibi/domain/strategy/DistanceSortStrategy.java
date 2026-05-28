package com.yahabibi.domain.strategy;

import com.yahabibi.domain.restaurant.GeoLocation;
import com.yahabibi.domain.restaurant.Restaurant;
import java.util.Comparator;
import java.util.List;

public class DistanceSortStrategy implements SortStrategy<Restaurant> {

    @Override
    public String name() {
        return "distance";
    }

    @Override
    public List<Restaurant> sort(List<Restaurant> items, Object context) {
        if (!(context instanceof GeoLocation userLocation)) {
            throw new IllegalArgumentException("Distance sort requires a user GeoLocation");
        }
        return items.stream()
            .sorted(Comparator.comparingInt(restaurant -> restaurant.getLocation().distanceTo(userLocation)))
            .toList();
    }
}
