package com.yahabibi.interfaces.vo;

import java.time.LocalDateTime;

public record AccountDeleteVO(
    LocalDateTime scheduledDeleteAt,
    boolean alreadyPending
) {
}
