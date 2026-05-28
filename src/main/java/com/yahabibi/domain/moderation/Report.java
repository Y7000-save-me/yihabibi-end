package com.yahabibi.domain.moderation;

import java.time.LocalDateTime;
import java.util.Set;
import lombok.Getter;

@Getter
public class Report {

    private static final Set<String> TARGET_TYPES = Set.of("post", "comment", "user", "restaurant");

    private Long id;
    private Long reporterId;
    private String targetType;
    private Long targetId;
    private String reason;
    private String note;
    private String status;
    private LocalDateTime createdAt;

    private Report() {
    }

    public static Report create(Long reporterId, String targetType, Long targetId, String reason, String note) {
        validate(reporterId, targetType, targetId, reason, note);
        Report report = new Report();
        report.reporterId = reporterId;
        report.targetType = targetType.trim().toLowerCase();
        report.targetId = targetId;
        report.reason = reason.trim();
        report.note = note == null ? "" : note.trim();
        report.status = "pending";
        report.createdAt = LocalDateTime.now();
        return report;
    }

    public static Report restore(Long id, Long reporterId, String targetType, Long targetId, String reason,
                                 String note, String status, LocalDateTime createdAt) {
        validate(reporterId, targetType, targetId, reason, note);
        Report report = new Report();
        report.id = id;
        report.reporterId = reporterId;
        report.targetType = targetType.trim().toLowerCase();
        report.targetId = targetId;
        report.reason = reason.trim();
        report.note = note == null ? "" : note;
        report.status = status == null || status.isBlank() ? "pending" : status;
        report.createdAt = createdAt;
        return report;
    }

    public void resolve() {
        this.status = "resolved";
    }

    public void dismiss() {
        this.status = "dismissed";
    }

    private static void validate(Long reporterId, String targetType, Long targetId, String reason, String note) {
        if (reporterId == null || targetId == null) {
            throw new IllegalArgumentException("Reporter id and target id are required");
        }
        if (targetType == null || !TARGET_TYPES.contains(targetType.trim().toLowerCase())) {
            throw new IllegalArgumentException("Invalid report target type");
        }
        if (reason == null || reason.isBlank() || reason.length() > 100) {
            throw new IllegalArgumentException("Report reason must be 1 to 100 characters");
        }
        if (note != null && note.length() > 500) {
            throw new IllegalArgumentException("Report note cannot exceed 500 characters");
        }
    }
}
