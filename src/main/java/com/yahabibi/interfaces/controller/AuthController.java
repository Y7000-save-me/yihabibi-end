package com.yahabibi.interfaces.controller;

import com.yahabibi.application.dto.command.LoginCommand;
import com.yahabibi.application.service.AuthAppService;
import com.yahabibi.common.Result;
import com.yahabibi.interfaces.vo.AuthLoginVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthAppService authAppService;

    @PostMapping("/login")
    public Result<AuthLoginVO> login(@Valid @RequestBody LoginCommand command) {
        return Result.ok(authAppService.login(command.code()));
    }
}
