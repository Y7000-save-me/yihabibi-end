package com.yahabibi.application.service;

import com.yahabibi.application.dto.command.ReviewReportCommand;
import com.yahabibi.application.dto.command.ReviewRestaurantCommand;
import com.yahabibi.common.BizException;
import com.yahabibi.common.ErrorCode;
import com.yahabibi.domain.moderation.Report;
import com.yahabibi.domain.moderation.ReportRepository;
import com.yahabibi.domain.restaurant.Restaurant;
import com.yahabibi.domain.restaurant.RestaurantRepository;
import com.yahabibi.domain.shared.valueobject.AuditStatus;
import com.yahabibi.domain.user.User;
import com.yahabibi.domain.user.UserRepository;
import com.yahabibi.infrastructure.auth.UserContext;
import com.yahabibi.interfaces.assembler.ReportAssembler;
import com.yahabibi.interfaces.assembler.RestaurantAssembler;
import com.yahabibi.interfaces.vo.PendingReportsVO;
import com.yahabibi.interfaces.vo.PendingRestaurantsVO;
import com.yahabibi.interfaces.vo.ReportVO;
import com.yahabibi.interfaces.vo.RestaurantVO;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminAppService {

    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final ReportRepository reportRepository;

    @Transactional(readOnly = true)
    public PendingRestaurantsVO pendingRestaurants(int limit) {
        ensureAdmin();
        List<RestaurantVO> restaurants = restaurantRepository.findPending(limit).stream()
            .map(RestaurantAssembler::toVO)
            .toList();
        return new PendingRestaurantsVO(restaurants);
    }

    @Transactional
    public RestaurantVO reviewRestaurant(Long restaurantId, ReviewRestaurantCommand command) {
        ensureAdmin();
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
            .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND, "Restaurant not found"));
        if (restaurant.getStatus() != AuditStatus.PENDING) {
            throw new BizException(ErrorCode.CONFLICT, "Restaurant is not pending");
        }
        if ("approve".equals(command.action())) {
            restaurant.updateReviewInfo(clean(command.tags()), clean(command.dishes()), command.intro());
            restaurant.approve();
        } else {
            restaurant.reject();
        }
        return RestaurantAssembler.toVO(restaurantRepository.update(restaurant));
    }

    @Transactional(readOnly = true)
    public PendingReportsVO pendingReports(int limit) {
        ensureAdmin();
        List<ReportVO> reports = reportRepository.findPending(limit).stream()
            .map(ReportAssembler::toVO)
            .toList();
        return new PendingReportsVO(reports);
    }

    @Transactional
    public ReportVO reviewReport(Long reportId, ReviewReportCommand command) {
        ensureAdmin();
        Report report = reportRepository.findById(reportId)
            .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND, "Report not found"));
        if ("resolve".equals(command.action())) {
            report.resolve();
        } else {
            report.dismiss();
        }
        return ReportAssembler.toVO(reportRepository.update(report));
    }

    private void ensureAdmin() {
        Long userId = UserContext.require();
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BizException(ErrorCode.UNAUTHORIZED));
        if (!"admin".equals(user.getRole()) && !"curator".equals(user.getRole())) {
            throw new BizException(ErrorCode.FORBIDDEN, "Admin permission required");
        }
    }

    private static List<String> clean(List<String> values) {
        if (values == null) {
            return null;
        }
        return values.stream()
            .filter(Objects::nonNull)
            .map(String::trim)
            .filter(value -> !value.isBlank())
            .toList();
    }
}
