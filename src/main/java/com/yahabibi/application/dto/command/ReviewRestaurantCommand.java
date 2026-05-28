package com.yahabibi.application.dto.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

public record ReviewRestaurantCommand(
    @NotBlank(message = "action is required")
    @Pattern(regexp = "approve|reject", message = "action must be approve or reject")
    String action,

    List<@Size(max = 30, message = "tag cannot exceed 30 characters") String> tags,

    List<@Size(max = 30, message = "dish cannot exceed 30 characters") String> dishes,

    @Size(max = 200, message = "intro cannot exceed 200 characters")
    String intro,

    @Size(max = 200, message = "rejectReason cannot exceed 200 characters")
    String rejectReason
) {
}
