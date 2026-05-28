package com.yahabibi.application.dto.command;

import jakarta.validation.constraints.Size;

public record UpdateUserProfileCommand(
    @Size(min = 1, max = 30, message = "nickname must be 1 to 30 characters")
    String nickname,

    @Size(max = 500, message = "avatarUrl cannot exceed 500 characters")
    String avatarUrl,

    @Size(max = 200, message = "bio cannot exceed 200 characters")
    String bio,

    @Size(max = 50, message = "district cannot exceed 50 characters")
    String district
) {
}
