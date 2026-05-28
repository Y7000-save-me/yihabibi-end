package com.yahabibi.infrastructure.persistence.converter;

import com.yahabibi.domain.restaurant.TagEvidence;
import com.yahabibi.infrastructure.persistence.dataobject.TagEvidenceDO;

public class TagEvidenceConverter {

    public TagEvidence toDomain(TagEvidenceDO dataObject) {
        if (dataObject == null) {
            return null;
        }
        return TagEvidence.restore(
            dataObject.getId(),
            dataObject.getRestaurantId(),
            dataObject.getUserId(),
            dataObject.getDimension(),
            dataObject.getValue(),
            dataObject.getCreatedAt(),
            dataObject.getUpdatedAt()
        );
    }

    public TagEvidenceDO toDataObject(TagEvidence evidence) {
        if (evidence == null) {
            return null;
        }
        TagEvidenceDO dataObject = new TagEvidenceDO();
        dataObject.setId(evidence.getId());
        dataObject.setRestaurantId(evidence.getRestaurantId());
        dataObject.setUserId(evidence.getUserId());
        dataObject.setDimension(evidence.getDimension());
        dataObject.setValue(evidence.getValue());
        dataObject.setCreatedAt(evidence.getCreatedAt());
        dataObject.setUpdatedAt(evidence.getUpdatedAt());
        return dataObject;
    }
}
