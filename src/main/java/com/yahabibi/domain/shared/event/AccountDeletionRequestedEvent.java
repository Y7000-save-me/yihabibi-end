package com.yahabibi.domain.shared.event;

public class AccountDeletionRequestedEvent extends DomainEvent {

    private final Long userId;

    public AccountDeletionRequestedEvent(Long userId) {
        this.userId = userId;
    }

    public Long getUserId() {
        return userId;
    }
}
