package com.yahabibi.domain.shared.event;

public class UserLoginEvent extends DomainEvent {

    private final Long userId;

    public UserLoginEvent(Long userId) {
        this.userId = userId;
    }

    public Long getUserId() {
        return userId;
    }
}
