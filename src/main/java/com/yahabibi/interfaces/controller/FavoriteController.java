package com.yahabibi.interfaces.controller;

import com.yahabibi.application.dto.command.FavoriteToggleCommand;
import com.yahabibi.application.service.FavoriteAppService;
import com.yahabibi.common.Result;
import com.yahabibi.interfaces.vo.FavoriteListVO;
import com.yahabibi.interfaces.vo.FavoriteToggleVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteAppService favoriteAppService;

    @PostMapping("/toggle")
    public Result<FavoriteToggleVO> toggle(@Valid @RequestBody FavoriteToggleCommand command) {
        return Result.ok(favoriteAppService.toggle(command.restaurantId()));
    }

    @GetMapping
    public Result<FavoriteListVO> listMine() {
        return Result.ok(favoriteAppService.listMine());
    }
}
