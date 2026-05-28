package com.yahabibi.application.dto.command;

import jakarta.validation.constraints.NotBlank;

public record LoginCommand(
    @NotBlank(message = "微信登录 code 不能为空")
    String code
) {
}
