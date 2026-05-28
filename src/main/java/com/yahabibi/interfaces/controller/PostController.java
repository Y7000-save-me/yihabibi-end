package com.yahabibi.interfaces.controller;

import com.yahabibi.application.dto.command.CreateCommentCommand;
import com.yahabibi.application.dto.command.CreatePostCommand;
import com.yahabibi.application.service.PostAppService;
import com.yahabibi.common.Result;
import com.yahabibi.interfaces.vo.CreateCommentVO;
import com.yahabibi.interfaces.vo.CreatePostVO;
import com.yahabibi.interfaces.vo.LikeToggleVO;
import com.yahabibi.interfaces.vo.PostDetailVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostAppService postAppService;

    @GetMapping("/{postId}")
    public Result<PostDetailVO> detail(@PathVariable Long postId) {
        return Result.ok(postAppService.detail(postId));
    }

    @PostMapping
    public Result<CreatePostVO> create(@Valid @RequestBody CreatePostCommand command) {
        return Result.ok(postAppService.create(command));
    }

    @PostMapping("/{postId}/comments")
    public Result<CreateCommentVO> comment(@PathVariable Long postId,
                                           @Valid @RequestBody CreateCommentCommand command) {
        return Result.ok(postAppService.comment(postId, command));
    }

    @PostMapping("/{postId}/like")
    public Result<LikeToggleVO> toggleLike(@PathVariable Long postId) {
        return Result.ok(postAppService.toggleLike(postId));
    }
}
