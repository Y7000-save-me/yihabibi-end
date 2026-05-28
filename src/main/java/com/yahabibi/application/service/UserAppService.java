package com.yahabibi.application.service;

import com.yahabibi.application.dto.command.UpdateUserProfileCommand;
import com.yahabibi.common.BizException;
import com.yahabibi.common.ErrorCode;
import com.yahabibi.domain.content.Post;
import com.yahabibi.domain.content.PostRepository;
import com.yahabibi.domain.favorite.FavoriteRepository;
import com.yahabibi.domain.restaurant.Restaurant;
import com.yahabibi.domain.restaurant.RestaurantRepository;
import com.yahabibi.domain.user.User;
import com.yahabibi.domain.user.UserRepository;
import com.yahabibi.infrastructure.auth.UserContext;
import com.yahabibi.interfaces.assembler.PostAssembler;
import com.yahabibi.interfaces.assembler.UserAssembler;
import com.yahabibi.interfaces.vo.PostVO;
import com.yahabibi.interfaces.vo.UserProfileVO;
import com.yahabibi.interfaces.vo.UserUpdateVO;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserAppService {

    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final RestaurantRepository restaurantRepository;
    private final FavoriteRepository favoriteRepository;

    @Transactional(readOnly = true)
    public UserProfileVO getProfile(String userIdValue) {
        Long currentUserId = UserContext.get();
        Long targetUserId = parseTargetUserId(userIdValue);
        User user = userRepository.findById(targetUserId)
            .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND, "User not found"));
        boolean isMe = Objects.equals(currentUserId, targetUserId);

        List<Post> posts = postRepository.findByAuthorId(targetUserId, 30);
        Map<Long, Restaurant> restaurants = restaurantsById(posts.stream()
            .map(Post::getRestaurantId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet()));
        List<PostVO> postVOs = posts.stream()
            .map(post -> PostAssembler.toVO(post, restaurants.get(post.getRestaurantId()), user, List.of()))
            .toList();

        int favoritesCount = isMe ? favoriteRepository.countByUserId(targetUserId) : 0;
        return new UserProfileVO(UserAssembler.toVO(user), postVOs, favoritesCount, isMe);
    }

    @Transactional
    public UserUpdateVO updateMe(UpdateUserProfileCommand command) {
        Long userId = UserContext.require();
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND, "User not found"));
        user.updateProfile(
            keep(command.nickname(), user.getNickname()),
            keep(command.avatarUrl(), user.getAvatarUrl()),
            keep(command.bio(), user.getBio()),
            keep(command.district(), user.getDistrict())
        );
        return new UserUpdateVO(UserAssembler.toVO(userRepository.update(user)));
    }

    private Long parseTargetUserId(String value) {
        if ("me".equalsIgnoreCase(value)) {
            return UserContext.require();
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException ex) {
            throw new BizException(ErrorCode.BAD_REQUEST, "Invalid user id");
        }
    }

    private Map<Long, Restaurant> restaurantsById(Collection<Long> ids) {
        return restaurantRepository.findByIds(ids).stream()
            .collect(Collectors.toMap(Restaurant::getId, Function.identity(), (left, right) -> left));
    }

    private static String keep(String next, String current) {
        return next == null ? current : next;
    }
}
