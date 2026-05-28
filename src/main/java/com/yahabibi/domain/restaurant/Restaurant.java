package com.yahabibi.domain.restaurant;

import com.yahabibi.domain.shared.valueobject.AuditStatus;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Getter;

@Getter
public class Restaurant {

    private Long id;
    private String name;
    private String province;
    private String city;
    private String district;
    private String address;
    private GeoLocation location;
    private int avgPrice;
    private String intro;
    private String businessStatus;
    private List<String> tags;
    private List<String> dishes;
    private String cover;
    private int hotDiscussions;
    private LocalDateTime lastActiveAt;
    private Long curatorId;
    private List<Consensus> consensus;
    private String evidenceSummary;
    private Long submittedBy;
    private AuditStatus status;
    private String amapPoiId;
    private String phone;
    private String cuisineType;
    private String halalConfidence;
    private String opentime;
    private String dataSource;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Restaurant() {
    }

    public static Restaurant create(String name, String province, String city, String district, String address,
                                    GeoLocation location, Long submittedBy) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Restaurant name cannot be blank");
        }
        Restaurant restaurant = new Restaurant();
        restaurant.name = name;
        restaurant.province = valueOrEmpty(province);
        restaurant.city = valueOrEmpty(city);
        restaurant.district = valueOrEmpty(district);
        restaurant.address = valueOrEmpty(address);
        restaurant.location = location;
        restaurant.avgPrice = 0;
        restaurant.intro = "";
        restaurant.businessStatus = "营业中";
        restaurant.tags = List.of();
        restaurant.dishes = List.of();
        restaurant.cover = "";
        restaurant.hotDiscussions = 0;
        restaurant.curatorId = null;
        restaurant.consensus = List.of();
        restaurant.evidenceSummary = "";
        restaurant.submittedBy = submittedBy;
        restaurant.status = AuditStatus.PENDING;
        restaurant.phone = "";
        restaurant.cuisineType = "";
        restaurant.halalConfidence = "";
        restaurant.opentime = "";
        restaurant.dataSource = "ugc";
        restaurant.createdAt = LocalDateTime.now();
        restaurant.updatedAt = restaurant.createdAt;
        return restaurant;
    }

    public static Restaurant restore(Long id, String name, String province, String city, String district,
                                     String address, GeoLocation location, int avgPrice, String intro,
                                     String businessStatus, List<String> tags, List<String> dishes, String cover,
                                     int hotDiscussions, LocalDateTime lastActiveAt, Long curatorId,
                                     List<Consensus> consensus, String evidenceSummary, Long submittedBy,
                                     AuditStatus status, String amapPoiId, String phone, String cuisineType,
                                     String halalConfidence, String opentime, String dataSource,
                                     LocalDateTime createdAt, LocalDateTime updatedAt) {
        Restaurant restaurant = new Restaurant();
        restaurant.id = id;
        restaurant.name = valueOrEmpty(name);
        restaurant.province = valueOrEmpty(province);
        restaurant.city = valueOrEmpty(city);
        restaurant.district = valueOrEmpty(district);
        restaurant.address = valueOrEmpty(address);
        restaurant.location = location;
        restaurant.avgPrice = Math.max(0, avgPrice);
        restaurant.intro = valueOrEmpty(intro);
        restaurant.businessStatus = valueOrDefault(businessStatus, "营业中");
        restaurant.tags = immutableList(tags);
        restaurant.dishes = immutableList(dishes);
        restaurant.cover = valueOrEmpty(cover);
        restaurant.hotDiscussions = Math.max(0, hotDiscussions);
        restaurant.lastActiveAt = lastActiveAt;
        restaurant.curatorId = curatorId;
        restaurant.consensus = consensus == null ? List.of() : List.copyOf(consensus);
        restaurant.evidenceSummary = valueOrEmpty(evidenceSummary);
        restaurant.submittedBy = submittedBy;
        restaurant.status = status == null ? AuditStatus.PENDING : status;
        restaurant.amapPoiId = amapPoiId;
        restaurant.phone = valueOrEmpty(phone);
        restaurant.cuisineType = valueOrEmpty(cuisineType);
        restaurant.halalConfidence = valueOrEmpty(halalConfidence);
        restaurant.opentime = valueOrEmpty(opentime);
        restaurant.dataSource = valueOrDefault(dataSource, "ugc");
        restaurant.createdAt = createdAt;
        restaurant.updatedAt = updatedAt;
        return restaurant;
    }

    public void incrementHotDiscussions() {
        this.hotDiscussions++;
        this.lastActiveAt = LocalDateTime.now();
        this.updatedAt = this.lastActiveAt;
    }

    public void approve() {
        ensurePendingReview();
        this.status = AuditStatus.APPROVED;
        this.updatedAt = LocalDateTime.now();
    }

    public void reject() {
        ensurePendingReview();
        this.status = AuditStatus.REJECTED;
        this.updatedAt = LocalDateTime.now();
    }

    public void updateConsensus(List<Consensus> newConsensus) {
        this.consensus = newConsensus == null ? List.of() : List.copyOf(newConsensus);
        this.updatedAt = LocalDateTime.now();
    }

    public void updateReviewInfo(List<String> tags, List<String> dishes, String intro) {
        if (tags != null) {
            this.tags = List.copyOf(tags);
        }
        if (dishes != null) {
            this.dishes = List.copyOf(dishes);
        }
        if (intro != null) {
            this.intro = intro;
        }
        this.updatedAt = LocalDateTime.now();
    }

    public void updateApplicationInfo(int avgPrice, String intro) {
        this.avgPrice = Math.max(0, avgPrice);
        if (intro != null) {
            this.intro = intro;
        }
        this.updatedAt = LocalDateTime.now();
    }

    private void ensurePendingReview() {
        if (this.status != AuditStatus.PENDING) {
            throw new IllegalStateException("Only pending restaurants can be reviewed");
        }
    }

    private static List<String> immutableList(List<String> values) {
        return values == null ? List.of() : List.copyOf(values);
    }

    private static String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }

    private static String valueOrDefault(String value, String defaultValue) {
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
