package com.yahabibi.application.dto.command;

import jakarta.validation.constraints.Size;
import java.util.List;

public record SeedRestaurantCommand(
    @Size(max = 20, message = "adcodes cannot exceed 20")
    List<String> adcodes,

    @Size(max = 10, message = "keywords cannot exceed 10")
    List<String> keywords
) {
}
