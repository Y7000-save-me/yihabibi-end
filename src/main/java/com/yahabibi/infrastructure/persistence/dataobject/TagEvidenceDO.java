package com.yahabibi.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("t_tag_evidence")
public class TagEvidenceDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long restaurantId;
    private Long userId;
    private String dimension;
    private String value;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
