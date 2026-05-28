package com.yahabibi.application.dto.command;

import jakarta.validation.constraints.NotNull;

public record FavoriteToggleCommand(
    @NotNull(message = "restaurantId is required")
    Long restaurantId
) {
}
