package com.yahabibi.interfaces.vo;

import java.time.LocalDateTime;

public record ReportVO(
    Long id,
    Long reporterId,
    String targetType,
    Long targetId,
    String reason,
    String note,
    String status,
    LocalDateTime createdAt
) {
}
