package com.yahabibi.interfaces.assembler;

import com.yahabibi.domain.moderation.Report;
import com.yahabibi.interfaces.vo.ReportVO;

public final class ReportAssembler {

    private ReportAssembler() {
    }

    public static ReportVO toVO(Report report) {
        if (report == null) {
            return null;
        }
        return new ReportVO(
            report.getId(),
            report.getReporterId(),
            report.getTargetType(),
            report.getTargetId(),
            report.getReason(),
            report.getNote(),
            report.getStatus(),
            report.getCreatedAt()
        );
    }
}
