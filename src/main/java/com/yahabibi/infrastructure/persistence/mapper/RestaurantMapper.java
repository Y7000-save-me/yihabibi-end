package com.yahabibi.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yahabibi.infrastructure.persistence.dataobject.RestaurantDO;
import org.apache.ibatis.annotations.Select;

public interface RestaurantMapper extends BaseMapper<RestaurantDO> {

    @Select("SELECT EXISTS(SELECT 1 FROM t_restaurant WHERE amap_poi_id = #{poiId})")
    boolean existsByAmapPoiId(String poiId);
}
