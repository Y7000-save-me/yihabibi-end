package com.yahabibi.interfaces.vo;

import java.util.List;

public record FeedVO(
    List<PostVO> posts,
    List<UserVO> curators
) {
}
