package com.yahabibi.application.dto.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record SubmitTagEvidenceCommand(
    @NotBlank(message = "dimension is required")
    String dimension,

    @NotBlank(message = "value is required")
    @Pattern(regexp = "yes|no", message = "value must be yes or no")
    String value
) {
}
