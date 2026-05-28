package com.yahabibi.interfaces.vo;

import java.util.List;

public record RestaurantDetailVO(
    RestaurantVO restaurant,
    List<PostVO> posts,
    UserVO curator,
    boolean isFav
) {
}
