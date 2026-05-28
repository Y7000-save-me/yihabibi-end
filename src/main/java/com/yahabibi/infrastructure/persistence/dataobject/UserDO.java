package com.yahabibi.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("t_user")
public class UserDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String wxOpenid;
    private String nickname;
    private String avatarUrl;
    private String bio;
    private String role;
    private String roleLabel;
    private String district;
    private Integer exp;
    private Integer level;
    private Integer followers;
    private Integer following;
    private Integer likes;
    private Integer manageCount;
    private Integer recommendCount;
    private String recent;
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private LocalDateTime deletionPendingAt;
    @TableLogic
    private Integer deleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
