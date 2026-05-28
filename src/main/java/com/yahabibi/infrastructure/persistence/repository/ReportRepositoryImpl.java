package com.yahabibi.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yahabibi.domain.moderation.Report;
import com.yahabibi.domain.moderation.ReportRepository;
import com.yahabibi.infrastructure.persistence.converter.ReportConverter;
import com.yahabibi.infrastructure.persistence.dataobject.ReportDO;
import com.yahabibi.infrastructure.persistence.mapper.ReportMapper;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ReportRepositoryImpl implements ReportRepository {

    private final ReportMapper reportMapper;
    private final ReportConverter reportConverter = new ReportConverter();

    @Override
    public Optional<Report> findPendingByReporterAndTarget(Long reporterId, String targetType, Long targetId) {
        if (reporterId == null || targetType == null || targetId == null) {
            return Optional.empty();
        }
        ReportDO dataObject = reportMapper.selectOne(new LambdaQueryWrapper<ReportDO>()
            .eq(ReportDO::getReporterId, reporterId)
            .eq(ReportDO::getTargetType, targetType)
            .eq(ReportDO::getTargetId, targetId)
            .eq(ReportDO::getStatus, "pending"));
        return Optional.ofNullable(reportConverter.toDomain(dataObject));
    }

    @Override
    public Optional<Report> findById(Long id) {
        return Optional.ofNullable(id)
            .map(reportMapper::selectById)
            .map(reportConverter::toDomain);
    }

    @Override
    public int countByReporterSince(Long reporterId, LocalDateTime since) {
        if (reporterId == null || since == null) {
            return 0;
        }
        Long count = reportMapper.selectCount(new LambdaQueryWrapper<ReportDO>()
            .eq(ReportDO::getReporterId, reporterId)
            .ge(ReportDO::getCreatedAt, since));
        return count == null ? 0 : Math.toIntExact(count);
    }

    @Override
    public List<Report> findPending(int limit) {
        return reportMapper.selectPage(Page.of(1, Math.max(1, Math.min(limit, 100))),
                new LambdaQueryWrapper<ReportDO>()
                    .eq(ReportDO::getStatus, "pending")
                    .orderByAsc(ReportDO::getCreatedAt))
            .getRecords()
            .stream()
            .map(reportConverter::toDomain)
            .toList();
    }

    @Override
    public Report save(Report report) {
        ReportDO dataObject = reportConverter.toDataObject(Objects.requireNonNull(report));
        reportMapper.insert(dataObject);
        return reportConverter.toDomain(dataObject);
    }

    @Override
    public Report update(Report report) {
        ReportDO dataObject = reportConverter.toDataObject(Objects.requireNonNull(report));
        if (dataObject.getId() == null) {
            throw new IllegalArgumentException("Report id is required for update");
        }
        reportMapper.updateById(dataObject);
        return reportConverter.toDomain(reportMapper.selectById(dataObject.getId()));
    }
}
