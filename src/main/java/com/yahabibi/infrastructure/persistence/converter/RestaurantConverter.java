package com.yahabibi.infrastructure.persistence.converter;

import com.fasterxml.jackson.core.type.TypeReference;
import com.yahabibi.domain.restaurant.Consensus;
import com.yahabibi.domain.restaurant.GeoLocation;
import com.yahabibi.domain.restaurant.Restaurant;
import com.yahabibi.domain.shared.valueobject.AuditStatus;
import com.yahabibi.infrastructure.persistence.dataobject.RestaurantDO;
import java.math.BigDecimal;
import java.util.List;

public class RestaurantConverter {

    private static final TypeReference<List<String>> STRING_LIST = new TypeReference<>() {
    };
    private static final TypeReference<List<Consensus>> CONSENSUS_LIST = new TypeReference<>() {
    };

    public Restaurant toDomain(RestaurantDO dataObject) {
        if (dataObject == null) {
            return null;
        }
        return Restaurant.restore(
            dataObject.getId(),
            dataObject.getName(),
            dataObject.getProvince(),
            dataObject.getCity(),
            dataObject.getDistrict(),
            dataObject.getAddress(),
            toLocation(dataObject.getLatitude(), dataObject.getLongitude()),
            intValue(dataObject.getAvgPrice()),
            dataObject.getIntro(),
            dataObject.getBusinessStatus(),
            JsonFieldConverter.readList(dataObject.getTags(), STRING_LIST),
            JsonFieldConverter.readList(dataObject.getDishes(), STRING_LIST),
            dataObject.getCover(),
            intValue(dataObject.getHotDiscussions()),
            dataObject.getLastActiveAt(),
            dataObject.getCuratorId(),
            JsonFieldConverter.readList(dataObject.getConsensus(), CONSENSUS_LIST),
            dataObject.getEvidenceSummary(),
            dataObject.getSubmittedBy(),
            AuditStatus.fromValue(dataObject.getStatus()),
            dataObject.getAmapPoiId(),
            dataObject.getPhone(),
            dataObject.getCuisineType(),
            dataObject.getHalalConfidence(),
            dataObject.getOpentime(),
            dataObject.getDataSource(),
            dataObject.getCreatedAt(),
            dataObject.getUpdatedAt()
        );
    }

    public RestaurantDO toDataObject(Restaurant restaurant) {
        if (restaurant == null) {
            return null;
        }
        RestaurantDO dataObject = new RestaurantDO();
        dataObject.setId(restaurant.getId());
        dataObject.setName(restaurant.getName());
        dataObject.setProvince(restaurant.getProvince());
        dataObject.setCity(restaurant.getCity());
        dataObject.setDistrict(restaurant.getDistrict());
        dataObject.setAddress(restaurant.getAddress());
        if (restaurant.getLocation() != null) {
            dataObject.setLatitude(restaurant.getLocation().latitude());
            dataObject.setLongitude(restaurant.getLocation().longitude());
        }
        dataObject.setAvgPrice(restaurant.getAvgPrice());
        dataObject.setIntro(restaurant.getIntro());
        dataObject.setBusinessStatus(restaurant.getBusinessStatus());
        dataObject.setTags(JsonFieldConverter.writeList(restaurant.getTags()));
        dataObject.setDishes(JsonFieldConverter.writeList(restaurant.getDishes()));
        dataObject.setCover(restaurant.getCover());
        dataObject.setHotDiscussions(restaurant.getHotDiscussions());
        dataObject.setLastActiveAt(restaurant.getLastActiveAt());
        dataObject.setCuratorId(restaurant.getCuratorId());
        dataObject.setConsensus(JsonFieldConverter.writeList(restaurant.getConsensus()));
        dataObject.setEvidenceSummary(restaurant.getEvidenceSummary());
        dataObject.setSubmittedBy(restaurant.getSubmittedBy());
        dataObject.setStatus(restaurant.getStatus().value());
        dataObject.setAmapPoiId(restaurant.getAmapPoiId());
        dataObject.setPhone(restaurant.getPhone());
        dataObject.setCuisineType(restaurant.getCuisineType());
        dataObject.setHalalConfidence(restaurant.getHalalConfidence());
        dataObject.setOpentime(restaurant.getOpentime());
        dataObject.setDataSource(restaurant.getDataSource());
        dataObject.setCreatedAt(restaurant.getCreatedAt());
        dataObject.setUpdatedAt(restaurant.getUpdatedAt());
        return dataObject;
    }

    private static GeoLocation toLocation(BigDecimal latitude, BigDecimal longitude) {
        if (latitude == null || longitude == null) {
            return null;
        }
        return new GeoLocation(latitude, longitude);
    }

    private static int intValue(Integer value) {
        return value == null ? 0 : value;
    }
}
