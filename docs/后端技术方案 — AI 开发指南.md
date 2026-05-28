# 后端技术方案 — AI 开发指南

> **版本**: v2.0   **用途**: 供 AI 阅读并生成代码的技术蓝图   **技术栈**: Java 17 + Spring Boot 3.3.x + MyBatis-Plus 3.5.x + MySQL 8.0 + 阿里云 OSS   **架构风格**: DDD（领域驱动设计）单体应用

---

## 1. 项目初始化

### 1.1 Maven 依赖

```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.3.5</version>
</parent>

<properties>
    <java.version>17</java.version>
    <mybatis-plus.version>3.5.7</mybatis-plus.version>
    <jjwt.version>0.12.6</jjwt.version>
    <knife4j.version>4.5.0</knife4j.version>
    <aliyun-oss.version>3.17.4</aliyun-oss.version>
</properties>

<dependencies>
    <!-- Web -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <!-- Validation -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
    <!-- MySQL -->
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
    </dependency>
    <!-- MyBatis-Plus -->
    <dependency>
        <groupId>com.baomidou</groupId>
        <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
        <version>${mybatis-plus.version}</version>
    </dependency>
    <!-- JWT -->
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-api</artifactId>
        <version>${jjwt.version}</version>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-impl</artifactId>
        <version>${jjwt.version}</version>
        <scope>runtime</scope>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-jackson</artifactId>
        <version>${jjwt.version}</version>
        <scope>runtime</scope>
    </dependency>
    <!-- 阿里云 OSS -->
    <dependency>
        <groupId>com.aliyun.oss</groupId>
        <artifactId>aliyun-sdk-oss</artifactId>
        <version>${aliyun-oss.version}</version>
    </dependency>
    <!-- Knife4j API 文档 -->
    <dependency>
        <groupId>com.github.xiaoymin</groupId>
        <artifactId>knife4j-openapi3-jakarta-spring-boot-starter</artifactId>
        <version>${knife4j.version}</version>
    </dependency>
    <!-- Lombok -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
</dependencies>

```

### 1.2 application.yml

```yaml
server:
  port: 8080
  tomcat:
    max-threads: 50

spring:
  application:
    name: yahabibi-server
  profiles:
    active: dev
  datasource:
    url: jdbc:mysql://127.0.0.1:3306/yahabibi?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8mb4&allowPublicKeyRetrieval=true
    username: yahabibi
    password: ${DB_PASSWORD:yahabibi123}
    driver-class-name: com.mysql.cj.jdbc.Driver
    hikari:
      maximum-pool-size: 10
      minimum-idle: 5
      connection-timeout: 30000
  servlet:
    multipart:
      max-file-size: 5MB
      max-request-size: 10MB
  task:
    scheduling:
      pool:
        size: 2

mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true
  global-config:
    db-config:
      id-type: auto
      logic-delete-field: deleted
      logic-delete-value: 1
      logic-not-delete-value: 0
      table-prefix: t_

wechat:
  appid: ${WECHAT_APPID:wxf67a4c5d7f5b1eaa}
  secret: ${WECHAT_SECRET:your_secret}

jwt:
  secret: ${JWT_SECRET:yahabibi-jwt-secret-key-2026-change-me}
  expire-days: 30

oss:
  endpoint: ${OSS_ENDPOINT:oss-cn-hangzhou.aliyuncs.com}
  bucket: ${OSS_BUCKET:yahabibi-img}
  access-key-id: ${OSS_AK}
  access-key-secret: ${OSS_SK}
  cdn-domain: ${OSS_CDN:https://img.yahabibi.cn}

amap:
  key: ${AMAP_KEY:your_amap_key}

springdoc:
  swagger-ui:
    path: /swagger-ui.html
knife4j:
  enable: true
  setting:
    language: zh_cn

```
---

## 2. DDD 分层架构

### 2.1 包结构

```plaintext
com.yahabibi/
├── YahabibiApplication.java
│
├── domain/                         # 领域层 — 核心业务逻辑，不依赖任何框架
│   ├── user/
│   │   ├── User.java              # 聚合根
│   │   ├── UserRepository.java    # 仓储接口（只定义，不实现）
│   │   └── UserFactory.java       # 工厂
│   ├── restaurant/
│   │   ├── Restaurant.java        # 聚合根
│   │   ├── GeoLocation.java       # 值对象
│   │   ├── Consensus.java         # 值对象
│   │   ├── TagEvidence.java       # 实体
│   │   ├── RestaurantRepository.java
│   │   └── ConsensusCalculator.java  # 领域服务
│   ├── content/
│   │   ├── Post.java              # 聚合根
│   │   ├── Comment.java           # 实体
│   │   ├── PostRepository.java
│   │   └── CommentRepository.java
│   ├── favorite/
│   │   ├── Favorite.java
│   │   └── FavoriteRepository.java
│   ├── shared/
│   │   ├── event/                 # 领域事件
│   │   │   ├── DomainEvent.java   # 基类
│   │   │   ├── PostPublishedEvent.java
│   │   │   ├── CommentCreatedEvent.java
│   │   │   └── PostLikedEvent.java
│   │   └── valueobject/
│   │       └── AuditStatus.java   # 枚举：PENDING, APPROVED, REJECTED
│   └── strategy/
│       ├── SortStrategy.java      # 排序策略接口
│       ├── HotSortStrategy.java
│       ├── LatestSortStrategy.java
│       └── DistanceSortStrategy.java
│
├── application/                    # 应用层 — 用例编排，事务边界
│   ├── service/
│   │   ├── AuthAppService.java
│   │   ├── FeedAppService.java
│   │   ├── PostAppService.java
│   │   ├── RestaurantAppService.java
│   │   ├── UserAppService.java
│   │   └── FavoriteAppService.java
│   ├── listener/                  # Spring事件监听（领域事件处理）
│   │   ├── RestaurantHotUpdateListener.java
│   │   └── UserExpUpdateListener.java
│   └── dto/
│       ├── command/               # 写操作命令
│       │   ├── PublishPostCommand.java
│       │   ├── CreateCommentCommand.java
│       │   ├── ApplyRestaurantCommand.java
│       │   ├── SubmitTagEvidenceCommand.java
│       │   └── CreateReportCommand.java
│       └── query/                 # 查询参数
│           ├── FeedQuery.java
│           └── RestaurantSearchQuery.java
│
├── interfaces/                     # 接口层 — HTTP 入口
│   ├── controller/
│   │   ├── AuthController.java
│   │   ├── FeedController.java
│   │   ├── PostController.java
│   │   ├── RestaurantController.java
│   │   ├── UserController.java
│   │   ├── FavoriteController.java
│   │   ├── ReportController.java
│   │   ├── AccountController.java
│   │   ├── UploadController.java
│   │   └── LocationController.java
│   ├── vo/                        # 响应视图对象
│   │   ├── PostVO.java
│   │   ├── RestaurantVO.java
│   │   ├── RestaurantDetailVO.java
│   │   ├── UserVO.java
│   │   ├── CommentVO.java
│   │   ├── FeedVO.java
│   │   └── LocationVO.java
│   └── assembler/                 # 领域对象 → VO 转换
│       ├── PostAssembler.java
│       ├── RestaurantAssembler.java
│       └── UserAssembler.java
│
├── infrastructure/                 # 基础设施层 — 技术实现
│   ├── persistence/
│   │   ├── dataobject/            # 数据库 DO（与表一一对应）
│   │   │   ├── UserDO.java
│   │   │   ├── RestaurantDO.java
│   │   │   ├── PostDO.java
│   │   │   ├── PostCommentDO.java
│   │   │   ├── PostLikeDO.java
│   │   │   ├── FavoriteDO.java
│   │   │   ├── TagEvidenceDO.java
│   │   │   ├── ReportDO.java
│   │   │   └── AccountDeletionDO.java
│   │   ├── mapper/                # MyBatis-Plus Mapper
│   │   │   ├── UserMapper.java
│   │   │   ├── RestaurantMapper.java
│   │   │   ├── PostMapper.java
│   │   │   ├── PostCommentMapper.java
│   │   │   ├── PostLikeMapper.java
│   │   │   ├── FavoriteMapper.java
│   │   │   ├── TagEvidenceMapper.java
│   │   │   ├── ReportMapper.java
│   │   │   └── AccountDeletionMapper.java
│   │   ├── converter/             # DO ↔ Domain 转换器
│   │   │   ├── UserConverter.java
│   │   │   ├── RestaurantConverter.java
│   │   │   └── PostConverter.java
│   │   └── repository/           # 仓储实现
│   │       ├── UserRepositoryImpl.java
│   │       ├── RestaurantRepositoryImpl.java
│   │       ├── PostRepositoryImpl.java
│   │       ├── CommentRepositoryImpl.java
│   │       └── FavoriteRepositoryImpl.java
│   ├── external/                  # 外部服务网关
│   │   ├── WechatGateway.java     # 微信登录 + 内容安全
│   │   ├── OssGateway.java        # OSS 图片上传
│   │   └── AmapGateway.java       # 高德逆地理编码
│   ├── auth/                      # JWT 认证
│   │   ├── JwtUtil.java
│   │   ├── AuthInterceptor.java
│   │   └── UserContext.java
│   ├── config/
│   │   ├── WebMvcConfig.java
│   │   ├── OssConfig.java
│   │   ├── Knife4jConfig.java
│   │   └── JacksonConfig.java
│   └── task/                      # 定时任务
│       ├── HotScoreRefreshTask.java
│       ├── AccountCleanupTask.java
│       └── ConsensusComputeTask.java
│
└── common/                         # 公共工具
    ├── Result.java
    ├── BizException.java
    ├── ErrorCode.java
    ├── GlobalExceptionHandler.java
    └── GeoUtil.java

```

### 2.2 层间依赖规则

```plaintext
interfaces → application → domain ← infrastructure
                              ↑
                              └── infrastructure 实现 domain 定义的接口

```

*   **domain 层不依赖任何其他层**，不依赖 Spring 注解（除少量接口声明）
    
*   **application 层依赖 domain 层**，编排领域对象完成用例
    
*   **infrastructure 层实现 domain 层定义的 Repository 接口**（依赖倒置）
    
*   **interfaces 层调用 application 层**，处理 HTTP 请求/响应
    

---

## 3. 领域层设计

### 3.1 User 聚合根

```java
package com.yahabibi.domain.user;

@Getter
public class User {
    private Long id;
    private String wxOpenid;
    private String nickname;
    private String avatarUrl;
    private String bio;
    private String role;       // user / curator / guest
    private String roleLabel;  // 普通用户 / 杭州主理人 / 游客
    private String district;
    private int exp;
    private int level;
    private int followers;
    private int following;
    private int likes;
    private int manageCount;
    private int recommendCount;
    private String recent;
    private LocalDateTime deletionPendingAt;
    private LocalDateTime createdAt;

    public void gainExp(int amount) {
        this.exp += amount;
        this.level = ExpLevel.calculate(this.exp);
    }

    public void receiveLike() {
        this.likes++;
    }

    public void requestDeletion() {
        this.deletionPendingAt = LocalDateTime.now();
    }

    public void cancelDeletion() {
        this.deletionPendingAt = null;
    }

    public boolean hasPendingDeletion() {
        return this.deletionPendingAt != null;
    }
}

```

### 3.2 ExpLevel 值对象

```java
package com.yahabibi.domain.user;

public class ExpLevel {

    private static final int[ ] THRESHOLDS = {0, 10, 30, 70, 150, 300, 600, 1200};


    public static int calculate(int exp) {
        for (int i = THRESHOLDS.length - 1; i >= 0; i--) {
            if (exp >= THRESHOLDS[i]) return i + 1;
        }
        return 1;
    }
}

```

### 3.3 Restaurant 聚合根

```java
package com.yahabibi.domain.restaurant;

@Getter
public class Restaurant {
    private Long id;
    private String name;
    private String province;
    private String city;
    private String district;
    private String address;
    private GeoLocation location;       // 值对象
    private int avgPrice;
    private String intro;
    private String businessStatus;      // 营业中 / 暂停营业 / 已关闭
    private List<String> tags;
    private List<String> dishes;
    private String cover;
    private int hotDiscussions;
    private LocalDateTime lastActiveAt;
    private Long curatorId;
    private List<Consensus> consensus;  // 值对象列表
    private String evidenceSummary;
    private Long submittedBy;
    private AuditStatus status;         // PENDING / APPROVED / REJECTED
    private LocalDateTime createdAt;

    public void incrementHotDiscussions() {
        this.hotDiscussions++;
        this.lastActiveAt = LocalDateTime.now();
    }

    public void approve() {
        if (this.status != AuditStatus.PENDING) {
            throw new IllegalStateException("只有 pending 状态的餐厅可以审核");
        }
        this.status = AuditStatus.APPROVED;
    }

    public void reject() {
        if (this.status != AuditStatus.PENDING) {
            throw new IllegalStateException("只有 pending 状态的餐厅可以审核");
        }
        this.status = AuditStatus.REJECTED;
    }

    public void updateConsensus(List<Consensus> newConsensus) {
        this.consensus = newConsensus;
    }
}

```

### 3.4 GeoLocation 值对象

```java
package com.yahabibi.domain.restaurant;

public record GeoLocation(BigDecimal latitude, BigDecimal longitude) {

    public int distanceTo(GeoLocation other) {
        return GeoUtil.distanceMeters(
            this.latitude.doubleValue(), this.longitude.doubleValue(),
            other.latitude.doubleValue(), other.longitude.doubleValue()
        );
    }
}

```

### 3.5 Consensus 值对象

```java
package com.yahabibi.domain.restaurant;

public record Consensus(
    String dimension,    // alcohol_policy, smoking_policy, etc.
    String label,        // 禁酒饮, 禁烟, etc.
    double confidence,   // 0.0 ~ 1.0
    String state         // 高共识 / 社区高共识 / 待确认
) {
    public static String computeState(double confidence) {
        if (confidence >= 0.8) return "高共识";
        if (confidence >= 0.6) return "社区高共识";
        return "待确认";
    }
}

```

### 3.6 Post 聚合根

```java
package com.yahabibi.domain.content;

@Getter
public class Post {
    private Long id;
    private Long restaurantId;
    private List<Long> relatedRestaurantIds;
    private Long authorId;
    private String type;        // recommend/review/dish/question/comparison/update
    private String title;
    private String summary;
    private List<String> images;
    private String cover;
    private String coverAlt;
    private List<String> tags;
    private List<String> dishes;
    private int likes;
    private int commentCount;
    private int hotScore;
    private boolean pinned;
    private boolean recommended;
    private AuditStatus status;
    private LocalDateTime createdAt;

    public void receiveLike() {
        this.likes++;
    }

    public void removeLike() {
        if (this.likes > 0) this.likes--;
    }

    public void addComment() {
        this.commentCount++;
    }

    public void refreshHotScore() {
        long hoursAge = ChronoUnit.HOURS.between(createdAt, LocalDateTime.now());
        this.hotScore = Math.max(0, likes * 2 + commentCount * 3 - (int)(hoursAge / 6));
    }

    public static Post create(Long restaurantId, Long authorId, String type,
                              String title, String summary, List<String> images,
                              List<String> tags, List<String> dishes) {
        Post post = new Post();
        post.restaurantId = restaurantId;
        post.authorId = authorId;
        post.type = (type == null || type.isBlank()) ? "review" : type;
        post.title = title;
        post.summary = summary;
        post.images = images;
        post.cover = (images != null && !images.isEmpty()) ? images.get(0) : "";
        post.coverAlt = (images != null && images.size() > 1) ? images.get(1) : "";
        post.tags = tags;
        post.dishes = dishes;
        post.likes = 0;
        post.commentCount = 0;
        post.hotScore = 0;
        post.pinned = false;
        post.recommended = false;
        post.status = AuditStatus.APPROVED;
        post.createdAt = LocalDateTime.now();
        return post;
    }
}

```

### 3.7 领域事件

```java
package com.yahabibi.domain.shared.event;

public abstract class DomainEvent {
    private final LocalDateTime occurredAt = LocalDateTime.now();
    public LocalDateTime getOccurredAt() { return occurredAt; }
}

public class PostPublishedEvent extends DomainEvent {
    private final Long postId;
    private final Long restaurantId;
    private final Long authorId;
    // constructor + getters
}

public class CommentCreatedEvent extends DomainEvent {
    private final Long commentId;
    private final Long postId;
    private final Long authorId;
    // constructor + getters
}

public class PostLikedEvent extends DomainEvent {
    private final Long postId;
    private final Long userId;
    private final Long postAuthorId;
    private final boolean liked; // true=点赞, false=取消
    // constructor + getters
}

```

### 3.8 排序策略

```java
package com.yahabibi.domain.strategy;

public interface SortStrategy<T> {
    String name();
    List<T> sort(List<T> items, Object context);
}

// 餐厅距离排序实现
public class DistanceSortStrategy implements SortStrategy<Restaurant> {
    @Override
    public String name() { return "distance"; }

    @Override
    public List<Restaurant> sort(List<Restaurant> items, Object context) {
        GeoLocation userLocation = (GeoLocation) context;
        return items.stream()
            .sorted(Comparator.comparingInt(r -> r.getLocation().distanceTo(userLocation)))
            .toList();
    }
}

```

### 3.9 ConsensusCalculator 领域服务

```java
package com.yahabibi.domain.restaurant;

public class ConsensusCalculator {

    private static final Map<String, String> DIMENSION_LABELS = Map.of(
        "alcohol_policy", "禁酒饮",
        "smoking_policy", "禁烟",
        "private_room", "有包厢",
        "business_dining", "适合商务接待",
        "family_dining", "适合家庭聚餐"
    );

    public List<Consensus> compute(List<TagEvidence> evidences) {
        Map<String, List<TagEvidence>> byDimension = evidences.stream()
            .collect(Collectors.groupingBy(TagEvidence::getDimension));

        List<Consensus> result = new ArrayList<>();
        for (var entry : byDimension.entrySet()) {
            String dim = entry.getKey();
            List<TagEvidence> votes = entry.getValue();
            long yesCount = votes.stream().filter(v -> "yes".equals(v.getValue())).count();
            long total = votes.size();
            double confidence = (double) yesCount / total;
            String state = Consensus.computeState(confidence);
            String label = DIMENSION_LABELS.getOrDefault(dim, dim);
            result.add(new Consensus(dim, label, confidence, state));
        }
        return result;
    }
}

```
---

## 4. 应用层设计

### 4.1 AuthAppService

```java
package com.yahabibi.application.service;

@Service
@RequiredArgsConstructor
public class AuthAppService {

    private final WechatGateway wechatGateway;
    private final UserRepository userRepository;
    private final UserFactory userFactory;
    private final JwtUtil jwtUtil;

    @Transactional
    public LoginVO login(String code) {
        // 1. 微信 code 换 openid
        String openid = wechatGateway.code2openid(code);

        // 2. 查询/创建用户
        User user = userRepository.findByWxOpenid(openid)
            .orElseGet(() -> {
                User newUser = userFactory.createFromWechat(openid);
                userRepository.save(newUser);
                return newUser;
            });

        // 3. 检查并取消删号申请
        if (user.hasPendingDeletion()) {
            user.cancelDeletion();
            userRepository.save(user);
            // 同时更新 account_deletions 表
        }

        // 4. 签发 JWT
        String token = jwtUtil.generateToken(user.getId());

        return new LoginVO(token, user.getId(), UserAssembler.toVO(user));
    }
}

```

### 4.2 PostAppService

```java
package com.yahabibi.application.service;

@Service
@RequiredArgsConstructor
public class PostAppService {

    private final PostRepository postRepository;
    private final RestaurantRepository restaurantRepository;
    private final WechatGateway wechatGateway;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public Long publishPost(PublishPostCommand cmd, Long currentUserId) {
        // 1. 内容安全检测
        wechatGateway.checkText(cmd.title(), currentUserId.toString());
        wechatGateway.checkText(cmd.summary(), currentUserId.toString());
        if (cmd.images() != null) {
            cmd.images().forEach(wechatGateway::checkImage);
        }

        // 2. 校验餐厅存在
        Restaurant restaurant = restaurantRepository.findById(cmd.restaurantId())
            .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND, "餐厅不存在"));

        // 3. 创建领域对象
        Post post = Post.create(
            cmd.restaurantId(), currentUserId, cmd.type(),
            cmd.title(), cmd.summary(), cmd.images(),
            cmd.tags(), cmd.dishes()
        );

        // 4. 持久化
        postRepository.save(post);

        // 5. 发布领域事件
        eventPublisher.publishEvent(
            new PostPublishedEvent(post.getId(), post.getRestaurantId(), currentUserId)
        );

        return post.getId();
    }

    public FeedVO getFeed(FeedQuery query) {
        List<Post> posts = postRepository.findApprovedPosts(query.sort(), query.skip(), query.limit());

        // 批量查询关联数据
        Set<Long> restaurantIds = posts.stream().map(Post::getRestaurantId).collect(Collectors.toSet());
        Set<Long> authorIds = posts.stream().map(Post::getAuthorId).collect(Collectors.toSet());

        Map<Long, Restaurant> restaurantMap = restaurantRepository.findByIds(restaurantIds);
        Map<Long, User> userMap = userRepository.findByIds(authorIds);

        List<PostVO> postVOs = posts.stream()
            .map(p -> PostAssembler.toVO(p, restaurantMap.get(p.getRestaurantId()), userMap.get(p.getAuthorId())))
            .toList();

        List<UserVO> curators = null;
        if (query.includeCurators()) {
            curators = userRepository.findTopCurators(5).stream()
                .map(UserAssembler::toVO)
                .toList();
        }

        return new FeedVO(postVOs, curators);
    }
}

```

### 4.3 事件监听器

```java
package com.yahabibi.application.listener;

@Component
@RequiredArgsConstructor
public class RestaurantHotUpdateListener {

    private final RestaurantRepository restaurantRepository;

    @EventListener
    @Transactional
    public void onPostPublished(PostPublishedEvent event) {
        Restaurant restaurant = restaurantRepository.findById(event.getRestaurantId())
            .orElseReturn(null);
        if (restaurant != null) {
            restaurant.incrementHotDiscussions();
            restaurantRepository.save(restaurant);
        }
    }
}

@Component
@RequiredArgsConstructor
public class UserExpUpdateListener {

    private final UserRepository userRepository;

    @EventListener
    @Transactional
    public void onPostPublished(PostPublishedEvent event) {
        User author = userRepository.findById(event.getAuthorId()).orElse(null);
        if (author != null) {
            author.gainExp(3);
            userRepository.save(author);
        }
    }

    @EventListener
    @Transactional
    public void onCommentCreated(CommentCreatedEvent event) {
        User author = userRepository.findById(event.getAuthorId()).orElse(null);
        if (author != null) {
            author.gainExp(1);
            userRepository.save(author);
        }
    }
}

```

### 4.4 Command 对象

```java
package com.yahabibi.application.dto.command;

public record PublishPostCommand(
    @NotNull Long restaurantId,
    String type,
    @NotBlank @Size(max = 60) String title,
    @NotBlank @Size(max = 1000) String summary,
    @Size(max = 3) List<String> images,
    List<String> tags,
    List<String> dishes
) {}

public record CreateCommentCommand(
    @NotNull Long postId,
    @NotBlank @Size(min = 2, max = 500) String content
) {}

public record ApplyRestaurantCommand(
    @NotBlank @Size(max = 30) String name,
    @NotBlank String district,
    @Size(max = 100) String address,
    @Size(max = 200) String intro,
    Integer avgPrice
) {}

public record SubmitTagEvidenceCommand(
    @NotNull Long restaurantId,
    @NotBlank String dimension,
    @NotBlank String value
) {}

public record CreateReportCommand(
    @NotBlank String targetType,
    @NotNull Long targetId,
    @NotBlank String reason,
    @Size(max = 500) String note
) {}

```
---

## 5. 接口层设计

### 5.1 统一响应

```java
package com.yahabibi.common;

public record Result<T>(int code, String message, T data) {
    public static <T> Result<T> ok(T data) {
        return new Result<>(0, "ok", data);
    }
    public static Result<Void> ok() {
        return new Result<>(0, "ok", null);
    }
    public static Result<Void> error(int code, String message) {
        return new Result<>(code, message, null);
    }
}

```

### 5.2 错误码

```java
package com.yahabibi.common;

public interface ErrorCode {
    int UNAUTHORIZED    = 401;
    int FORBIDDEN       = 403;
    int NOT_FOUND       = 404;
    int BAD_REQUEST     = 400;
    int CONTENT_BLOCKED = 4001;
    int DUPLICATE       = 4002;
    int RATE_LIMITED    = 4003;
    int ALREADY_EXISTS  = 4004;
}

```

### 5.3 全局异常处理

```java
package com.yahabibi.common;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(BizException.class)
    public Result<Void> handleBiz(BizException e) {
        return Result.error(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValidation(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
            .map(f -> f.getField() + ": " + f.getDefaultMessage())
            .collect(Collectors.joining("; "));
        return Result.error(400, msg);
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleGeneral(Exception e) {
        log.error("Unhandled exception", e);
        return Result.error(500, "服务器内部错误");
    }
}

```

### 5.4 Controller 示例

```java
package com.yahabibi.interfaces.controller;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class FeedController {

    private final FeedAppService feedAppService;

    @GetMapping("/feed")
    public Result<FeedVO> getFeed(
            @RequestParam(defaultValue = "hot") String sort,
            @RequestParam(defaultValue = "20") @Max(50) int limit,
            @RequestParam(defaultValue = "0") int skip,
            @RequestParam(defaultValue = "false") boolean includeCurators) {
        FeedQuery query = new FeedQuery(sort, limit, skip, includeCurators);
        return Result.ok(feedAppService.getFeed(query));
    }
}

@RestController
@RequestMapping("/api/v1/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostAppService postAppService;

    @PostMapping
    public Result<Map<String, Long>> createPost(@RequestBody @Valid PublishPostCommand cmd) {
        Long userId = UserContext.require();
        Long postId = postAppService.publishPost(cmd, userId);
        return Result.ok(Map.of("postId", postId));
    }

    @GetMapping("/{postId}")
    public Result<PostDetailVO> getPostDetail(@PathVariable Long postId) {
        return Result.ok(postAppService.getPostDetail(postId, UserContext.get()));
    }

    @PostMapping("/{postId}/comments")
    public Result<Map<String, Long>> createComment(
            @PathVariable Long postId,
            @RequestBody @Valid CreateCommentCommand cmd) {
        Long userId = UserContext.require();
        Long commentId = postAppService.createComment(postId, cmd, userId);
        return Result.ok(Map.of("commentId", commentId));
    }

    @PostMapping("/{postId}/like")
    public Result<Map<String, Boolean>> toggleLike(@PathVariable Long postId) {
        Long userId = UserContext.require();
        boolean liked = postAppService.toggleLike(postId, userId);
        return Result.ok(Map.of("liked", liked));
    }
}

@RestController
@RequestMapping("/api/v1/restaurants")
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantAppService restaurantAppService;

    @GetMapping("/search")
    public Result<Map<String, Object>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) List<String> filters,
            @RequestParam(defaultValue = "active") String sort,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude) {
        RestaurantSearchQuery query = new RestaurantSearchQuery(
            keyword, filters, sort, latitude, longitude);
        return Result.ok(Map.of("restaurants", restaurantAppService.search(query)));
    }

    @GetMapping("/{restaurantId}")
    public Result<RestaurantDetailVO> getDetail(
            @PathVariable Long restaurantId,
            @RequestParam(defaultValue = "latest") String sort) {
        return Result.ok(restaurantAppService.getDetail(restaurantId, sort, UserContext.get()));
    }

    @PostMapping
    public Result<Map<String, Long>> applyRestaurant(@RequestBody @Valid ApplyRestaurantCommand cmd) {
        Long userId = UserContext.require();
        Long id = restaurantAppService.applyRestaurant(cmd, userId);
        return Result.ok(Map.of("restaurantId", id));
    }

    @PostMapping("/{restaurantId}/tag-evidence")
    public Result<Map<String, Boolean>> submitEvidence(
            @PathVariable Long restaurantId,
            @RequestBody @Valid SubmitTagEvidenceCommand cmd) {
        Long userId = UserContext.require();
        boolean updated = restaurantAppService.submitTagEvidence(restaurantId, cmd, userId);
        return Result.ok(Map.of("updated", updated));
    }
}

```
---

## 6. 基础设施层设计

### 6.1 DO（数据库对象）示例

```java
package com.yahabibi.infrastructure.persistence.dataobject;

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
    private LocalDateTime deletionPendingAt;
    @TableLogic
    private Integer deleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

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
    private String tags;           // JSON string: ["禁酒饮","禁烟"]
    private String dishes;         // JSON string
    private String cover;
    private Integer hotDiscussions;
    private LocalDateTime lastActiveAt;
    private Long curatorId;
    private String consensus;      // JSON string
    private String evidenceSummary;
    private Long submittedBy;
    private String status;         // pending / approved / rejected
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
    private String images;              // JSON string
    private String cover;
    private String coverAlt;
    private String tags;                // JSON string
    private String dishes;              // JSON string
    private String relatedRestaurantIds; // JSON string
    private Integer likes;
    private Integer commentCount;
    private Integer hotScore;
    private Integer pinned;             // 0/1
    private Integer recommended;        // 0/1
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

```

### 6.2 Mapper 接口

```java
package com.yahabibi.infrastructure.persistence.mapper;

@Mapper
public interface UserMapper extends BaseMapper<UserDO> {

    @Select("SELECT * FROM t_user WHERE wx_openid = #{openid} AND deleted = 0")
    UserDO selectByOpenid(String openid);

    @Select("SELECT * FROM t_user WHERE role = 'curator' AND deleted = 0 ORDER BY exp DESC LIMIT #{limit}")
    List<UserDO> selectTopCurators(int limit);
}

@Mapper
public interface PostMapper extends BaseMapper<PostDO> {

    @Update("UPDATE t_post SET hot_score = GREATEST(0, likes * 2 + comment_count * 3 - TIMESTAMPDIFF(HOUR, created_at, NOW()) / 6) WHERE status = 'approved'")
    void batchUpdateHotScore();
}

@Mapper
public interface RestaurantMapper extends BaseMapper<RestaurantDO> {

    @Select("SELECT EXISTS(SELECT 1 FROM t_restaurant WHERE amap_poi_id = #{poiId})")
    boolean existsByAmapPoiId(String poiId);
}

```

### 6.3 仓储实现

```java
package com.yahabibi.infrastructure.persistence.repository;

@Repository
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {

    private final UserMapper userMapper;
    private final UserConverter converter;

    @Override
    public Optional<User> findByWxOpenid(String openid) {
        UserDO userDO = userMapper.selectByOpenid(openid);
        return Optional.ofNullable(userDO).map(converter::toDomain);
    }

    @Override
    public Optional<User> findById(Long id) {
        UserDO userDO = userMapper.selectById(id);
        return Optional.ofNullable(userDO).map(converter::toDomain);
    }

    @Override
    public Map<Long, User> findByIds(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) return Map.of();
        List<UserDO> list = userMapper.selectBatchIds(ids);
        return list.stream().collect(Collectors.toMap(UserDO::getId, converter::toDomain));
    }

    @Override
    public void save(User user) {
        UserDO userDO = converter.toDO(user);
        if (user.getId() == null) {
            userMapper.insert(userDO);
            // 回填 ID 到领域对象（通过反射或 setter）
        } else {
            userMapper.updateById(userDO);
        }
    }

    @Override
    public List<User> findTopCurators(int limit) {
        return userMapper.selectTopCurators(limit).stream()
            .map(converter::toDomain)
            .toList();
    }
}

```

### 6.4 DO ↔ Domain 转换

```java
package com.yahabibi.infrastructure.persistence.converter;

@Component
public class UserConverter {

    public User toDomain(UserDO userDO) {
        // 使用反射或 Builder 构造领域对象
        // 注意：领域对象没有公开 setter，通过构造器或工厂方法创建
        return User.reconstitute(
            userDO.getId(),
            userDO.getWxOpenid(),
            userDO.getNickname(),
            userDO.getAvatarUrl(),
            userDO.getBio(),
            userDO.getRole(),
            userDO.getRoleLabel(),
            userDO.getDistrict(),
            userDO.getExp(),
            userDO.getLevel(),
            userDO.getFollowers(),
            userDO.getFollowing(),
            userDO.getLikes(),
            userDO.getManageCount(),
            userDO.getRecommendCount(),
            userDO.getRecent(),
            userDO.getDeletionPendingAt(),
            userDO.getCreatedAt()
        );
    }

    public UserDO toDO(User user) {
        UserDO userDO = new UserDO();
        userDO.setId(user.getId());
        userDO.setWxOpenid(user.getWxOpenid());
        userDO.setNickname(user.getNickname());
        userDO.setAvatarUrl(user.getAvatarUrl());
        userDO.setBio(user.getBio());
        userDO.setRole(user.getRole());
        userDO.setRoleLabel(user.getRoleLabel());
        userDO.setDistrict(user.getDistrict());
        userDO.setExp(user.getExp());
        userDO.setLevel(user.getLevel());
        userDO.setFollowers(user.getFollowers());
        userDO.setFollowing(user.getFollowing());
        userDO.setLikes(user.getLikes());
        userDO.setManageCount(user.getManageCount());
        userDO.setRecommendCount(user.getRecommendCount());
        userDO.setRecent(user.getRecent());
        userDO.setDeletionPendingAt(user.getDeletionPendingAt());
        userDO.setCreatedAt(user.getCreatedAt());
        return userDO;
    }
}

```

### 6.5 外部服务网关

```java
package com.yahabibi.infrastructure.external;

@Service
@Slf4j
public class WechatGateway {

    @Value("${wechat.appid}")
    private String appId;

    @Value("${wechat.secret}")
    private String appSecret;

    private final RestTemplate restTemplate = new RestTemplate();
    private String accessToken;
    private long tokenExpireAt;

    /**
     * 微信 code 换 openid
     */
    public String code2openid(String code) {
        String url = "https://api.weixin.qq.com/sns/jscode2session"
            + "?appid=" + appId
            + "&secret=" + appSecret
            + "&js_code=" + code
            + "&grant_type=authorization_code";
        Map<String, Object> resp = restTemplate.getForObject(url, Map.class);
        if (resp == null || resp.containsKey("errcode")) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "微信登录失败");
        }
        return (String) resp.get("openid");
    }

    /**
     * 文本安全检测 — 微信 msgSecCheck v2（免费）
     */
    public void checkText(String text, String openid) {
        String token = getAccessToken();
        String url = "https://api.weixin.qq.com/wxa/msg\_sec\_check?access\_token=" + token;
        Map<String, Object> body = Map.of(
            "version", 2, "scene", 2, "openid", openid, "content", text
        );
        Map<String, Object> resp = restTemplate.postForObject(url, body, Map.class);
        Map<String, Object> result = (Map<String, Object>) resp.get("result");
        if (result != null && "risky".equals(result.get("suggest"))) {
            throw new BizException(ErrorCode.CONTENT_BLOCKED, "内容包含敏感信息");
        }
    }

    /**
     * 图片安全检测 — 微信 imgSecCheck（免费）
     */
    public void checkImage(String imageUrl) {
        String token = getAccessToken();
        String url = "https://api.weixin.qq.com/wxa/img\_sec\_check?access\_token=" + token;

        byte[ ] imageBytes = restTemplate.getForObject(imageUrl, byte[ ].class);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        MultiValueMap<String, Object> bodyMap = new LinkedMultiValueMap<>();
        bodyMap.add("media", new ByteArrayResource(imageBytes) {
            @Override public String getFilename() { return "image.jpg"; }
        });
        HttpEntity<MultiValueMap<String, Object>> entity = new HttpEntity<>(bodyMap, headers);
        Map<String, Object> resp = restTemplate.postForObject(url, entity, Map.class);
        int errcode = (int) resp.getOrDefault("errcode", 0);
        if (errcode == 87014) {
            throw new BizException(ErrorCode.CONTENT_BLOCKED, "图片包含敏感内容");
        }
    }

    private synchronized String getAccessToken() {
        if (accessToken != null && System.currentTimeMillis() < tokenExpireAt - 300_000) {
            return accessToken;
        }
        String url = "https://api.weixin.qq.com/cgi-bin/token"
            + "?grant_type=client_credential&appid=" + appId + "&secret=" + appSecret;
        Map<String, Object> resp = restTemplate.getForObject(url, Map.class);
        accessToken = (String) resp.get("access_token");
        int expiresIn = (int) resp.get("expires_in");
        tokenExpireAt = System.currentTimeMillis() + expiresIn * 1000L;
        return accessToken;
    }
}

@Service
public class OssGateway {

    private final OSS ossClient;
    private final String bucket;
    private final String cdnDomain;

    public OssGateway(@Value("${oss.endpoint}") String endpoint,
                      @Value("${oss.access-key-id}") String ak,
                      @Value("${oss.access-key-secret}") String sk,
                      @Value("${oss.bucket}") String bucket,
                      @Value("${oss.cdn-domain}") String cdnDomain) {
        this.ossClient = new OSSClientBuilder().build(endpoint, ak, sk);
        this.bucket = bucket;
        this.cdnDomain = cdnDomain;
    }

    public String upload(MultipartFile file) throws IOException {
        String ext = getExtension(file.getOriginalFilename());
        validateFile(ext, file.getSize());
        String key = "yahabibi/images/"
            + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
            + "/" + UUID.randomUUID() + "." + ext;
        ossClient.putObject(bucket, key, file.getInputStream());
        return cdnDomain + "/" + key;
    }

    private void validateFile(String ext, long size) {
        Set<String> allowed = Set.of("jpg", "jpeg", "png", "webp", "gif");
        if (!allowed.contains(ext.toLowerCase())) {
            throw new BizException(ErrorCode.BAD_REQUEST, "不支持的文件类型");
        }
        if (size > 5 * 1024 * 1024) {
            throw new BizException(ErrorCode.BAD_REQUEST, "文件大小不能超过5MB");
        }
    }

    private String getExtension(String filename) {
        if (filename == null) return "jpg";
        int dot = filename.lastIndexOf('.');
        return dot > 0 ? filename.substring(dot + 1) : "jpg";
    }
}

@Service
public class AmapGateway {

    @Value("${amap.key}")
    private String amapKey;
    private final RestTemplate restTemplate = new RestTemplate();

    public LocationVO reverseGeocode(double lat, double lng) {
        String url = "https://restapi.amap.com/v3/geocode/regeo"
            + "?location=" + lng + "," + lat
            + "&key=" + amapKey + "&extensions=base";
        Map<String, Object> resp = restTemplate.getForObject(url, Map.class);
        // 解析 regeocode.addressComponent
        Map<String, Object> regeocode = (Map<String, Object>) resp.get("regeocode");
        Map<String, Object> component = (Map<String, Object>) regeocode.get("addressComponent");
        return new LocationVO(
            (String) component.get("district"),
            (String) component.get("city"),
            (String) component.get("district"),
            (String) component.get("province"),
            (String) regeocode.get("formatted_address"),
            lat, lng, "wechat_gps", "amap"
        );
    }
}

```

### 6.6 JWT 工具

```java
package com.yahabibi.infrastructure.auth;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expire-days}")
    private int expireDays;

    private SecretKey key;

    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(Long userId) {
        return Jwts.builder()
            .subject(userId.toString())
            .issuedAt(new Date())
            .expiration(Date.from(Instant.now().plus(expireDays, ChronoUnit.DAYS)))
            .signWith(key)
            .compact();
    }

    public Long parseUserId(String token) {
        try {
            String subject = Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token).getPayload().getSubject();
            return Long.parseLong(subject);
        } catch (Exception e) {
            return null;
        }
    }
}

```

### 6.7 认证拦截器 + UserContext

```java
package com.yahabibi.infrastructure.auth;

@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler) {
        String auth = req.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            Long userId = jwtUtil.parseUserId(auth.substring(7));
            if (userId != null) {
                UserContext.set(userId);
            }
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest req, HttpServletResponse resp, Object handler, Exception ex) {
        UserContext.clear();
    }
}

public class UserContext {
    private static final ThreadLocal<Long> HOLDER = new ThreadLocal<>();

    public static void set(Long userId) { HOLDER.set(userId); }
    public static Long get() { return HOLDER.get(); }
    public static void clear() { HOLDER.remove(); }

    public static Long require() {
        Long userId = HOLDER.get();
        if (userId == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "请先登录");
        }
        return userId;
    }
}

```

### 6.8 WebMvc 配置

```java
package com.yahabibi.infrastructure.config;

@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
            .allowedOrigins("*")
            .allowedMethods("GET", "POST", "PUT", "DELETE")
            .allowedHeaders("*");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
            .addPathPatterns("/api/**")
            .excludePathPatterns("/api/v1/auth/login");
    }
}

```

### 6.9 Jackson 配置（时间戳序列化）

```java
package com.yahabibi.infrastructure.config;

@Configuration
public class JacksonConfig {
    @Bean
    public Jackson2ObjectMapperBuilderCustomizer customizer() {
        return builder -> {
            builder.serializerByType(LocalDateTime.class, new JsonSerializer<LocalDateTime>() {
                @Override
                public void serialize(LocalDateTime value, JsonGenerator gen, SerializerProvider sp) throws IOException {
                    gen.writeNumber(value.atZone(ZoneId.of("Asia/Shanghai")).toInstant().toEpochMilli());
                }
            });
        };
    }
}

```

### 6.10 定时任务

```java
package com.yahabibi.infrastructure.task;

@Component
@RequiredArgsConstructor
@Slf4j
public class HotScoreRefreshTask {

    private final PostMapper postMapper;

    @Scheduled(cron = "0 0 * * * ?")
    public void refreshHotScores() {
        postMapper.batchUpdateHotScore();
        log.info("HotScore 刷新完成");
    }
}

@Component
@RequiredArgsConstructor
@Slf4j
public class AccountCleanupTask {

    private final AccountDeletionMapper deletionMapper;
    private final UserMapper userMapper;
    private final PostMapper postMapper;
    private final FavoriteMapper favoriteMapper;

    @Scheduled(cron = "0 0 3 * * ?")
    @Transactional
    public void cleanExpiredAccounts() {
        // 1. 查询 scheduled_delete_at < NOW() AND status='pending'
        // 2. 逐个执行：
        //    - user.deleted = 1
        //    - post.status = 'rejected' WHERE author_id = ?
        //    - DELETE FROM t_favorite WHERE user_id = ?
        //    - account_deletion.status = 'executed'
    }
}

@Component
@RequiredArgsConstructor
public class ConsensusComputeTask {

    private final TagEvidenceMapper evidenceMapper;
    private final RestaurantMapper restaurantMapper;
    private final ConsensusCalculator calculator;

    @Scheduled(cron = "0 0 4 * * ?")
    public void computeAllConsensus() {
        // 1. SELECT DISTINCT restaurant_id FROM t_tag_evidence
        // 2. 对每个餐厅：
        //    - 查询所有 evidence
        //    - calculator.compute(evidences)
        //    - 更新 restaurant.consensus JSON
    }
}

```
---

## 7. 公共工具

### 7.1 距离计算

```java
package com.yahabibi.common;

public class GeoUtil {
    private static final double R = 6371000; // 地球半径（米）

    public static int distanceMeters(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                 + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                 * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return (int) Math.round(R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a)));
    }

    public static String formatDistance(int meters) {
        if (meters < 1000) return meters + "m";
        return String.format("%.1fkm", meters / 1000.0);
    }
}

```

### 7.2 BizException

```java
package com.yahabibi.common;

@Getter
public class BizException extends RuntimeException {
    private final int code;

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }
}

```
---

## 8. 关键设计决策

### 8.1 为什么用 DDD 但保持单体

*   业务复杂度中等，DDD 带来的清晰边界有价值
    
*   但团队规模小、流量低，微服务的运维复杂度不值得
    
*   单体 + DDD 分层 = 清晰架构 + 低运维成本
    
*   未来如果需要拆分微服务，限界上下文已经划好
    

### 8.2 为什么领域事件用 Spring ApplicationEvent

*   MVP 阶段不引入 MQ，进程内同步事件足够
    
*   Spring ApplicationEvent 零依赖、零配置
    
*   解耦效果相同：PostService 不需要知道 UserExpUpdateListener 的存在
    
*   未来切换为 RocketMQ 只需改监听器实现，不影响发布方
    

### 8.3 JSON 字段 vs 关联表

tags、dishes、images 用 MySQL JSON 字段而非关联表：

*   这些数据总是随主表一起读写，不存在独立查询场景
    
*   JSON\_CONTAINS 支持索引，查询性能在小数据量下可接受
    
*   减少 JOIN，简化代码
    

### 8.4 Repository 接口 vs 直接用 Mapper

*   领域层定义 Repository 接口，基础设施层实现
    
*   好处：领域层不依赖 MyBatis-Plus，可替换持久化技术
    
*   好处：单元测试可 Mock Repository
    
*   代价：多一层转换（DO ↔ Domain），但通过 Converter 集中管理
    

### 8.5 内容安全使用微信免费 API

*   微信小程序自带 msgSecCheck / imgSecCheck 完全免费
    
*   后端通过 HTTP 调用微信接口（需要 access\_token）
    
*   不需要购买阿里云内容安全服务
    
*   检测不通过直接拒绝，不入库
    

---

## 9. 数据库 JSON 字段处理

MyBatis-Plus 处理 JSON 字段需要自定义 TypeHandler：

```java
// 在 DO 上标注
@TableField(typeHandler = JacksonTypeHandler.class)
private List<String> tags;

// 或者用 String 存储，在 Converter 中转换
// DO 中是 String（原始 JSON），Domain 中是 List<String>

```

推荐方案：DO 中 JSON 字段用 `String` 类型，在 `Converter` 中用 Jackson 做 `String ↔ List<String>` 转换。

```java
// RestaurantConverter 中
public Restaurant toDomain(RestaurantDO restaurantDO) {
    List<String> tags = parseJsonList(restaurantDO.getTags());
    List<String> dishes = parseJsonList(restaurantDO.getDishes());
    List<Consensus> consensus = parseConsensus(restaurantDO.getConsensus());
    // ...
}

private List<String> parseJsonList(String json) {
    if (json == null || json.isBlank()) return List.of();
    return objectMapper.readValue(json, new TypeReference<List<String>>() {});
}

```
---

## 10. 接口鉴权说明

| 鉴权类型 | 说明 | 实现 |
| --- | --- | --- |
| 否 | 不需要 Token | /api/v1/auth/login |
| 可选 | 有 Token 解析 userId，无 Token 也放行 | Feed、搜索、详情页 |
| 是 | 必须携带有效 Token | 写操作（发布、评论、收藏等） |

"可选鉴权"的实现：AuthInterceptor 总是尝试解析 Token，但不拦截。Controller 中通过 `UserContext.get()` 判断是否登录（返回 null 表示未登录），`UserContext.require()` 强制要求登录。

---

## 11. 经验值规则

| 操作 | 经验值 | 触发方式 |
| --- | --- | --- |
| 发布笔记 | +3 | PostPublishedEvent → UserExpUpdateListener |
| 发表评论 | +1 | CommentCreatedEvent → UserExpUpdateListener |
| 提交标签证据 | +1（建议） | TagEvidenceSubmittedEvent |
| 被举报处理通过 | \-5（建议） | 管理员手动 |

等级计算公式（ExpLevel）：

| 等级 | 最低经验值 |
| --- | --- |
| 1 | 0 |
| 2 | 10 |
| 3 | 30 |
| 4 | 70 |
| 5 | 150 |
| 6 | 300 |
| 7 | 600 |
| 8 | 1200 |

---

## 12. 热度计算

```sql
hot_score = GREATEST(0, likes * 2 + comment_count * 3 - TIMESTAMPDIFF(HOUR, created_at, NOW()) / 6)

```

*   每小时定时刷新所有 approved 状态的笔记
    
*   时间衰减：每 6 小时减 1 分
    
*   最低为 0
    

---

## 13. 清真餐厅种子数据采集（完整实现指南）

### 13.1 概述

上线前通过高德 POI 搜索 API 一次性采集清真餐厅种子数据。这是一个**一次性运行的工具**，采集完成后从代码库中移除。

### 13.2 高德 API 调用

```java
// API 地址
GET https://restapi.amap.com/v3/place/text

// 关键参数
key         = 你的Web服务Key
keywords    = 清真              // 搜索关键词（每次一个）
types       = 050000           // 餐饮服务大类
city        = 330102           // 杭州某区的 adcode（分区搜索）
citylimit   = true             // 仅返回该区域内
offset      = 25               // 每页 25 条（最大值）
page        = 1~8              // 翻页（最多 200 条）
extensions  = all              // 返回详情（含评分、照片）

// 返回结构（关键字段）
{
  "status": "1",
  "count": "87",
  "pois": [{
    "id": "B0FFG8Y2S0",               // → amap_poi_id
    "name": "西域风情清真餐厅",          // → name
    "type": "餐饮服务;中餐厅;清真菜馆",   // → 用于过滤判断
    "typecode": "050105",               // → 050105=清真菜馆
    "address": "文三路478号",            // → address
    "location": "120.130592,30.272351", // → longitude,latitude
    "tel": "0571-88888888",             // → phone
    "pname": "浙江省",                  // → province
    "cityname": "杭州市",               // → city
    "adname": "西湖区",                 // → district
    "biz_ext": {
      "rating": "4.2",                  // → amap_rating
      "cost": "35",                     // → avg_price
      "opentime_today": "09:00-22:00"   // → opentime
    },
    "photos": [{"url": "http://..."}]   // → cover (取第一张)
  }]
}

```

### 13.3 搜索策略配置

```java
// 搜索关键词

private static final String[ ] KEYWORDS = {

    "清真", "清真餐厅", "清真饭店", "穆斯林餐厅", "halal",
    "兰州拉面", "兰州牛肉面", "青海拉面",
    "新疆餐厅", "新疆菜", "新疆大盘鸡",
    "回民餐厅", "手抓饭", "烤全羊"
};

// 杭州各区 adcode

private static final String[ ] HANGZHOU_ADCODES = {

    "330102", // 上城区
    "330105", // 拱墅区
    "330106", // 西湖区
    "330108", // 滨江区
    "330109", // 萧山区
    "330110", // 余杭区
    "330111", // 富阳区
    "330112", // 临安区
    "330113", // 临平区
    "330114"  // 钱塘区
};

// 控制参数
private static final int PAGE_SIZE = 25;       // 每页条数（高德最大25）
private static final int MAX_PAGE = 8;         // 最多翻8页（200条）
private static final long REQUEST_INTERVAL = 300; // 请求间隔ms（避免限流）

```

### 13.4 HalalFilter — 清真置信度判断

```java
package com.yahabibi.infrastructure.seed;

public class HalalFilter {

    // 强匹配关键词 → 直接 HIGH

    private static final String[ ] STRONG_KEYWORDS = {

        "清真", "穆斯林", "halal", "HALAL", "回民", "回族", "伊斯兰"
    };

    // 中匹配关键词 → MEDIUM（需人工审核确认）

    private static final String[ ] MEDIUM_KEYWORDS = {

        "兰州拉面", "兰州牛肉面", "兰州牛肉拉面",
        "青海拉面", "西北拉面", "马记", "马氏",
        "新疆餐厅", "新疆菜", "新疆大盘鸡",
        "烤全羊", "手抓饭", "羊肉泡馍"
    };

    // 排除关键词 → 名称含这些的一定不是清真

    private static final String[ ] EXCLUDE_KEYWORDS = {

        "猪", "酒吧", "酒楼", "酒庄", "啤酒",
        "日料", "寿司", "烧腊", "叉烧",
        "川菜", "湘菜", "粤菜"
    };

    public enum Confidence { HIGH, MEDIUM, LOW, EXCLUDED }

    /**
     * 判断一个 POI 是否为清真餐厅
     * @param name     POI 名称
     * @param type     POI type 字段（如 "餐饮服务;中餐厅;清真菜馆"）
     * @param typecode POI typecode（如 "050105"）
     * @return 清真置信度
     */
    public static Confidence judge(String name, String type, String typecode) {
        // 1. typecode 直接命中
        if ("050105".equals(typecode)) return Confidence.HIGH;

        // 2. type 字段包含"清真"
        if (type != null && type.contains("清真")) return Confidence.HIGH;

        // 3. 名称强匹配（优先级高于排除规则）
        if (name != null) {
            for (String kw : STRONG_KEYWORDS) {
                if (name.contains(kw)) return Confidence.HIGH;
            }
        }

        // 4. 排除规则（仅在无强匹配时生效）
        if (name != null) {
            for (String kw : EXCLUDE_KEYWORDS) {
                if (name.contains(kw)) return Confidence.EXCLUDED;
            }
        }

        // 5. 中匹配
        if (name != null) {
            for (String kw : MEDIUM_KEYWORDS) {
                if (name.contains(kw)) return Confidence.MEDIUM;
            }
        }

        return Confidence.LOW;
    }
}

```

### 13.5 菜系推断

```java
private String inferCuisineType(String name, String amapType) {
    if (amapType != null && amapType.contains("清真")) return "清真菜";
    if (name == null) return "";
    if (name.matches(".*兰州.*(拉面|牛肉面).*")) return "兰州拉面";
    if (name.matches(".*(青海|西宁).*拉面.*")) return "兰州拉面";
    if (name.contains("新疆") || name.contains("大盘鸡")) return "新疆菜";
    if (name.matches(".*(烤全羊|烤肉|烧烤).*")) return "清真烧烤";
    if (name.matches(".*(手抓饭|泡馍|肉夹馍).*")) return "西北菜";
    if (name.matches(".*(清真|穆斯林|回民|halal).*")) return "清真菜";
    return "";
}

```

### 13.6 完整采集服务

```java
package com.yahabibi.infrastructure.seed;

@Slf4j
@Service
@RequiredArgsConstructor
public class AmapSeedDataCollector {

    @Value("${amap.key}")
    private String amapKey;

    private final RestTemplate restTemplate;
    private final RestaurantMapper restaurantMapper;

    private static final String API_URL = "https://restapi.amap.com/v3/place/text";

    /**
     * 执行种子数据采集（通过管理接口或启动参数触发）
     */

    public SeedResult collect(String[ ] adcodes, String[ ] keywords) {

        Set<String> seenPoiIds = new HashSet<>();
        List<RestaurantDO> toInsert = new ArrayList<>();
        int totalApiCalls = 0;
        int filteredOut = 0;
        int duplicated = 0;

        for (String keyword : keywords) {
            for (String adcode : adcodes) {
                int page = 1;
                while (page <= MAX_PAGE) {
                    // 调用 API
                    Map<String, Object> resp = callApi(keyword, adcode, page);
                    totalApiCalls++;

                    if (resp == null || !"1".equals(resp.get("status"))) break;

                    List<Map<String, Object>> pois = (List<Map<String, Object>>) resp.get("pois");
                    if (pois == null || pois.isEmpty()) break;

                    for (Map<String, Object> poi : pois) {
                        String poiId = str(poi, "id");

                        // 去重（跨关键词/跨区）
                        if (seenPoiIds.contains(poiId)) { duplicated++; continue; }
                        seenPoiIds.add(poiId);

                        // HalalFilter 过滤
                        String name = str(poi, "name");
                        String type = str(poi, "type");
                        String typecode = str(poi, "typecode");
                        HalalFilter.Confidence confidence = HalalFilter.judge(name, type, typecode);

                        if (confidence == HalalFilter.Confidence.LOW
                            || confidence == HalalFilter.Confidence.EXCLUDED) {
                            filteredOut++;
                            continue;
                        }

                        // 字段映射
                        RestaurantDO r = mapToRestaurant(poi, confidence);
                        if (r != null) toInsert.add(r);
                    }

                    if (pois.size() < PAGE_SIZE) break;
                    page++;
                    sleep(REQUEST_INTERVAL);
                }
                sleep(REQUEST_INTERVAL);
            }
        }

        // 排除数据库已有的（基于 amap_poi_id）
        List<RestaurantDO> newOnes = toInsert.stream()
            .filter(r -> !restaurantMapper.existsByAmapPoiId(r.getAmapPoiId()))
            .toList();

        // 批量写入
        for (RestaurantDO r : newOnes) {
            restaurantMapper.insert(r);
        }

        log.info("采集完成: API调用{}次, 过滤{}条, 去重{}条, 新增{}条",
            totalApiCalls, filteredOut, duplicated, newOnes.size());

        return new SeedResult(totalApiCalls, seenPoiIds.size(), filteredOut, duplicated, newOnes.size());
    }

    private Map<String, Object> callApi(String keyword, String adcode, int page) {
        String url = UriComponentsBuilder.fromHttpUrl(API_URL)
            .queryParam("key", amapKey)
            .queryParam("keywords", keyword)
            .queryParam("types", "050000")
            .queryParam("city", adcode)
            .queryParam("citylimit", "true")
            .queryParam("offset", PAGE_SIZE)
            .queryParam("page", page)
            .queryParam("extensions", "all")
            .toUriString();
        try {
            return restTemplate.getForObject(url, Map.class);
        } catch (Exception e) {
            log.error("高德API调用异常: {}", e.getMessage());
            return null;
        }
    }

    private RestaurantDO mapToRestaurant(Map<String, Object> poi, HalalFilter.Confidence confidence) {
        try {
            RestaurantDO r = new RestaurantDO();
            r.setAmapPoiId(str(poi, "id"));
            r.setName(str(poi, "name"));
            r.setAddress(str(poi, "address"));
            r.setProvince(str(poi, "pname"));
            r.setCity(str(poi, "cityname"));
            r.setDistrict(str(poi, "adname"));

            // 经纬度解析 "120.130592,30.272351"
            String location = str(poi, "location");
            if (location != null && location.contains(",")) {

                String[ ] parts = location.split(",");

                r.setLongitude(new BigDecimal(parts[0]));
                r.setLatitude(new BigDecimal(parts[1]));
            } else {
                return null; // 无坐标的数据无意义
            }

            r.setPhone(normalizeEmpty(poi.get("tel")));
            r.setCuisineType(inferCuisineType(str(poi, "name"), str(poi, "type")));

            // biz_ext 商业扩展
            Map<String, Object> bizExt = (Map<String, Object>) poi.get("biz_ext");
            if (bizExt != null) {
                String rating = normalizeEmpty(bizExt.get("rating"));
                if (rating != null) r.setAmapRating(new BigDecimal(rating));
                String cost = normalizeEmpty(bizExt.get("cost"));
                if (cost != null) r.setAvgPrice(Integer.parseInt(cost));
                r.setOpentime(normalizeEmpty(bizExt.get("opentime_today")));
            }

            // 封面照片
            List<Map<String, Object>> photos = (List<Map<String, Object>>) poi.get("photos");
            if (photos != null && !photos.isEmpty()) {
                r.setCover(str(photos.get(0), "url"));
            }

            // 固定字段
            r.setStatus("pending");
            r.setDataSource("amap_seed");
            r.setHalalConfidence(confidence.name().toLowerCase());
            r.setSubmittedBy(0L);
            r.setBusinessStatus("营业中");
            r.setHotDiscussions(0);
            return r;
        } catch (Exception e) {
            log.warn("POI映射失败: {}", poi.get("name"), e);
            return null;
        }
    }

    private static String str(Map<String, Object> map, String key) {
        Object v = map.get(key);
        if (v == null) return null;
        String s = v.toString().trim();

        return (s.isEmpty() || "[ ]".equals(s)) ? null : s;

    }

    private static String normalizeEmpty(Object val) {
        if (val == null) return null;
        String s = val.toString().trim();

        return (s.isEmpty() || "[ ]".equals(s)) ? null : s;

    }

    private static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }
}

// 采集结果 DTO
public record SeedResult(
    int apiCalls,         // API 调用次数
    int rawPois,          // 原始 POI 总数（去重后）
    int filteredOut,      // 被过滤掉的数量
    int duplicated,       // 跨关键词重复的数量
    int inserted          // 新增入库数量
) {}

```

### 13.7 触发方式

```java
// 方式一：管理接口触发（推荐）
@RestController
@RequestMapping("/api/v1/admin/seed")
@RequiredArgsConstructor
public class SeedController {

    private final AmapSeedDataCollector collector;

    @PostMapping("/restaurants/hangzhou")
    public Result<SeedResult> seedHangzhou() {
        SeedResult result = collector.collect(HANGZHOU_ADCODES, KEYWORDS);
        return Result.ok(result);
    }
}

// 方式二：启动参数触发
@Component
@RequiredArgsConstructor
public class SeedCommandRunner implements CommandLineRunner {
    private final AmapSeedDataCollector collector;

    @Override
    public void run(String... args) {
        if (args.length > 0 && "seed-restaurants".equals(args[0])) {
            collector.collect(HANGZHOU_ADCODES, KEYWORDS);
        }
    }
}
// 执行: java -jar yahabibi.jar seed-restaurants

```

### 13.8 管理员审核接口

```java
// 审核列表（按置信度排序）
@GetMapping("/api/v1/admin/restaurants/pending")
public Result<List<RestaurantVO>> getPendingRestaurants(
        @RequestParam(defaultValue = "0") int skip,
        @RequestParam(defaultValue = "20") int limit) {
    // SQL: SELECT * FROM t_restaurant
    //      WHERE status='pending' AND data_source='amap_seed'
    //      ORDER BY FIELD(halal_confidence, 'high', 'medium') ASC,
    //               amap_rating DESC
    //      LIMIT ?, ?
}

// 单条审核
@PutMapping("/api/v1/admin/restaurants/{id}/review")
public Result<Void> reviewRestaurant(
        @PathVariable Long id,
        @RequestBody ReviewRestaurantCommand cmd) {
    // cmd.action = "approve" | "reject"
    // cmd.tags = ["禁酒饮", "适合家庭聚餐"]  (审核时补充)
    // cmd.dishes = ["大盘鸡", "手抓饭"]       (审核时补充)
    // cmd.intro = "正宗西北清真..."           (审核时补充)
    // cmd.rejectReason = ""                   (拒绝时填写)
}

// 批量审核（HIGH 置信度快速通过）
@PostMapping("/api/v1/admin/restaurants/batch-review")
public Result<Integer> batchReview(@RequestBody BatchReviewCommand cmd) {
    // cmd.action = "approve"
    // cmd.filter = { halal_confidence: "high", province: "浙江省" }
    // 返回: 通过的数量
}

```

### 13.9 全国采集扩展

当扩展到多城市时，需要增加断点续采支持：

```java
// 全国采集进度表 t_seed_progress（见 database-schema.sql）
// 按城市维度记录采集状态，支持中断恢复

@Service
@RequiredArgsConstructor
public class AmapNationwideSeedService {

    private final AmapSeedDataCollector collector;
    private final SeedProgressMapper progressMapper;

    // 全国城市优先级
    private static final Set<String> P0_PROVINCES = Set.of(
        "宁夏回族自治区", "甘肃省", "青海省", "新疆维吾尔自治区",
        "云南省", "河南省", "北京市", "山东省", "陕西省"
    );

    // 需要区县级细分的大城市
    private static final Set<String> LARGE_CITIES = Set.of(
        "110000", "310000", "440100", "440300", "510100",
        "500000", "420100", "330100", "320100", "610100"
    );

    /**
     * 全国采集入口 — 支持断点续采
     */
    public void runNationwide() {
        // 1. 初始化城市列表（首次从高德行政区划 API 拉取）
        initCityListIfNeeded();

        // 2. 按优先级获取待采集城市
        List<SeedProgress> pending = progressMapper.findPending();

        for (SeedProgress city : pending) {
            try {
                progressMapper.markInProgress(city.getAdcode());

                // 大城市拆分为区县

                String[ ] adcodes = LARGE_CITIES.contains(city.getAdcode())

                    ? fetchDistrictAdcodes(city.getAdcode())

                    : new String[ ]{city.getAdcode()};


                SeedResult result = collector.collect(adcodes, KEYWORDS);

                progressMapper.markCompleted(city.getAdcode(),
                    result.rawPois(), result.inserted(), result.apiCalls());
            } catch (Exception e) {
                progressMapper.markFailed(city.getAdcode(), e.getMessage());
            }
        }
    }

    // 从高德行政区划 API 获取全国城市列表
    // GET https://restapi.amap.com/v3/config/district
    //     ?key={key}&keywords=中国&subdistrict=2&extensions=base
    private void initCityListIfNeeded() { /* ... */ }

    // 获取某城市下辖区县的 adcode 列表

    private String[ ] fetchDistrictAdcodes(String cityAdcode) { /* ... */ }

}

```

### 13.10 配置

```yaml
# application.yml
amap:
  key: ${AMAP_KEY:your_amap_key}
  seed:
    request-interval-ms: 300    # API调用间隔（ms）
    keywords:
      - 清真
      - 清真餐厅
      - 穆斯林餐厅
      - halal
      - 兰州拉面
      - 兰州牛肉面
      - 青海拉面
      - 新疆餐厅
      - 新疆菜
      - 回民餐厅
      - 手抓饭
      - 烤全羊
    hangzhou-adcodes:
      - "330102"
      - "330105"
      - "330106"
      - "330108"
      - "330109"
      - "330110"
      - "330111"
      - "330112"
      - "330113"
      - "330114"

```

### 13.11 关键注意事项

1.  **种子采集是一次性工具** — 采集完成后移除 `AmapSeedDataCollector` 相关代码，不要留在生产包中
    
2.  **不缓存高德结果** — 遵守高德 ToS，原始 JSON 不落盘，仅提取必要字段入自己的表
    
3.  **保留** `**amap_poi_id**` — 用于去重和合规溯源（如收到投诉可快速定位删除）
    
4.  **运行期仅用逆地理编码** — 用户定位时调用（`AmapGateway.reverseGeocode()`），日 <100 次
    
5.  **全国扩展需企业 Key** — 个人 Key 日配额 5000 次不够全国采集，企业认证免费且配额 30 万/天
    
6.  **图片不要直接引用高德 URL** — 高德图片 URL 可能失效，审核通过后应替换为自有 OSS 图片
    

---

## 14. 开发注意事项

1.  **领域对象没有公开 setter** — 状态变更通过行为方法（如 `gainExp()`、`receiveLike()`）
    
2.  **所有写操作在 Application Service 中开事务** — `@Transactional` 加在 AppService 方法上
    
3.  **Controller 不做业务逻辑** — 仅参数绑定、调用 AppService、包装响应
    
4.  **DO 和 Domain 对象严格分离** — Converter 负责转换，不要在 Controller 中直接返回 DO
    
5.  **JSON 字段在 DO 中用 String** — 在 Converter 中转换为 List/Object
    
6.  **时间返回 Unix 毫秒** — JacksonConfig 配置 LocalDateTime 序列化
    
7.  **ID 对外返回 Long** — 内部用 BIGINT 自增，接口层可以 Long.toString() 但保持类型为 Long
    

---

## 15. 微信小程序对接实现

### 15.1 坐标系统 — GCJ-02 全链路

微信 `wx.getLocation()` 和高德 API 均使用 GCJ-02 坐标系，**无需任何坐标转换**。

数据库字段直接存储 GCJ-02 坐标：

```sql
latitude  DECIMAL(10,7)  -- 如 30.2741530
longitude DECIMAL(10,7)  -- 如 120.1551470

```

Haversine 公式直接使用这些坐标计算距离，误差在可接受范围内（<0.5%）。

### 15.2 前端请求封装（http.js 关键差异）

前端从云开发迁移到自建后端，核心变化点（供理解接口调用上下文）：

```javascript
// 旧：云函数调用
wx.cloud.callFunction({ name: 'getRestaurants', data: { city: '杭州' } })

// 新：HTTP 请求 + JWT
wx.request({
  url: 'https://api.yahabibi.com/api/v1/restaurants',
  header: { 'Authorization': 'Bearer ' + token },
  data: { city: '杭州' }
})

```

### 15.3 关键类型迁移映射

后端接口设计中的类型选择基于以下迁移映射：

| 旧（云数据库） | 新（MySQL + 接口） | 说明 |
| --- | --- | --- |
| `_id: string` | `id: Long` | BIGINT 自增主键 |
| `cloud://env.png` | `https://oss-xxx.aliyuncs.com/path.png\` | OSS 完整 URL |
| `{ $date: 1621234567890 }` | `Long`（Unix 毫秒） | JacksonConfig 中 LocalDateTime → Long |
| `openid` | `openid`（不变） | 用户标识保持一致，迁移无感知 |

### 15.4 JacksonConfig 时间序列化

```java
package com.yahabibi.infrastructure.config;

@Configuration
public class JacksonConfig {

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer jsonCustomizer() {
        return builder -> {
            builder.serializerByType(LocalDateTime.class, new JsonSerializer<LocalDateTime>() {
                @Override
                public void serialize(LocalDateTime value, JsonGenerator gen, SerializerProvider sp) throws IOException {
                    gen.writeNumber(value.atZone(ZoneId.of("Asia/Shanghai")).toInstant().toEpochMilli());
                }
            });
            builder.deserializerByType(LocalDateTime.class, new JsonDeserializer<LocalDateTime>() {
                @Override
                public LocalDateTime deserialize(JsonParser p, DeserializationContext ctx) throws IOException {
                    long ts = p.getLongValue();
                    return LocalDateTime.ofInstant(Instant.ofEpochMilli(ts), ZoneId.of("Asia/Shanghai"));
                }
            });
        };
    }
}

```

### 15.5 数据迁移脚本框架

一次性工具，迁移完成后删除：

```java
package com.yahabibi.infrastructure.migration;

/**
 * 一次性执行：云数据库 JSON → MySQL
 * 运行方式: java -jar yahabibi.jar --spring.profiles.active=migration
 */
@Component
@Profile("migration")
public class CloudToMysqlMigrator implements CommandLineRunner {

    @Override
    public void run(String... args) throws Exception {
        // 1. 读取云数据库导出的 JSON 文件
        List<JsonNode> cloudUsers = readJsonArray("export/users.json");
        List<JsonNode> cloudRestaurants = readJsonArray("export/restaurants.json");
        List<JsonNode> cloudPosts = readJsonArray("export/posts.json");

        // 2. 迁移用户（openid 不变，_id 丢弃，新 id 自增）
        Map<String, Long> oldIdToNewId = new HashMap<>();
        for (JsonNode node : cloudUsers) {
            UserDO user = new UserDO();
            user.setOpenid(node.get("openid").asText());
            user.setNickname(node.get("nickname").asText());
            user.setAvatarUrl(node.get("avatarUrl").asText());
            // ... 其他字段
            userMapper.insert(user);
            oldIdToNewId.put(node.get("_id").asText(), user.getId());
        }

        // 3. 迁移图片：cloud:// → 下载 → 上传 OSS → 获取新 URL
        // 4. 迁移餐厅和笔记，替换 userId 引用
        // 5. 输出迁移报告（总数、成功数、失败列表）
    }

    private List<JsonNode> readJsonArray(String path) {
        // ObjectMapper 读取导出文件
    }
}

```
---

## 16. Nginx 与部署配置

### 16.1 Nginx 配置

```nginx
server {
    listen 443 ssl http2;
    server_name api.yahabibi.com;

    ssl_certificate     /etc/nginx/ssl/yahabibi.pem;
    ssl_certificate_key /etc/nginx/ssl/yahabibi.key;
    ssl_protocols       TLSv1.2 TLSv1.3;

    client_max_body_size 10m;

    location / {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    location /actuator/health {
        proxy_pass http://127.0.0.1:8080;
        access_log off;
    }
}

server {
    listen 80;
    server_name api.yahabibi.com;
    return 301 https://$host$request\_uri;
}

```

### 16.2 application-prod.yml 关键配置

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:mysql://${DB_HOST}:3306/yahabibi?useSSL=true&serverTimezone=Asia/Shanghai&characterEncoding=utf8mb4
    username: ${DB_USER}
    password: ${DB_PASSWORD}
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5

logging:
  file:
    path: /opt/yahabibi/logs
  level:
    com.yahabibi: INFO
    org.springframework.web: WARN

management:
  endpoints:
    web:
      exposure:
        include: health,info

```

### 16.3 Systemd 服务文件

```ini
[Unit]
Description=YaHabibi Backend
After=network.target

[Service]
Type=simple
User=yahabibi
Environment=DB_HOST=rm-xxx.mysql.rds.aliyuncs.com
Environment=DB_USER=yahabibi_app
Environment=DB_PASSWORD=xxx
Environment=JWT_SECRET=xxx
Environment=WECHAT_APP_SECRET=xxx
ExecStart=/usr/bin/java -Xms512m -Xmx2g -jar /opt/yahabibi/app.jar --spring.profiles.active=prod
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target

```

### 16.4 微信小程序域名白名单

在微信公众平台 → 开发管理 → 开发设置中配置：

| 配置项 | 域名 |
| --- | --- |
| request 合法域名 | `https://api.yahabibi.com\` |
| uploadFile 合法域名 | `https://api.yahabibi.com\` |
| downloadFile 合法域名 | `https://oss-cn-hangzhou.aliyuncs.com\` |

---

## 17. 后续迭代方向

| 版本 | 特性 | 触发条件 |
| --- | --- | --- |
| v1.1 | 管理后台（Vue3 + Element Plus） | 上线后立即开发 |
| v1.1 | 站内通知（新评论/点赞） | 上线后立即开发 |
| v1.2 | 空间索引替代 Haversine | 餐厅数据 > 5000 条 |
| v1.2 | Redis 缓存 | DAU > 3000 |
| v1.3 | Apple ID 登录 | 若上架 App Store |
| v2.0 | 推荐算法 | DAU > 10000 |

v1.0 设计原则：**不提前引入中间件**。当前 MySQL + 应用内存足够支撑初期流量，按指标触发再引入。