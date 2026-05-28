package com.yahabibi.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.yahabibi.application.dto.command.UpdateUserProfileCommand;
import com.yahabibi.domain.content.PostRepository;
import com.yahabibi.domain.favorite.FavoriteRepository;
import com.yahabibi.domain.restaurant.RestaurantRepository;
import com.yahabibi.domain.user.User;
import com.yahabibi.domain.user.UserRepository;
import com.yahabibi.infrastructure.auth.UserContext;
import com.yahabibi.interfaces.vo.UserUpdateVO;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class UserAppServiceTests {

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    @Test
    void updateMeKeepsFieldsNotSubmitted() {
        UserRepository userRepository = mock(UserRepository.class);
        UserAppService userAppService = new UserAppService(
            userRepository,
            mock(PostRepository.class),
            mock(RestaurantRepository.class),
            mock(FavoriteRepository.class)
        );
        User user = user("old-name", "avatar", "bio", "district");
        UserContext.set(7L);

        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(userRepository.update(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserUpdateVO result = userAppService.updateMe(new UpdateUserProfileCommand("new-name", null, null, null));

        assertThat(result.user().nickname()).isEqualTo("new-name");
        assertThat(result.user().avatarUrl()).isEqualTo("avatar");
        assertThat(result.user().bio()).isEqualTo("bio");
        assertThat(result.user().district()).isEqualTo("district");
    }

    private static User user(String nickname, String avatarUrl, String bio, String district) {
        LocalDateTime now = LocalDateTime.now();
        return User.restore(
            7L,
            "openid-7",
            nickname,
            avatarUrl,
            bio,
            "user",
            "User",
            district,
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
