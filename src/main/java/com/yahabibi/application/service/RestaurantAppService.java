package com.yahabibi.application.service;

import com.yahabibi.application.dto.command.ApplyRestaurantCommand;
import com.yahabibi.application.dto.command.SubmitTagEvidenceCommand;
import com.yahabibi.common.BizException;
import com.yahabibi.common.ErrorCode;
import com.yahabibi.domain.content.Post;
import com.yahabibi.domain.content.PostRepository;
import com.yahabibi.domain.favorite.FavoriteRepository;
import com.yahabibi.domain.restaurant.GeoLocation;
import com.yahabibi.domain.restaurant.Restaurant;
import com.yahabibi.domain.restaurant.RestaurantRepository;
import com.yahabibi.domain.restaurant.TagEvidence;
import com.yahabibi.domain.restaurant.TagEvidenceRepository;
import com.yahabibi.domain.shared.event.TagEvidenceSubmittedEvent;
import com.yahabibi.domain.shared.valueobject.AuditStatus;
import com.yahabibi.domain.user.User;
import com.yahabibi.domain.user.UserRepository;
import com.yahabibi.infrastructure.auth.UserContext;
import com.yahabibi.infrastructure.external.ContentSafetyGateway;
import com.yahabibi.interfaces.assembler.PostAssembler;
import com.yahabibi.interfaces.assembler.RestaurantAssembler;
import com.yahabibi.interfaces.assembler.UserAssembler;
import com.yahabibi.interfaces.vo.PostVO;
import com.yahabibi.interfaces.vo.ApplyRestaurantVO;
import com.yahabibi.interfaces.vo.RestaurantDetailVO;
import com.yahabibi.interfaces.vo.RestaurantSearchVO;
import com.yahabibi.interfaces.vo.RestaurantVO;
import com.yahabibi.interfaces.vo.TagEvidenceSubmitVO;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RestaurantAppService {

    private static final Set<String> TAG_DIMENSIONS = Set.of(
        "private_room", "alcohol_policy", "smoking_policy", "business_dining", "family_dining"
    );

    private final RestaurantRepository restaurantRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final FavoriteRepository favoriteRepository;
    private final TagEvidenceRepository tagEvidenceRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final ContentSafetyGateway contentSafetyGateway;

    @Transactional(readOnly = true)
    public RestaurantSearchVO search(String keyword, List<String> filters, String sort, Double latitude,
                                     Double longitude, int limit) {
        GeoLocation userLocation = userLocation(sort, latitude, longitude);
        List<RestaurantVO> restaurants = restaurantRepository.search(keyword, filters, sort, userLocation, limit)
            .stream()
            .map(restaurant -> RestaurantAssembler.toVO(restaurant, userLocation))
            .toList();
        return new RestaurantSearchVO(restaurants);
    }

    @Transactional(readOnly = true)
    public RestaurantDetailVO detail(Long restaurantId, String sort) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
            .filter(item -> item.getStatus() == AuditStatus.APPROVED)
            .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND, "Restaurant not found"));

        List<Post> posts = postRepository.findByRestaurantId(restaurantId, sort, 30);
        Map<Long, User> authors = usersById(posts.stream()
            .map(Post::getAuthorId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet()));

        List<PostVO> postVOs = posts.stream()
            .map(post -> PostAssembler.toVO(post, restaurant, authors.get(post.getAuthorId()), List.of()))
            .toList();

        User curator = restaurant.getCuratorId() == null
            ? null
            : userRepository.findById(restaurant.getCuratorId()).orElse(null);
        Long currentUserId = UserContext.get();
        boolean isFav = currentUserId != null
            && favoriteRepository.existsByUserIdAndRestaurantId(currentUserId, restaurantId);

        return new RestaurantDetailVO(
            RestaurantAssembler.toVO(restaurant),
            postVOs,
            UserAssembler.toVO(curator),
            isFav
        );
    }

    @Transactional
    public ApplyRestaurantVO apply(ApplyRestaurantCommand command) {
        Long userId = UserContext.require();
        String name = command.name().trim();
        String district = command.district().trim();
        if (restaurantRepository.existsByNameAndDistrict(name, district)) {
            throw new BizException(ErrorCode.DUPLICATE);
        }
        String address = valueOrEmpty(command.address()).trim();
        String intro = valueOrEmpty(command.intro()).trim();
        contentSafetyGateway.checkText("restaurant", name + "\n" + district + "\n" + address + "\n" + intro);
        Restaurant restaurant = Restaurant.create(name, "", "", district, address, null, userId);
        restaurant.updateApplicationInfo(command.avgPrice() == null ? 0 : command.avgPrice(), intro);
        return new ApplyRestaurantVO(restaurantRepository.save(restaurant).getId());
    }

    @Transactional
    public TagEvidenceSubmitVO submitTagEvidence(Long restaurantId, SubmitTagEvidenceCommand command) {
        Long userId = UserContext.require();
        String dimension = normalizeDimension(command.dimension());
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
            .filter(item -> item.getStatus() == AuditStatus.APPROVED)
            .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND, "Restaurant not found"));

        boolean updated = tagEvidenceRepository.findByRestaurantIdAndUserIdAndDimension(
                restaurant.getId(), userId, dimension)
            .map(evidence -> {
                evidence.changeValue(command.value());
                tagEvidenceRepository.update(evidence);
                return true;
            })
            .orElseGet(() -> {
                tagEvidenceRepository.save(TagEvidence.create(restaurant.getId(), userId, dimension, command.value()));
                return false;
            });

        userRepository.findById(userId).ifPresent(user -> {
            user.gainExp(1);
            userRepository.update(user);
        });
        eventPublisher.publishEvent(new TagEvidenceSubmittedEvent(restaurant.getId()));
        return new TagEvidenceSubmitVO(updated);
    }

    private Map<Long, User> usersById(Collection<Long> ids) {
        return userRepository.findByIds(ids).stream()
            .collect(Collectors.toMap(User::getId, Function.identity(), (left, right) -> left));
    }

    private static String normalizeDimension(String value) {
        String dimension = value == null ? "" : value.trim();
        if (!TAG_DIMENSIONS.contains(dimension)) {
            throw new BizException(ErrorCode.BAD_REQUEST, "Invalid tag evidence dimension");
        }
        return dimension;
    }

    private static String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }

    private static GeoLocation userLocation(String sort, Double latitude, Double longitude) {
        boolean hasLatitude = latitude != null;
        boolean hasLongitude = longitude != null;
        if ("distance".equalsIgnoreCase(sort) && (!hasLatitude || !hasLongitude)) {
            throw new BizException(ErrorCode.BAD_REQUEST, "latitude and longitude are required for distance sort");
        }
        if (!hasLatitude || !hasLongitude) {
            return null;
        }
        if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {
            throw new BizException(ErrorCode.BAD_REQUEST, "Invalid latitude or longitude");
        }
        return new GeoLocation(BigDecimal.valueOf(latitude), BigDecimal.valueOf(longitude));
    }
}
