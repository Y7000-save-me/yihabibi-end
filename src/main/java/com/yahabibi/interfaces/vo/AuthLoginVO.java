package com.yahabibi.interfaces.vo;

public record AuthLoginVO(
    String token,
    Long userId,
    UserVO user
) {
}
