package com.yahabibi.application.service;

import com.yahabibi.application.dto.command.CreateCommentCommand;
import com.yahabibi.application.dto.command.CreatePostCommand;
import com.yahabibi.common.BizException;
import com.yahabibi.common.ErrorCode;
import com.yahabibi.domain.content.Comment;
import com.yahabibi.domain.content.CommentRepository;
import com.yahabibi.domain.content.Post;
import com.yahabibi.domain.content.PostLikeRepository;
import com.yahabibi.domain.content.PostRepository;
import com.yahabibi.domain.restaurant.Restaurant;
import com.yahabibi.domain.restaurant.RestaurantRepository;
import com.yahabibi.domain.shared.event.CommentCreatedEvent;
import com.yahabibi.domain.shared.event.PostLikedEvent;
import com.yahabibi.domain.shared.event.PostPublishedEvent;
import com.yahabibi.domain.shared.valueobject.AuditStatus;
import com.yahabibi.domain.user.User;
import com.yahabibi.domain.user.UserRepository;
import com.yahabibi.infrastructure.auth.UserContext;
import com.yahabibi.infrastructure.external.ContentSafetyGateway;
import com.yahabibi.interfaces.assembler.CommentAssembler;
import com.yahabibi.interfaces.assembler.PostAssembler;
import com.yahabibi.interfaces.vo.CommentVO;
import com.yahabibi.interfaces.vo.CreateCommentVO;
import com.yahabibi.interfaces.vo.CreatePostVO;
import com.yahabibi.interfaces.vo.LikeToggleVO;
import com.yahabibi.interfaces.vo.PostDetailVO;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PostAppService {

    private static final List<String> POST_TYPES = List.of(
        "recommend", "review", "dish", "question", "comparison", "update"
    );

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final PostLikeRepository postLikeRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;
    private final ContentSafetyGateway contentSafetyGateway;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional(readOnly = true)
    public PostDetailVO detail(Long postId) {
        Post post = approvedPost(postId);
        Restaurant restaurant = restaurantRepository.findById(post.getRestaurantId()).orElse(null);
        User author = userRepository.findById(post.getAuthorId()).orElse(null);
        List<Comment> comments = commentRepository.findByPostId(postId, 100);
        Map<Long, User> commentAuthors = usersById(comments.stream()
            .map(Comment::getAuthorId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet()));
        List<CommentVO> commentVOs = comments.stream()
            .map(comment -> CommentAssembler.toVO(comment, commentAuthors.get(comment.getAuthorId())))
            .toList();
        return new PostDetailVO(PostAssembler.toVO(post, restaurant, author, List.of()), commentVOs);
    }

    @Transactional
    public CreatePostVO create(CreatePostCommand command) {
        Long authorId = UserContext.require();
        ensureRateLimit(postRepository.countByAuthorSince(authorId, LocalDateTime.now().minusMinutes(1)), 3);
        Restaurant restaurant = restaurantRepository.findById(command.restaurantId())
            .filter(item -> item.getStatus() == AuditStatus.APPROVED)
            .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND, "Restaurant not found"));
        String type = normalizeType(command.type());
        List<String> images = nullToEmpty(command.images());
        contentSafetyGateway.checkText("post", command.title() + "\n" + command.summary());
        contentSafetyGateway.checkImages("post", images);

        Post post = Post.create(
            restaurant.getId(),
            authorId,
            type,
            command.title().trim(),
            command.summary().trim(),
            images,
            nullToEmpty(command.tags()),
            nullToEmpty(command.dishes())
        );
        Post saved = postRepository.save(post);
        eventPublisher.publishEvent(new PostPublishedEvent(saved.getId(), saved.getRestaurantId(), saved.getAuthorId()));
        return new CreatePostVO(saved.getId());
    }

    @Transactional
    public CreateCommentVO comment(Long postId, CreateCommentCommand command) {
        Long authorId = UserContext.require();
        ensureRateLimit(commentRepository.countByAuthorSince(authorId, LocalDateTime.now().minusMinutes(1)), 10);
        Post post = approvedPost(postId);
        String content = command.content().trim();
        contentSafetyGateway.checkText("comment", content);
        Comment saved = commentRepository.save(Comment.create(post.getId(), authorId, content));
        eventPublisher.publishEvent(new CommentCreatedEvent(saved.getId(), post.getId(), authorId));
        return new CreateCommentVO(saved.getId());
    }

    @Transactional
    public LikeToggleVO toggleLike(Long postId) {
        Long userId = UserContext.require();
        Post post = approvedPost(postId);
        boolean liked;
        if (postLikeRepository.existsByPostIdAndUserId(postId, userId)) {
            postLikeRepository.deleteByPostIdAndUserId(postId, userId);
            liked = false;
        } else {
            postLikeRepository.save(postId, userId);
            liked = true;
        }
        eventPublisher.publishEvent(new PostLikedEvent(postId, userId, post.getAuthorId(), liked));
        return new LikeToggleVO(liked);
    }

    private Post approvedPost(Long postId) {
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND, "Post not found"));
        if (post.getStatus() == AuditStatus.REJECTED) {
            throw new BizException(ErrorCode.FORBIDDEN, "post_rejected");
        }
        if (post.getStatus() != AuditStatus.APPROVED) {
            throw new BizException(ErrorCode.NOT_FOUND, "Post not found");
        }
        return post;
    }

    private Map<Long, User> usersById(Collection<Long> ids) {
        return userRepository.findByIds(ids).stream()
            .collect(Collectors.toMap(User::getId, Function.identity(), (left, right) -> left));
    }

    private static String normalizeType(String value) {
        String type = value == null || value.isBlank() ? "review" : value.trim().toLowerCase();
        if (!POST_TYPES.contains(type)) {
            throw new BizException(ErrorCode.BAD_REQUEST, "Invalid post type");
        }
        return type;
    }

    private static List<String> nullToEmpty(List<String> values) {
        if (values == null) {
            return List.of();
        }
        return values.stream()
            .filter(Objects::nonNull)
            .map(String::trim)
            .filter(value -> !value.isBlank())
            .toList();
    }

    private static void ensureRateLimit(int current, int limit) {
        if (current >= limit) {
            throw new BizException(ErrorCode.RATE_LIMITED);
        }
    }
}
