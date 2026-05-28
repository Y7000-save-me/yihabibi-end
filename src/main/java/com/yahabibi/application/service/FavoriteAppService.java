package com.yahabibi.application.service;

import com.yahabibi.common.BizException;
import com.yahabibi.common.ErrorCode;
import com.yahabibi.domain.favorite.Favorite;
import com.yahabibi.domain.favorite.FavoriteRepository;
import com.yahabibi.domain.restaurant.Restaurant;
import com.yahabibi.domain.restaurant.RestaurantRepository;
import com.yahabibi.domain.shared.valueobject.AuditStatus;
import com.yahabibi.infrastructure.auth.UserContext;
import com.yahabibi.interfaces.assembler.RestaurantAssembler;
import com.yahabibi.interfaces.vo.FavoriteListVO;
import com.yahabibi.interfaces.vo.FavoriteToggleVO;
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
public class FavoriteAppService {

    private final FavoriteRepository favoriteRepository;
    private final RestaurantRepository restaurantRepository;

    @Transactional
    public FavoriteToggleVO toggle(Long restaurantId) {
        Long userId = UserContext.require();
        restaurantRepository.findById(restaurantId)
            .filter(restaurant -> restaurant.getStatus() == AuditStatus.APPROVED)
            .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND, "Restaurant not found"));

        boolean isFav;
        if (favoriteRepository.existsByUserIdAndRestaurantId(userId, restaurantId)) {
            favoriteRepository.deleteByUserIdAndRestaurantId(userId, restaurantId);
            isFav = false;
        } else {
            favoriteRepository.save(Favorite.create(userId, restaurantId));
            isFav = true;
        }
        return new FavoriteToggleVO(isFav);
    }

    @Transactional(readOnly = true)
    public FavoriteListVO listMine() {
        Long userId = UserContext.require();
        List<Favorite> favorites = favoriteRepository.findByUserId(userId, 100);
        Map<Long, Restaurant> restaurants = restaurantsById(favorites.stream()
            .map(Favorite::getRestaurantId)
            .collect(Collectors.toList()));
        return new FavoriteListVO(favorites.stream()
            .map(favorite -> restaurants.get(favorite.getRestaurantId()))
            .filter(Objects::nonNull)
            .map(RestaurantAssembler::toVO)
            .toList());
    }

    private Map<Long, Restaurant> restaurantsById(Collection<Long> ids) {
        return restaurantRepository.findByIds(ids).stream()
            .collect(Collectors.toMap(Restaurant::getId, Function.identity(), (left, right) -> left));
    }
}
