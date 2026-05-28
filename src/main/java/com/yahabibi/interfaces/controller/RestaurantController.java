package com.yahabibi.interfaces.controller;

import com.yahabibi.application.dto.command.SubmitTagEvidenceCommand;
import com.yahabibi.application.dto.command.ApplyRestaurantCommand;
import com.yahabibi.application.service.RestaurantAppService;
import com.yahabibi.common.Result;
import com.yahabibi.interfaces.vo.ApplyRestaurantVO;
import com.yahabibi.interfaces.vo.RestaurantDetailVO;
import com.yahabibi.interfaces.vo.RestaurantSearchVO;
import com.yahabibi.interfaces.vo.TagEvidenceSubmitVO;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/restaurants")
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantAppService restaurantAppService;

    @GetMapping("/search")
    public Result<RestaurantSearchVO> search(@RequestParam(defaultValue = "") String keyword,
                                             @RequestParam(required = false) List<String> filters,
                                             @RequestParam(defaultValue = "active") String sort,
                                             @RequestParam(required = false) Double latitude,
                                             @RequestParam(required = false) Double longitude,
                                             @RequestParam(defaultValue = "50") int limit) {
        return Result.ok(restaurantAppService.search(keyword, filters, sort, latitude, longitude, limit));
    }

    @GetMapping("/{restaurantId}")
    public Result<RestaurantDetailVO> detail(@PathVariable Long restaurantId,
                                             @RequestParam(defaultValue = "latest") String sort) {
        return Result.ok(restaurantAppService.detail(restaurantId, sort));
    }

    @PostMapping
    public Result<ApplyRestaurantVO> apply(@Valid @RequestBody ApplyRestaurantCommand command) {
        return Result.ok(restaurantAppService.apply(command));
    }

    @PostMapping("/{restaurantId}/tag-evidence")
    public Result<TagEvidenceSubmitVO> submitTagEvidence(@PathVariable Long restaurantId,
                                                         @Valid @RequestBody SubmitTagEvidenceCommand command) {
        return Result.ok(restaurantAppService.submitTagEvidence(restaurantId, command));
    }
}
