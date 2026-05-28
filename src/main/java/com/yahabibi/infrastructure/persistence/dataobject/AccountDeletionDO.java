package com.yahabibi.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("t_account_deletion")
public class AccountDeletionDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private LocalDateTime requestedAt;
    private LocalDateTime scheduledDeleteAt;
    private String status;
    private LocalDateTime cancelledAt;
}
