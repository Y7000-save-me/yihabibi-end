package com.yahabibi.interfaces.vo;

import java.util.List;

public record RestaurantSearchVO(
    List<RestaurantVO> restaurants
) {
}
