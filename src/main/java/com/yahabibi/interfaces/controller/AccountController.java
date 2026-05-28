package com.yahabibi.interfaces.controller;

import com.yahabibi.application.service.AccountAppService;
import com.yahabibi.common.Result;
import com.yahabibi.interfaces.vo.AccountDeleteVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/account")
@RequiredArgsConstructor
public class AccountController {

    private final AccountAppService accountAppService;

    @PostMapping("/delete")
    public Result<AccountDeleteVO> requestDeletion() {
        return Result.ok(accountAppService.requestDeletion());
    }
}
