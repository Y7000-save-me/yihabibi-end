package com.yahabibi.interfaces.controller;

import com.yahabibi.application.dto.command.UpdateUserProfileCommand;
import com.yahabibi.application.service.UserAppService;
import com.yahabibi.common.Result;
import com.yahabibi.interfaces.vo.UserProfileVO;
import com.yahabibi.interfaces.vo.UserUpdateVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserAppService userAppService;

    @GetMapping("/{userId}")
    public Result<UserProfileVO> profile(@PathVariable String userId) {
        return Result.ok(userAppService.getProfile(userId));
    }

    @PutMapping("/me")
    public Result<UserUpdateVO> updateMe(@Valid @RequestBody UpdateUserProfileCommand command) {
        return Result.ok(userAppService.updateMe(command));
    }
}
