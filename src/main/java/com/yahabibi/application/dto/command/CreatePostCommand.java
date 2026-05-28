package com.yahabibi.application.dto.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CreatePostCommand(
    @NotNull(message = "restaurantId is required")
    Long restaurantId,

    @Size(max = 20, message = "type cannot exceed 20 characters")
    String type,

    @NotBlank(message = "title is required")
    @Size(max = 60, message = "title cannot exceed 60 characters")
    String title,

    @NotBlank(message = "summary is required")
    @Size(max = 1000, message = "summary cannot exceed 1000 characters")
    String summary,

    @Size(max = 3, message = "images cannot exceed 3")
    List<@Size(max = 500, message = "image url cannot exceed 500 characters") String> images,

    List<@Size(max = 30, message = "tag cannot exceed 30 characters") String> tags,

    List<@Size(max = 30, message = "dish cannot exceed 30 characters") String> dishes
) {
}
