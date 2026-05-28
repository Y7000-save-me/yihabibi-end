package com.yahabibi.interfaces.vo;

public record LocationVO(
    String name,
    String city,
    String district,
    String province,
    String address,
    double latitude,
    double longitude,
    String source,
    String provider
) {
}
