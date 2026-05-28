package com.yahabibi.application.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

import com.yahabibi.common.BizException;
import com.yahabibi.domain.content.PostRepository;
import com.yahabibi.domain.favorite.FavoriteRepository;
import com.yahabibi.domain.restaurant.RestaurantRepository;
import com.yahabibi.domain.restaurant.TagEvidenceRepository;
import com.yahabibi.domain.user.UserRepository;
import com.yahabibi.infrastructure.external.ContentSafetyGateway;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

class RestaurantAppServiceTests {

    @Test
    void distanceSortRequiresCoordinates() {
        RestaurantAppService service = new RestaurantAppService(
            mock(RestaurantRepository.class),
            mock(PostRepository.class),
            mock(UserRepository.class),
            mock(FavoriteRepository.class),
            mock(TagEvidenceRepository.class),
            mock(ApplicationEventPublisher.class),
            mock(ContentSafetyGateway.class)
        );

        assertThatThrownBy(() -> service.search("", List.of(), "distance", null, 120.1, 20))
            .isInstanceOf(BizException.class)
            .hasMessageContaining("latitude and longitude");
    }
}
