package com.yahabibi.domain.user;

import java.time.LocalDateTime;
import lombok.Getter;

@Getter
public class User {

    private Long id;
    private String wxOpenid;
    private String nickname;
    private String avatarUrl;
    private String bio;
    private String role;
    private String roleLabel;
    private String district;
    private int exp;
    private int level;
    private int followers;
    private int following;
    private int likes;
    private int manageCount;
    private int recommendCount;
    private String recent;
    private LocalDateTime deletionPendingAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private User() {
    }

    public static User createWechatUser(String wxOpenid) {
        if (wxOpenid == null || wxOpenid.isBlank()) {
            throw new IllegalArgumentException("WeChat openid cannot be blank");
        }
        User user = new User();
        user.wxOpenid = wxOpenid;
        user.nickname = "";
        user.avatarUrl = "";
        user.bio = "";
        user.role = "user";
        user.roleLabel = "普通用户";
        user.district = "";
        user.exp = 0;
        user.level = 1;
        user.followers = 0;
        user.following = 0;
        user.likes = 0;
        user.manageCount = 0;
        user.recommendCount = 0;
        user.recent = "";
        user.createdAt = LocalDateTime.now();
        user.updatedAt = user.createdAt;
        return user;
    }

    public static User restore(Long id, String wxOpenid, String nickname, String avatarUrl, String bio,
                               String role, String roleLabel, String district, int exp, int level,
                               int followers, int following, int likes, int manageCount, int recommendCount,
                               String recent, LocalDateTime deletionPendingAt, LocalDateTime createdAt,
                               LocalDateTime updatedAt) {
        User user = new User();
        user.id = id;
        user.wxOpenid = wxOpenid;
        user.nickname = valueOrEmpty(nickname);
        user.avatarUrl = valueOrEmpty(avatarUrl);
        user.bio = valueOrEmpty(bio);
        user.role = valueOrDefault(role, "user");
        user.roleLabel = valueOrDefault(roleLabel, "普通用户");
        user.district = valueOrEmpty(district);
        user.exp = Math.max(0, exp);
        user.level = level > 0 ? level : ExpLevel.calculate(user.exp);
        user.followers = Math.max(0, followers);
        user.following = Math.max(0, following);
        user.likes = Math.max(0, likes);
        user.manageCount = Math.max(0, manageCount);
        user.recommendCount = Math.max(0, recommendCount);
        user.recent = valueOrEmpty(recent);
        user.deletionPendingAt = deletionPendingAt;
        user.createdAt = createdAt;
        user.updatedAt = updatedAt;
        return user;
    }

    public void updateProfile(String nickname, String avatarUrl, String bio, String district) {
        this.nickname = valueOrEmpty(nickname);
        this.avatarUrl = valueOrEmpty(avatarUrl);
        this.bio = valueOrEmpty(bio);
        this.district = valueOrEmpty(district);
        this.updatedAt = LocalDateTime.now();
    }

    public void gainExp(int amount) {
        if (amount <= 0) {
            return;
        }
        this.exp += amount;
        this.level = ExpLevel.calculate(this.exp);
        this.updatedAt = LocalDateTime.now();
    }

    public void receiveLike() {
        this.likes++;
        this.updatedAt = LocalDateTime.now();
    }

    public void requestDeletion() {
        this.deletionPendingAt = LocalDateTime.now();
        this.updatedAt = this.deletionPendingAt;
    }

    public void cancelDeletion() {
        this.deletionPendingAt = null;
        this.updatedAt = LocalDateTime.now();
    }

    public boolean hasPendingDeletion() {
        return this.deletionPendingAt != null;
    }

    private static String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }

    private static String valueOrDefault(String value, String defaultValue) {
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
