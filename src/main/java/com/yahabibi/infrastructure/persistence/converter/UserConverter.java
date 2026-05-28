package com.yahabibi.infrastructure.persistence.converter;

import com.yahabibi.domain.user.User;
import com.yahabibi.infrastructure.persistence.dataobject.UserDO;

public class UserConverter {

    public User toDomain(UserDO dataObject) {
        if (dataObject == null) {
            return null;
        }
        return User.restore(
            dataObject.getId(),
            dataObject.getWxOpenid(),
            dataObject.getNickname(),
            dataObject.getAvatarUrl(),
            dataObject.getBio(),
            dataObject.getRole(),
            dataObject.getRoleLabel(),
            dataObject.getDistrict(),
            intValue(dataObject.getExp()),
            intValue(dataObject.getLevel()),
            intValue(dataObject.getFollowers()),
            intValue(dataObject.getFollowing()),
            intValue(dataObject.getLikes()),
            intValue(dataObject.getManageCount()),
            intValue(dataObject.getRecommendCount()),
            dataObject.getRecent(),
            dataObject.getDeletionPendingAt(),
            dataObject.getCreatedAt(),
            dataObject.getUpdatedAt()
        );
    }

    public UserDO toDataObject(User user) {
        if (user == null) {
            return null;
        }
        UserDO dataObject = new UserDO();
        dataObject.setId(user.getId());
        dataObject.setWxOpenid(user.getWxOpenid());
        dataObject.setNickname(user.getNickname());
        dataObject.setAvatarUrl(user.getAvatarUrl());
        dataObject.setBio(user.getBio());
        dataObject.setRole(user.getRole());
        dataObject.setRoleLabel(user.getRoleLabel());
        dataObject.setDistrict(user.getDistrict());
        dataObject.setExp(user.getExp());
        dataObject.setLevel(user.getLevel());
        dataObject.setFollowers(user.getFollowers());
        dataObject.setFollowing(user.getFollowing());
        dataObject.setLikes(user.getLikes());
        dataObject.setManageCount(user.getManageCount());
        dataObject.setRecommendCount(user.getRecommendCount());
        dataObject.setRecent(user.getRecent());
        dataObject.setDeletionPendingAt(user.getDeletionPendingAt());
        dataObject.setCreatedAt(user.getCreatedAt());
        dataObject.setUpdatedAt(user.getUpdatedAt());
        return dataObject;
    }

    private static int intValue(Integer value) {
        return value == null ? 0 : value;
    }
}
