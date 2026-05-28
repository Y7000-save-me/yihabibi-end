package com.yahabibi.interfaces.assembler;

import com.yahabibi.domain.content.Post;
import com.yahabibi.domain.restaurant.Restaurant;
import com.yahabibi.domain.user.User;
import com.yahabibi.interfaces.vo.PostVO;
import java.util.List;

public final class PostAssembler {

    private PostAssembler() {
    }

    public static PostVO toVO(Post post, Restaurant restaurant, User author, List<Restaurant> comparedRestaurants) {
        if (post == null) {
            return null;
        }
        List<Restaurant> compared = comparedRestaurants == null ? List.of() : comparedRestaurants;
        return new PostVO(
            post.getId(),
            post.getRestaurantId(),
            post.getAuthorId(),
            post.getType(),
            post.getTitle(),
            post.getSummary(),
            post.getImages(),
            post.getCover(),
            post.getCoverAlt(),
            post.getTags(),
            post.getDishes(),
            post.getLikes(),
            post.getCommentCount(),
            post.getHotScore(),
            post.isPinned(),
            post.isRecommended(),
            post.getCreatedAt(),
            RestaurantAssembler.toVO(restaurant),
            compared.stream().map(RestaurantAssembler::toVO).toList(),
            UserAssembler.toVO(author)
        );
    }
}
