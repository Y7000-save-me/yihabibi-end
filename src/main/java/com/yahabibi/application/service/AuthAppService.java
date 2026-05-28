package com.yahabibi.application.service;

import com.yahabibi.domain.account.AccountDeletionRepository;
import com.yahabibi.domain.user.User;
import com.yahabibi.domain.user.UserFactory;
import com.yahabibi.domain.user.UserRepository;
import com.yahabibi.infrastructure.auth.JwtUtil;
import com.yahabibi.infrastructure.external.WechatGateway;
import com.yahabibi.interfaces.assembler.UserAssembler;
import com.yahabibi.interfaces.vo.AuthLoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthAppService {

    private final WechatGateway wechatGateway;
    private final UserRepository userRepository;
    private final AccountDeletionRepository accountDeletionRepository;
    private final JwtUtil jwtUtil;
    private final UserFactory userFactory = new UserFactory();

    @Transactional
    public AuthLoginVO login(String code) {
        String openid = wechatGateway.code2openid(code);
        User user = userRepository.findByWxOpenid(openid)
            .orElseGet(() -> userRepository.save(userFactory.createFromWechat(openid)));

        if (user.hasPendingDeletion()) {
            user.cancelDeletion();
            user = userRepository.update(user);
            accountDeletionRepository.findPendingByUserId(user.getId()).ifPresent(deletion -> {
                deletion.cancel();
                accountDeletionRepository.update(deletion);
            });
        }

        String token = jwtUtil.generateToken(user.getId());
        return new AuthLoginVO(token, user.getId(), UserAssembler.toVO(user));
    }
}
