package com.yahabibi.domain.restaurant;

import java.util.List;
import java.util.Optional;

public interface TagEvidenceRepository {

    Optional<TagEvidence> findByRestaurantIdAndUserIdAndDimension(Long restaurantId, Long userId, String dimension);

    List<TagEvidence> findByRestaurantId(Long restaurantId);

    List<Long> findRestaurantIdsWithEvidence(int limit);

    TagEvidence save(TagEvidence evidence);

    TagEvidence update(TagEvidence evidence);
}
