package com.yahabibi.interfaces.assembler;

import com.yahabibi.domain.user.User;
import com.yahabibi.interfaces.vo.UserVO;

public final class UserAssembler {

    private UserAssembler() {
    }

    public static UserVO toVO(User user) {
        if (user == null) {
            return null;
        }
        return new UserVO(
            user.getId(),
            user.getNickname(),
            user.getAvatarUrl(),
            user.getBio(),
            user.getRole(),
            user.getRoleLabel(),
            user.getDistrict(),
            user.getExp(),
            user.getLevel(),
            user.getFollowers(),
            user.getFollowing(),
            user.getLikes(),
            user.getManageCount(),
            user.getRecommendCount(),
            user.getRecent(),
            user.getCreatedAt()
        );
    }
}
