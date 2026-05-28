package com.yahabibi.domain.shared.event;

public class TagEvidenceSubmittedEvent extends DomainEvent {

    private final Long restaurantId;

    public TagEvidenceSubmittedEvent(Long restaurantId) {
        this.restaurantId = restaurantId;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }
}
