package com.yahabibi.interfaces.vo;

import java.time.LocalDateTime;

public record UserVO(
    Long id,
    String nickname,
    String avatarUrl,
    String bio,
    String role,
    String roleLabel,
    String district,
    int exp,
    int level,
    int followers,
    int following,
    int likes,
    int manageCount,
    int recommendCount,
    String recent,
    LocalDateTime createdAt
) {
}
