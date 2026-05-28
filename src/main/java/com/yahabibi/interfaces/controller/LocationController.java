package com.yahabibi.interfaces.controller;

import com.yahabibi.application.dto.command.ResolveLocationCommand;
import com.yahabibi.application.service.LocationAppService;
import com.yahabibi.common.Result;
import com.yahabibi.interfaces.vo.LocationResolveVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/location")
@RequiredArgsConstructor
public class LocationController {

    private final LocationAppService locationAppService;

    @PostMapping("/resolve")
    public Result<LocationResolveVO> resolve(@Valid @RequestBody ResolveLocationCommand command) {
        return Result.ok(locationAppService.resolve(command));
    }
}
