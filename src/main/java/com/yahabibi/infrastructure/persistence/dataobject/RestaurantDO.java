package com.yahabibi.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("t_restaurant")
public class RestaurantDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String province;
    private String city;
    private String district;
    private String address;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Integer avgPrice;
    private String intro;
    private String businessStatus;
    private String tags;
    private String dishes;
    private String cover;
    private Integer hotDiscussions;
    private LocalDateTime lastActiveAt;
    private Long curatorId;
    private String consensus;
    private String evidenceSummary;
    private Long submittedBy;
    private String status;
    private String amapPoiId;
    private BigDecimal amapRating;
    private String phone;
    private String cuisineType;
    private String halalConfidence;
    private String opentime;
    private String dataSource;
    @TableLogic
    private Integer deleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
