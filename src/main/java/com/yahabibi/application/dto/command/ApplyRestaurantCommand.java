package com.yahabibi.application.dto.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ApplyRestaurantCommand(
    @NotBlank(message = "name is required")
    @Size(max = 60, message = "name cannot exceed 60 characters")
    String name,

    @NotBlank(message = "district is required")
    @Size(max = 30, message = "district cannot exceed 30 characters")
    String district,

    @Size(max = 100, message = "address cannot exceed 100 characters")
    String address,

    @Size(max = 200, message = "intro cannot exceed 200 characters")
    String intro,

    Integer avgPrice
) {
}
