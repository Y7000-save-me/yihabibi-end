package com.yahabibi.application.dto.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateReportCommand(
    @NotBlank(message = "targetType is required")
    String targetType,

    @NotNull(message = "targetId is required")
    Long targetId,

    @NotBlank(message = "reason is required")
    @Size(max = 100, message = "reason cannot exceed 100 characters")
    String reason,

    @Size(max = 500, message = "note cannot exceed 500 characters")
    String note
) {
}
