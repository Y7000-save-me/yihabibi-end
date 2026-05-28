package com.yahabibi.interfaces.assembler;

import com.yahabibi.domain.restaurant.GeoLocation;
import com.yahabibi.domain.restaurant.Restaurant;
import com.yahabibi.interfaces.vo.RestaurantVO;
import java.math.BigDecimal;

public final class RestaurantAssembler {

    private RestaurantAssembler() {
    }

    public static RestaurantVO toVO(Restaurant restaurant) {
        return toVO(restaurant, null);
    }

    public static RestaurantVO toVO(Restaurant restaurant, GeoLocation userLocation) {
        if (restaurant == null) {
            return null;
        }
        Integer distanceMeters = distanceMeters(restaurant, userLocation);
        return new RestaurantVO(
            restaurant.getId(),
            restaurant.getName(),
            restaurant.getProvince(),
            restaurant.getCity(),
            restaurant.getDistrict(),
            restaurant.getAddress(),
            coordinate(restaurant, true),
            coordinate(restaurant, false),
            restaurant.getAvgPrice(),
            restaurant.getIntro(),
            restaurant.getBusinessStatus(),
            restaurant.getTags(),
            restaurant.getDishes(),
            restaurant.getCover(),
            restaurant.getHotDiscussions(),
            restaurant.getLastActiveAt(),
            restaurant.getCuratorId(),
            restaurant.getConsensus(),
            restaurant.getEvidenceSummary(),
            restaurant.getPhone(),
            restaurant.getCuisineType(),
            restaurant.getHalalConfidence(),
            restaurant.getOpentime(),
            distanceMeters,
            formatDistance(distanceMeters)
        );
    }

    private static BigDecimal coordinate(Restaurant restaurant, boolean latitude) {
        if (restaurant.getLocation() == null) {
            return null;
        }
        return latitude ? restaurant.getLocation().latitude() : restaurant.getLocation().longitude();
    }

    private static Integer distanceMeters(Restaurant restaurant, GeoLocation userLocation) {
        if (userLocation == null || restaurant.getLocation() == null) {
            return null;
        }
        return restaurant.getLocation().distanceTo(userLocation);
    }

    private static String formatDistance(Integer meters) {
        if (meters == null) {
            return null;
        }
        if (meters < 1000) {
            return meters + "m";
        }
        return BigDecimal.valueOf(meters)
            .divide(BigDecimal.valueOf(1000), 1, java.math.RoundingMode.HALF_UP)
            .stripTrailingZeros()
            .toPlainString() + "km";
    }
}
