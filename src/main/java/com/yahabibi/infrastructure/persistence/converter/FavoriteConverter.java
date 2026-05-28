package com.yahabibi.infrastructure.persistence.converter;

import com.yahabibi.domain.favorite.Favorite;
import com.yahabibi.infrastructure.persistence.dataobject.FavoriteDO;

public class FavoriteConverter {

    public Favorite toDomain(FavoriteDO dataObject) {
        if (dataObject == null) {
            return null;
        }
        return Favorite.restore(
            dataObject.getId(),
            dataObject.getUserId(),
            dataObject.getRestaurantId(),
            dataObject.getCreatedAt()
        );
    }

    public FavoriteDO toDataObject(Favorite favorite) {
        if (favorite == null) {
            return null;
        }
        FavoriteDO dataObject = new FavoriteDO();
        dataObject.setId(favorite.getId());
        dataObject.setUserId(favorite.getUserId());
        dataObject.setRestaurantId(favorite.getRestaurantId());
        dataObject.setCreatedAt(favorite.getCreatedAt());
        return dataObject;
    }
}
