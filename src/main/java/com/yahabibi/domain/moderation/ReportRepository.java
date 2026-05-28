package com.yahabibi.domain.moderation;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReportRepository {

    Optional<Report> findPendingByReporterAndTarget(Long reporterId, String targetType, Long targetId);

    Optional<Report> findById(Long id);

    int countByReporterSince(Long reporterId, LocalDateTime since);

    List<Report> findPending(int limit);

    Report save(Report report);

    Report update(Report report);
}
