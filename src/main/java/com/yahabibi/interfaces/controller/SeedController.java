package com.yahabibi.interfaces.controller;

import com.yahabibi.application.dto.command.SeedRestaurantCommand;
import com.yahabibi.common.Result;
import com.yahabibi.domain.user.User;
import com.yahabibi.domain.user.UserRepository;
import com.yahabibi.infrastructure.auth.UserContext;
import com.yahabibi.infrastructure.seed.AmapSeedDataCollector;
import com.yahabibi.infrastructure.seed.SeedResult;
import com.yahabibi.common.BizException;
import com.yahabibi.common.ErrorCode;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/seed")
@RequiredArgsConstructor
public class SeedController {

    private static final String[] HANGZHOU_ADCODES = {
        "330102", "330105", "330106", "330108", "330109",
        "330110", "330111", "330112", "330113", "330114"
    };
    private static final String[] DEFAULT_KEYWORDS = {
        "清真", "清真餐厅", "清真饭店", "穆斯林餐厅", "halal",
        "兰州拉面", "兰州牛肉面", "青海拉面",
        "新疆餐厅", "新疆菜", "新疆大盘鸡",
        "回民餐厅", "手抓饭", "烤全羊"
    };

    private final AmapSeedDataCollector collector;
    private final UserRepository userRepository;

    @PostMapping("/restaurants/hangzhou")
    public Result<SeedResult> seedHangzhou() {
        ensureAdmin();
        return Result.ok(collector.collect(HANGZHOU_ADCODES, DEFAULT_KEYWORDS));
    }

    @PostMapping("/restaurants")
    public Result<SeedResult> seedRestaurants(@Valid @RequestBody SeedRestaurantCommand command) {
        ensureAdmin();
        List<String> adcodes = command.adcodes() == null || command.adcodes().isEmpty()
            ? List.of(HANGZHOU_ADCODES)
            : command.adcodes();
        List<String> keywords = command.keywords() == null || command.keywords().isEmpty()
            ? List.of(DEFAULT_KEYWORDS)
            : command.keywords();
        return Result.ok(collector.collect(adcodes.toArray(String[]::new), keywords.toArray(String[]::new)));
    }

    private void ensureAdmin() {
        Long userId = UserContext.require();
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BizException(ErrorCode.UNAUTHORIZED));
        if (!"admin".equals(user.getRole()) && !"curator".equals(user.getRole())) {
            throw new BizException(ErrorCode.FORBIDDEN, "Admin permission required");
        }
    }
}
