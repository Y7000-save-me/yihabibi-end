package com.yahabibi.interfaces.controller;

import com.yahabibi.application.dto.command.CreateReportCommand;
import com.yahabibi.application.service.ReportAppService;
import com.yahabibi.common.Result;
import com.yahabibi.interfaces.vo.ReportCreateVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportAppService reportAppService;

    @PostMapping
    public Result<ReportCreateVO> create(@Valid @RequestBody CreateReportCommand command) {
        return Result.ok(reportAppService.create(command));
    }
}
