package com.yahabibi.interfaces.vo;

import com.yahabibi.domain.restaurant.Consensus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record RestaurantVO(
    Long id,
    String name,
    String province,
    String city,
    String district,
    String address,
    BigDecimal latitude,
    BigDecimal longitude,
    int avgPrice,
    String intro,
    String businessStatus,
    List<String> tags,
    List<String> dishes,
    String cover,
    int hotDiscussions,
    LocalDateTime lastActiveAt,
    Long curatorId,
    List<Consensus> consensus,
    String evidenceSummary,
    String phone,
    String cuisineType,
    String halalConfidence,
    String opentime,
    Integer distanceMeters,
    String distance
) {
}
