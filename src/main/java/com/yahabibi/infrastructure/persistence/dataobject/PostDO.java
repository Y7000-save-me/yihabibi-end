package com.yahabibi.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("t_post")
public class PostDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long restaurantId;
    private Long authorId;
    private String type;
    private String title;
    private String summary;
    private String images;
    private String cover;
    private String coverAlt;
    private String tags;
    private String dishes;
    private String relatedRestaurantIds;
    private Integer likes;
    private Integer commentCount;
    private Integer hotScore;
    private Integer pinned;
    private Integer recommended;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
