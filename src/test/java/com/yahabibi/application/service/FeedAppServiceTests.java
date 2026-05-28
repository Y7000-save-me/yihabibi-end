package com.yahabibi.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.yahabibi.domain.content.Post;
import com.yahabibi.domain.content.PostRepository;
import com.yahabibi.domain.restaurant.GeoLocation;
import com.yahabibi.domain.restaurant.Restaurant;
import com.yahabibi.domain.restaurant.RestaurantRepository;
import com.yahabibi.domain.shared.valueobject.AuditStatus;
import com.yahabibi.domain.user.User;
import com.yahabibi.domain.user.UserRepository;
import com.yahabibi.interfaces.vo.FeedVO;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class FeedAppServiceTests {

    @Test
    void feedReturnsPostsAndOptionalCurators() {
        PostRepository postRepository = mock(PostRepository.class);
        RestaurantRepository restaurantRepository = mock(RestaurantRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        FeedAppService service = new FeedAppService(postRepository, restaurantRepository, userRepository);

        Post post = post();
        Restaurant restaurant = restaurant();
        User author = user(7L, "author", "user");
        User curator = user(8L, "curator", "curator");
        when(postRepository.findFeed("hot", 20, 0)).thenReturn(List.of(post));
        when(restaurantRepository.findByIds(anyCollection())).thenReturn(List.of(restaurant));
        when(userRepository.findByIds(anyCollection())).thenReturn(List.of(author));
        when(userRepository.findCurators(10)).thenReturn(List.of(curator));

        FeedVO feed = service.getFeed("hot", 20, 0, true);

        assertThat(feed.posts()).hasSize(1);
        assertThat(feed.posts().get(0).restaurant().name()).isEqualTo("Restaurant");
        assertThat(feed.posts().get(0).author().nickname()).isEqualTo("author");
        assertThat(feed.curators()).hasSize(1);
    }

    private static Post post() {
        LocalDateTime now = LocalDateTime.now();
        return Post.restore(
            1L,
            10L,
            List.of(),
            7L,
            "recommend",
            "Title",
            "Summary",
            List.of(),
            "",
            "",
            List.of(),
            List.of(),
            0,
            0,
            0,
            false,
            true,
            AuditStatus.APPROVED,
            now,
            now
        );
    }

    private static Restaurant restaurant() {
        LocalDateTime now = LocalDateTime.now();
        return Restaurant.restore(
            10L,
            "Restaurant",
            "Province",
            "City",
            "District",
            "Address",
            new GeoLocation(BigDecimal.valueOf(30.1), BigDecimal.valueOf(120.1)),
            25,
            "Intro",
            "open",
            List.of(),
            List.of(),
            "",
            0,
            now,
            null,
            List.of(),
            "",
            null,
            AuditStatus.APPROVED,
            null,
            "",
            "",
            "",
            "",
            "ugc",
            now,
            now
        );
    }

    private static User user(Long id, String nickname, String role) {
        LocalDateTime now = LocalDateTime.now();
        return User.restore(
            id,
            "openid-" + id,
            nickname,
            "",
            "",
            role,
            role,
            "",
            0,
            1,
            0,
            0,
            0,
            0,
            0,
            "",
            null,
            now,
            now
        );
    }
}
