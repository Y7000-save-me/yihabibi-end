package com.yahabibi.application.service;

import com.yahabibi.domain.content.Post;
import com.yahabibi.domain.content.PostRepository;
import com.yahabibi.domain.restaurant.Restaurant;
import com.yahabibi.domain.restaurant.RestaurantRepository;
import com.yahabibi.domain.user.User;
import com.yahabibi.domain.user.UserRepository;
import com.yahabibi.interfaces.assembler.PostAssembler;
import com.yahabibi.interfaces.assembler.UserAssembler;
import com.yahabibi.interfaces.vo.FeedVO;
import com.yahabibi.interfaces.vo.PostVO;
import com.yahabibi.interfaces.vo.UserVO;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FeedAppService {

    private final PostRepository postRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public FeedVO getFeed(String sort, int limit, int skip, boolean includeCurators) {
        List<Post> posts = postRepository.findFeed(sort, limit, skip);
        Map<Long, Restaurant> restaurants = restaurantsById(restaurantIds(posts));
        Map<Long, User> authors = usersById(posts.stream()
            .map(Post::getAuthorId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet()));

        List<PostVO> postVOs = posts.stream()
            .map(post -> PostAssembler.toVO(
                post,
                restaurants.get(post.getRestaurantId()),
                authors.get(post.getAuthorId()),
                comparedRestaurants(post, restaurants)))
            .toList();

        List<UserVO> curatorVOs = includeCurators
            ? userRepository.findCurators(10).stream().map(UserAssembler::toVO).toList()
            : List.of();
        return new FeedVO(postVOs, curatorVOs);
    }

    private Map<Long, Restaurant> restaurantsById(Collection<Long> ids) {
        return restaurantRepository.findByIds(ids).stream()
            .collect(Collectors.toMap(Restaurant::getId, Function.identity(), (left, right) -> left));
    }

    private Map<Long, User> usersById(Collection<Long> ids) {
        return userRepository.findByIds(ids).stream()
            .collect(Collectors.toMap(User::getId, Function.identity(), (left, right) -> left));
    }

    private static Set<Long> restaurantIds(List<Post> posts) {
        Set<Long> ids = new HashSet<>();
        for (Post post : posts) {
            if (post.getRestaurantId() != null) {
                ids.add(post.getRestaurantId());
            }
            ids.addAll(post.getRelatedRestaurantIds());
        }
        return ids;
    }

    private static List<Restaurant> comparedRestaurants(Post post, Map<Long, Restaurant> restaurants) {
        return post.getRelatedRestaurantIds().stream()
            .map(restaurants::get)
            .filter(Objects::nonNull)
            .toList();
    }
}
