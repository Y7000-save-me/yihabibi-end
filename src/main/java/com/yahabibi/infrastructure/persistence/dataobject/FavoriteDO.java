package com.yahabibi.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("t_favorite")
public class FavoriteDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long restaurantId;
    private LocalDateTime createdAt;
}
