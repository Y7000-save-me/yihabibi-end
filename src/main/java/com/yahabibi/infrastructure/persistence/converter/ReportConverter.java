package com.yahabibi.infrastructure.persistence.converter;

import com.yahabibi.domain.moderation.Report;
import com.yahabibi.infrastructure.persistence.dataobject.ReportDO;

public class ReportConverter {

    public Report toDomain(ReportDO dataObject) {
        if (dataObject == null) {
            return null;
        }
        return Report.restore(
            dataObject.getId(),
            dataObject.getReporterId(),
            dataObject.getTargetType(),
            dataObject.getTargetId(),
            dataObject.getReason(),
            dataObject.getNote(),
            dataObject.getStatus(),
            dataObject.getCreatedAt()
        );
    }

    public ReportDO toDataObject(Report report) {
        if (report == null) {
            return null;
        }
        ReportDO dataObject = new ReportDO();
        dataObject.setId(report.getId());
        dataObject.setReporterId(report.getReporterId());
        dataObject.setTargetType(report.getTargetType());
        dataObject.setTargetId(report.getTargetId());
        dataObject.setReason(report.getReason());
        dataObject.setNote(report.getNote());
        dataObject.setStatus(report.getStatus());
        dataObject.setCreatedAt(report.getCreatedAt());
        return dataObject;
    }
}
