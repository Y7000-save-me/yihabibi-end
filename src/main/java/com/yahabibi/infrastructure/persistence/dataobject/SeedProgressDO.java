package com.yahabibi.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("t_seed_progress")
public class SeedProgressDO {
    @TableId
    private String adcode;
    private String cityName;
    private String province;
    private Integer priority;
    private String status;
    private String keywordsDone;
    private Integer poiCount;
    private Integer restaurantCount;
    private Integer apiCalls;
    private String errorMsg;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
