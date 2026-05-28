package com.yahabibi.interfaces.vo;

import java.util.List;

public record PostDetailVO(
    PostVO post,
    List<CommentVO> comments
) {
}
