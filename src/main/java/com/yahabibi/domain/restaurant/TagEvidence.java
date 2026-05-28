package com.yahabibi.domain.restaurant;

import java.time.LocalDateTime;
import lombok.Getter;

@Getter
public class TagEvidence {

    private Long id;
    private Long restaurantId;
    private Long userId;
    private String dimension;
    private String value;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private TagEvidence() {
    }

    public static TagEvidence create(Long restaurantId, Long userId, String dimension, String value) {
        validateVote(restaurantId, userId, dimension, value);
        TagEvidence evidence = new TagEvidence();
        evidence.restaurantId = restaurantId;
        evidence.userId = userId;
        evidence.dimension = dimension;
        evidence.value = value;
        evidence.createdAt = LocalDateTime.now();
        evidence.updatedAt = evidence.createdAt;
        return evidence;
    }

    public static TagEvidence restore(Long id, Long restaurantId, Long userId, String dimension, String value,
                                      LocalDateTime createdAt, LocalDateTime updatedAt) {
        validateVote(restaurantId, userId, dimension, value);
        TagEvidence evidence = new TagEvidence();
        evidence.id = id;
        evidence.restaurantId = restaurantId;
        evidence.userId = userId;
        evidence.dimension = dimension;
        evidence.value = value;
        evidence.createdAt = createdAt;
        evidence.updatedAt = updatedAt;
        return evidence;
    }

    public void changeValue(String value) {
        validateVote(this.restaurantId, this.userId, this.dimension, value);
        this.value = value;
        this.updatedAt = LocalDateTime.now();
    }

    private static void validateVote(Long restaurantId, Long userId, String dimension, String value) {
        if (restaurantId == null || userId == null) {
            throw new IllegalArgumentException("Restaurant id and user id are required for tag evidence");
        }
        if (dimension == null || dimension.isBlank()) {
            throw new IllegalArgumentException("Tag evidence dimension cannot be blank");
        }
        if (!"yes".equals(value) && !"no".equals(value)) {
            throw new IllegalArgumentException("Tag evidence value must be yes or no");
        }
    }
}
