package com.yahabibi.application.service;

import com.yahabibi.application.dto.command.CreateReportCommand;
import com.yahabibi.common.BizException;
import com.yahabibi.common.ErrorCode;
import com.yahabibi.domain.moderation.Report;
import com.yahabibi.domain.moderation.ReportRepository;
import com.yahabibi.infrastructure.auth.UserContext;
import com.yahabibi.interfaces.vo.ReportCreateVO;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReportAppService {

    private final ReportRepository reportRepository;

    @Transactional
    public ReportCreateVO create(CreateReportCommand command) {
        Long reporterId = UserContext.require();
        String targetType = command.targetType().trim().toLowerCase();
        if (reportRepository.countByReporterSince(reporterId, LocalDateTime.now().minusHours(24)) >= 20) {
            throw new BizException(ErrorCode.RATE_LIMITED);
        }
        boolean alreadyReported = reportRepository.findPendingByReporterAndTarget(
                reporterId, targetType, command.targetId())
            .isPresent();
        if (!alreadyReported) {
            reportRepository.save(Report.create(
                reporterId,
                targetType,
                command.targetId(),
                command.reason(),
                command.note()
            ));
        }
        return new ReportCreateVO(alreadyReported);
    }
}
