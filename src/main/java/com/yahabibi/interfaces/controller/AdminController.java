package com.yahabibi.interfaces.controller;

import com.yahabibi.application.dto.command.ReviewReportCommand;
import com.yahabibi.application.dto.command.ReviewRestaurantCommand;
import com.yahabibi.application.service.AdminAppService;
import com.yahabibi.common.Result;
import com.yahabibi.interfaces.vo.PendingReportsVO;
import com.yahabibi.interfaces.vo.PendingRestaurantsVO;
import com.yahabibi.interfaces.vo.ReportVO;
import com.yahabibi.interfaces.vo.RestaurantVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminAppService adminAppService;

    @GetMapping("/restaurants/pending")
    public Result<PendingRestaurantsVO> pendingRestaurants(@RequestParam(defaultValue = "20") int limit) {
        return Result.ok(adminAppService.pendingRestaurants(limit));
    }

    @PutMapping("/restaurants/{restaurantId}/review")
    public Result<RestaurantVO> reviewRestaurant(@PathVariable Long restaurantId,
                                                 @Valid @RequestBody ReviewRestaurantCommand command) {
        return Result.ok(adminAppService.reviewRestaurant(restaurantId, command));
    }

    @GetMapping("/reports/pending")
    public Result<PendingReportsVO> pendingReports(@RequestParam(defaultValue = "20") int limit) {
        return Result.ok(adminAppService.pendingReports(limit));
    }

    @PutMapping("/reports/{reportId}/review")
    public Result<ReportVO> reviewReport(@PathVariable Long reportId,
                                         @Valid @RequestBody ReviewReportCommand command) {
        return Result.ok(adminAppService.reviewReport(reportId, command));
    }
}
