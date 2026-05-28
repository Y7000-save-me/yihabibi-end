package com.yahabibi.domain.restaurant;

import com.yahabibi.common.GeoUtil;
import java.math.BigDecimal;

public record GeoLocation(BigDecimal latitude, BigDecimal longitude) {

    public GeoLocation {
        if (latitude == null || longitude == null) {
            throw new IllegalArgumentException("Geo location coordinates cannot be null");
        }
    }

    public int distanceTo(GeoLocation other) {
        return GeoUtil.distanceMeters(
            latitude.doubleValue(), longitude.doubleValue(),
            other.latitude.doubleValue(), other.longitude.doubleValue()
        );
    }
}
