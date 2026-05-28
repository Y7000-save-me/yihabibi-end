package com.yahabibi.application.dto.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCommentCommand(
    @NotBlank(message = "content is required")
    @Size(max = 500, message = "content cannot exceed 500 characters")
    String content
) {
}
