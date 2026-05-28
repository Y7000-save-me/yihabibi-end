package com.yahabibi.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.yahabibi.domain.user.User;
import com.yahabibi.domain.user.UserRepository;
import com.yahabibi.domain.account.AccountDeletionRepository;
import com.yahabibi.infrastructure.auth.JwtUtil;
import com.yahabibi.infrastructure.external.WechatGateway;
import com.yahabibi.interfaces.vo.AuthLoginVO;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class AuthAppServiceTests {

    @Test
    void loginCreatesNewUserAndReturnsToken() {
        WechatGateway wechatGateway = mock(WechatGateway.class);
        UserRepository userRepository = mock(UserRepository.class);
        JwtUtil jwtUtil = jwtUtil();
        AuthAppService authAppService = new AuthAppService(
            wechatGateway,
            userRepository,
            mock(AccountDeletionRepository.class),
            jwtUtil
        );

        when(wechatGateway.code2openid("code-001")).thenReturn("openid-001");
        when(userRepository.findByWxOpenid("openid-001")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenReturn(restoredUser(7L, "openid-001"));

        AuthLoginVO login = authAppService.login("code-001");

        assertThat(login.userId()).isEqualTo(7L);
        assertThat(jwtUtil.parseUserId(login.token())).isEqualTo(7L);
        assertThat(login.user().role()).isEqualTo("user");
    }

    private static JwtUtil jwtUtil() {
        JwtUtil jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", "test-jwt-secret-for-yahabibi");
        ReflectionTestUtils.setField(jwtUtil, "expireDays", 30);
        jwtUtil.init();
        return jwtUtil;
    }

    private static User restoredUser(Long id, String openid) {
        LocalDateTime now = LocalDateTime.now();
        return User.restore(
            id,
            openid,
            "",
            "",
            "",
            "user",
            "普通用户",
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
