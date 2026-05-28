package com.yahabibi.domain.user;

public class UserFactory {

    public User createFromWechat(String wxOpenid) {
        return User.createWechatUser(wxOpenid);
    }
}
