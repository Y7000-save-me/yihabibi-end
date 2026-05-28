-- ========================================
-- 伊哈比比（YaHabibi）数据库 DDL
-- MySQL 8.0 / InnoDB / utf8mb4
-- 版本: v2.0
-- 日期: 2026-05-25
-- ========================================

CREATE DATABASE IF NOT EXISTS yahabibi
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE yahabibi;

-- =========================================
-- 1. 用户表
-- =========================================
CREATE TABLE t_user (
    id                  BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '用户ID（主键）',
    wx_openid           VARCHAR(64)     NOT NULL DEFAULT ''      COMMENT '微信openid',
    nickname            VARCHAR(30)     NOT NULL DEFAULT ''      COMMENT '昵称',
    avatar_url          VARCHAR(500)    NOT NULL DEFAULT ''      COMMENT '头像URL',
    bio                 VARCHAR(200)    NOT NULL DEFAULT ''      COMMENT '个人简介',
    role                VARCHAR(20)     NOT NULL DEFAULT 'user'  COMMENT '角色: user/curator/guest',
    role_label          VARCHAR(30)     NOT NULL DEFAULT '普通用户' COMMENT '角色展示标签',
    district            VARCHAR(50)     NOT NULL DEFAULT ''      COMMENT '主理人活动区域',
    exp                 INT             NOT NULL DEFAULT 0       COMMENT '经验值',
    level               INT             NOT NULL DEFAULT 1       COMMENT '等级（由exp计算）',
    followers           INT             NOT NULL DEFAULT 0       COMMENT '粉丝数',
    following           INT             NOT NULL DEFAULT 0       COMMENT '关注数',
    likes               INT             NOT NULL DEFAULT 0       COMMENT '获赞总数',
    manage_count        INT             NOT NULL DEFAULT 0       COMMENT '管理餐厅数（curator专有）',
    recommend_count     INT             NOT NULL DEFAULT 0       COMMENT '推荐数（curator专有）',
    recent              VARCHAR(100)    NOT NULL DEFAULT ''      COMMENT '最近动态（curator专有）',
    deletion_pending_at DATETIME        NULL                     COMMENT '删号申请时间（非空表示有待处理的删号）',
    deleted             TINYINT         NOT NULL DEFAULT 0       COMMENT '逻辑删除: 0=正常, 1=已删除',
    created_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP  COMMENT '注册时间',
    updated_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_wx_openid (wx_openid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';


-- =========================================
-- 2. 餐厅表
-- =========================================
CREATE TABLE t_restaurant (
    id                  BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '餐厅ID（主键）',
    name                VARCHAR(60)     NOT NULL                 COMMENT '餐厅名称',
    province            VARCHAR(20)     NOT NULL DEFAULT ''      COMMENT '省',
    city                VARCHAR(20)     NOT NULL DEFAULT ''      COMMENT '市',
    district            VARCHAR(30)     NOT NULL DEFAULT ''      COMMENT '区',
    address             VARCHAR(100)    NOT NULL DEFAULT ''      COMMENT '详细地址',
    latitude            DECIMAL(10,7)   NULL                     COMMENT '纬度',
    longitude           DECIMAL(10,7)   NULL                     COMMENT '经度',
    avg_price           INT             NOT NULL DEFAULT 0       COMMENT '人均价格（元）',
    intro               VARCHAR(200)    NOT NULL DEFAULT ''      COMMENT '餐厅简介',
    business_status     VARCHAR(20)     NOT NULL DEFAULT '营业中'  COMMENT '营业状态: 营业中/暂停营业/已关闭',
    tags                JSON            NULL                     COMMENT '标签列表 JSON: ["禁酒饮","禁烟","有包厢"]',
    dishes              JSON            NULL                     COMMENT '招牌菜品 JSON: ["手抓饭","烤包子"]',
    cover               VARCHAR(500)    NOT NULL DEFAULT ''      COMMENT '封面图URL',
    hot_discussions     INT             NOT NULL DEFAULT 0       COMMENT '讨论热度（关联笔记数）',
    last_active_at      DATETIME        NULL                     COMMENT '最近活跃时间',
    curator_id          BIGINT          NULL                     COMMENT '维护主理人的用户ID',
    consensus           JSON            NULL                     COMMENT '标签共识 JSON: [{dimension,label,confidence,state}]',
    evidence_summary    VARCHAR(100)    NOT NULL DEFAULT ''      COMMENT '共识贡献摘要文案',
    submitted_by        BIGINT          NULL                     COMMENT '提交者用户ID（UGC新增时）',
    status              VARCHAR(20)     NOT NULL DEFAULT 'pending' COMMENT '审核状态: pending/approved/rejected',
    amap_poi_id         VARCHAR(30)     NULL                     COMMENT '高德POI ID（种子数据关联用）',
    amap_rating         DECIMAL(2,1)    NULL                     COMMENT '高德评分',
    phone               VARCHAR(50)     NOT NULL DEFAULT ''      COMMENT '联系电话',
    cuisine_type        VARCHAR(30)     NOT NULL DEFAULT ''      COMMENT '菜系: 清真菜/兰州拉面/新疆菜/西北菜/清真烧烤',
    halal_confidence    VARCHAR(10)     NOT NULL DEFAULT ''      COMMENT '清真置信度: high/medium（种子数据用）',
    opentime            VARCHAR(100)    NOT NULL DEFAULT ''      COMMENT '营业时间',
    data_source         VARCHAR(20)     NOT NULL DEFAULT 'ugc'   COMMENT '数据来源: amap_seed/ugc/admin',
    deleted             TINYINT         NOT NULL DEFAULT 0       COMMENT '逻辑删除: 0=正常, 1=已删除',
    created_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP  COMMENT '创建时间',
    updated_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_amap_poi_id (amap_poi_id),
    INDEX idx_status (status),
    INDEX idx_hot (hot_discussions DESC),
    INDEX idx_last_active (last_active_at DESC),
    INDEX idx_curator (curator_id),
    INDEX idx_province_city (province, city),
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='餐厅表';


-- =========================================
-- 3. 笔记表
-- =========================================
CREATE TABLE t_post (
    id                      BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '笔记ID（主键）',
    restaurant_id           BIGINT          NOT NULL                 COMMENT '关联餐厅ID',
    author_id               BIGINT          NOT NULL                 COMMENT '作者用户ID',
    type                    VARCHAR(20)     NOT NULL DEFAULT 'review' COMMENT '笔记类型: recommend/review/dish/question/comparison/update',
    title                   VARCHAR(60)     NOT NULL                 COMMENT '标题（≤60字符）',
    summary                 VARCHAR(1000)   NOT NULL                 COMMENT '正文（≤1000字符）',
    images                  JSON            NULL                     COMMENT '图片URL列表 JSON，最多3张',
    cover                   VARCHAR(500)    NOT NULL DEFAULT ''      COMMENT '封面图（自动取images[0]）',
    cover_alt               VARCHAR(500)    NOT NULL DEFAULT ''      COMMENT '备选封面（自动取images[1]）',
    tags                    JSON            NULL                     COMMENT '笔记标签 JSON',
    dishes                  JSON            NULL                     COMMENT '相关菜品 JSON',
    related_restaurant_ids  JSON            NULL                     COMMENT 'PK横评关联餐厅ID列表 JSON',
    likes                   INT             NOT NULL DEFAULT 0       COMMENT '点赞数',
    comment_count           INT             NOT NULL DEFAULT 0       COMMENT '评论数',
    hot_score               INT             NOT NULL DEFAULT 0       COMMENT '热度分（定时计算）',
    pinned                  TINYINT         NOT NULL DEFAULT 0       COMMENT '是否置顶: 0=否, 1=是',
    recommended             TINYINT         NOT NULL DEFAULT 0       COMMENT '是否主理人推荐: 0=否, 1=是',
    status                  VARCHAR(20)     NOT NULL DEFAULT 'approved' COMMENT '审核状态: approved/rejected',
    created_at              DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP  COMMENT '创建时间',
    updated_at              DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_restaurant (restaurant_id),
    INDEX idx_author (author_id),
    INDEX idx_status_hot (status, hot_score DESC),
    INDEX idx_status_time (status, created_at DESC),
    INDEX idx_restaurant_type (restaurant_id, type, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='笔记表';


-- =========================================
-- 4. 评论表
-- =========================================
CREATE TABLE t_post_comment (
    id              BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '评论ID（主键）',
    post_id         BIGINT          NOT NULL                 COMMENT '关联笔记ID',
    author_id       BIGINT          NOT NULL                 COMMENT '评论者用户ID',
    content         VARCHAR(500)    NOT NULL                 COMMENT '评论内容（2~500字符）',
    status          VARCHAR(20)     NOT NULL DEFAULT 'approved' COMMENT '审核状态: approved/rejected',
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP  COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_post (post_id, status, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论表';


-- =========================================
-- 5. 笔记点赞表
-- =========================================
CREATE TABLE t_post_like (
    id              BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '记录ID（主键）',
    post_id         BIGINT          NOT NULL                 COMMENT '笔记ID',
    user_id         BIGINT          NOT NULL                 COMMENT '点赞用户ID',
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP  COMMENT '点赞时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_post_user (post_id, user_id),
    INDEX idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='笔记点赞记录表';


-- =========================================
-- 6. 收藏表
-- =========================================
CREATE TABLE t_favorite (
    id              BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '收藏ID（主键）',
    user_id         BIGINT          NOT NULL                 COMMENT '用户ID',
    restaurant_id   BIGINT          NOT NULL                 COMMENT '餐厅ID',
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP  COMMENT '收藏时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_restaurant (user_id, restaurant_id),
    INDEX idx_user_time (user_id, created_at DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收藏表';


-- =========================================
-- 7. 标签证据表（用户对餐厅标签的投票）
-- =========================================
CREATE TABLE t_tag_evidence (
    id              BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '记录ID（主键）',
    restaurant_id   BIGINT          NOT NULL                 COMMENT '餐厅ID',
    user_id         BIGINT          NOT NULL                 COMMENT '投票用户ID',
    dimension       VARCHAR(30)     NOT NULL                 COMMENT '标签维度: private_room/alcohol_policy/smoking_policy/business_dining/family_dining',
    value           VARCHAR(10)     NOT NULL                 COMMENT '投票值: yes/no',
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP  COMMENT '创建时间',
    updated_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_restaurant_user_dim (restaurant_id, user_id, dimension)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='标签证据表（标签投票）';


-- =========================================
-- 8. 举报表
-- =========================================
CREATE TABLE t_report (
    id              BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '举报ID（主键）',
    reporter_id     BIGINT          NOT NULL                 COMMENT '举报者用户ID',
    target_type     VARCHAR(20)     NOT NULL                 COMMENT '目标类型: post/comment/user/restaurant',
    target_id       BIGINT          NOT NULL                 COMMENT '目标ID',
    reason          VARCHAR(100)    NOT NULL                 COMMENT '举报原因',
    note            VARCHAR(500)    NOT NULL DEFAULT ''      COMMENT '补充说明',
    status          VARCHAR(20)     NOT NULL DEFAULT 'pending' COMMENT '处理状态: pending/resolved/dismissed',
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP  COMMENT '举报时间',
    PRIMARY KEY (id),
    INDEX idx_reporter_time (reporter_id, created_at),
    INDEX idx_target (target_type, target_id, status),
    INDEX idx_status (status, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='举报表';


-- =========================================
-- 9. 账号删除申请表
-- =========================================
CREATE TABLE t_account_deletion (
    id                  BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '记录ID（主键）',
    user_id             BIGINT          NOT NULL                 COMMENT '申请者用户ID',
    requested_at        DATETIME        NOT NULL                 COMMENT '申请时间',
    scheduled_delete_at DATETIME        NOT NULL                 COMMENT '计划执行删除时间（申请后+30天）',
    status              VARCHAR(20)     NOT NULL DEFAULT 'pending' COMMENT '状态: pending/cancelled/executed',
    cancelled_at        DATETIME        NULL                     COMMENT '取消时间（重新登录时自动取消）',
    PRIMARY KEY (id),
    INDEX idx_user_status (user_id, status),
    INDEX idx_scheduled (scheduled_delete_at, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='账号删除申请表';


-- =========================================
-- 10. 种子数据采集进度表（一次性使用，上线后可删除）
-- =========================================
CREATE TABLE t_seed_progress (
    adcode          VARCHAR(6)      NOT NULL                 COMMENT '城市行政区划编码',
    city_name       VARCHAR(30)     NOT NULL                 COMMENT '城市名称',
    province        VARCHAR(20)     NOT NULL                 COMMENT '所属省份',
    priority        TINYINT         NOT NULL DEFAULT 2       COMMENT '采集优先级: 0=最高, 1=高, 2=普通',
    status          VARCHAR(20)     NOT NULL DEFAULT 'pending' COMMENT '状态: pending/in_progress/completed/failed',
    keywords_done   TEXT            NULL                     COMMENT '已完成的关键词（JSON数组）',
    poi_count       INT             NOT NULL DEFAULT 0       COMMENT '该城市采集到的原始POI数',
    restaurant_count INT            NOT NULL DEFAULT 0       COMMENT '过滤后写入的餐厅数',
    api_calls       INT             NOT NULL DEFAULT 0       COMMENT '该城市消耗的API调用次数',
    error_msg       VARCHAR(500)    NOT NULL DEFAULT ''      COMMENT '失败原因',
    started_at      DATETIME        NULL                     COMMENT '开始采集时间',
    completed_at    DATETIME        NULL                     COMMENT '完成时间',
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (adcode)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='种子数据采集进度表';
