package com.yahabibi.application.dto.command;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ResolveLocationCommand(
    @NotNull(message = "latitude is required")
    Double latitude,

    @NotNull(message = "longitude is required")
    Double longitude,

    @Size(max = 60, message = "name cannot exceed 60 characters")
    String name,

    @Size(max = 30, message = "city cannot exceed 30 characters")
    String city,

    @Size(max = 30, message = "district cannot exceed 30 characters")
    String district,

    @Size(max = 30, message = "province cannot exceed 30 characters")
    String province,

    @Size(max = 100, message = "address cannot exceed 100 characters")
    String address,

    @Size(max = 30, message = "source cannot exceed 30 characters")
    String source
) {
}
