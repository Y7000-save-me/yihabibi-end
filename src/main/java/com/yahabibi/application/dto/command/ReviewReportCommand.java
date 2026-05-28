package com.yahabibi.application.dto.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ReviewReportCommand(
    @NotBlank(message = "action is required")
    @Pattern(regexp = "resolve|dismiss", message = "action must be resolve or dismiss")
    String action
) {
}
