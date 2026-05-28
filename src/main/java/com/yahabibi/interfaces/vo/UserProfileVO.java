package com.yahabibi.interfaces.vo;

import java.util.List;

public record UserProfileVO(
    UserVO user,
    List<PostVO> posts,
    int favoritesCount,
    boolean isMe
) {
}
