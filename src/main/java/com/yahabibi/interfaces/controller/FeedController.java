package com.yahabibi.interfaces.controller;

import com.yahabibi.application.service.FeedAppService;
import com.yahabibi.common.Result;
import com.yahabibi.interfaces.vo.FeedVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/feed")
@RequiredArgsConstructor
public class FeedController {

    private final FeedAppService feedAppService;

    @GetMapping
    public Result<FeedVO> feed(@RequestParam(defaultValue = "hot") String sort,
                               @RequestParam(defaultValue = "20") int limit,
                               @RequestParam(defaultValue = "0") int skip,
                               @RequestParam(defaultValue = "false") boolean includeCurators) {
        return Result.ok(feedAppService.getFeed(sort, limit, skip, includeCurators));
    }
}
