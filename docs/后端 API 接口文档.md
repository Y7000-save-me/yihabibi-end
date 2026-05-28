# 后端 API 接口文档

> **版本**: v2.0   **日期**: 2026-05-25   **Base URL**: `https://api.yahabibi.cn/api/v1\`

---

## 全局约定

| 项目 | 说明 |
| --- | --- |
| **鉴权方式** | Header `Authorization: Bearer <token>`，服务端解析出 userId |
| **请求格式** | `Content-Type: application/json` |
| **响应格式** | `{ "code": 0, "message": "ok", "data": {...} }`，错误时 code 非 0 |
| **分页** | `skip` + `limit` 模式，limit 默认 20，上限 50 |
| **时间** | Unix 毫秒时间戳（int64） |
| **ID** | Long 类型（BIGINT），部分接口可传 `"me"` 表示当前用户 |

---

## 1. 登录/注册

### POST `/api/v1/auth/login`

> 无需鉴权

**请求**

```json
{
  "code": "微信登录code"
}

```

**响应**

```json
{
  "code": 0,
  "data": {
    "token": "jwt_token_string",
    "userId": 1,
    "user": {
      "id": 1,
      "nickname": "",
      "avatarUrl": "",
      "bio": "",
      "role": "user",
      "roleLabel": "普通用户",
      "exp": 0,
      "level": 1,
      "followers": 0,
      "following": 0,
      "likes": 0,
      "createdAt": 1714000000000
    }
  }
}

```

**业务逻辑**

1.  微信 code → openid
    
2.  查/建用户记录
    
3.  若有待处理删号申请 → 自动取消
    
4.  签发 JWT（30天过期）
    

---

## 2. 首页 Feed

### GET `/api/v1/feed`

> 鉴权可选

**请求参数（Query）**

| 参数 | 类型 | 必填 | 默认 | 说明 |
| --- | --- | --- | --- | --- |
| sort | string | 否 | hot | `hot`(热度) / `latest`(最新) |
| limit | int | 否 | 20 | 每页数量，上限50 |
| skip | int | 否 | 0 | 偏移量 |
| includeCurators | bool | 否 | false | 是否返回主理人列表 |

**响应**

```json
{
  "code": 0,
  "data": {
    "posts": [
      {
        "id": 1,
        "restaurantId": 1,
        "authorId": 1,
        "type": "recommend",
        "title": "第一次去清真巷手抓饭，3个人这样点最稳",
        "summary": "手抓饭+烤包子+酸奶够稳...",
        "images": ["https://img.yahabibi.cn/xxx.jpg"],
        "cover": "https://img.yahabibi.cn/xxx.jpg",
        "coverAlt": "",
        "tags": ["禁酒饮", "适合家庭聚餐"],
        "dishes": ["手抓饭", "烤包子"],
        "likes": 48,
        "commentCount": 16,
        "hotScore": 64,
        "pinned": true,
        "recommended": true,
        "createdAt": 1714000000000,
        "restaurant": {
          "id": 1,
          "name": "清真巷手抓饭",
          "district": "上城区",
          "cover": "",
          "tags": ["禁酒饮", "禁烟"]
        },

        "comparedRestaurants": [ ],

        "author": {
          "id": 1,
          "nickname": "余余",
          "avatarUrl": "",
          "role": "curator",
          "roleLabel": "杭州主理人"
        }
      }
    ],
    "curators": [
      {
        "id": 1,
        "nickname": "余余",
        "avatarUrl": "",
        "role": "curator",
        "roleLabel": "杭州主理人",
        "district": "上城区 / 滨江区",
        "exp": 320,
        "manageCount": 8,
        "recommendCount": 21,
        "recent": "最近推荐：钱江新城宴客厅"
      }
    ]
  }
}

```
---

## 3. 餐厅搜索

### GET `/api/v1/restaurants/search`

> 鉴权可选

**请求参数（Query）**

| 参数 | 类型 | 必填 | 默认 | 说明 |
| --- | --- | --- | --- | --- |
| keyword | string | 否 | "" | 搜索关键词，模糊匹配 name/district/dishes/tags |

*   [ ] | 否 | \[ \] | 标签筛选（AND逻辑），如 
    

`filters=禁酒饮&filters=有包厢` |

| sort | string | 否 | active | `active`(最近活跃) / `hot`(热度) / `distance`(距离) | | latitude | float | 否 | - | 用户纬度（距离排序时必传） | | longitude | float | 否 | - | 用户经度（距离排序时必传） |

**响应**

```json
{
  "code": 0,
  "data": {
    "restaurants": [
      {
        "id": 1,
        "name": "清真巷手抓饭",
        "district": "上城区",
        "address": "上城区清真巷12号",
        "avgPrice": 88,
        "tags": ["禁酒饮", "禁烟", "城市推荐"],
        "dishes": ["手抓饭", "烤包子"],
        "cover": "",
        "hotDiscussions": 28,
        "businessStatus": "营业中",
        "lastActiveAt": 1714000000000,
        "distanceMeters": 2400,
        "distance": "2.4km"
      }
    ]
  }
}

```

**说明**

*   `distanceMeters` 和 `distance` 仅在提供了用户位置时返回
    
*   最多返回50条
    

---

## 4. 餐厅详情

### GET `/api/v1/restaurants/{restaurantId}`

> 鉴权可选

**请求参数**

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| restaurantId | path | long | 是 | 餐厅ID |
| sort | query | string | 否 | 笔记排序: `latest`(默认) / `hot` / `update` / `dish` |

**响应**

```json
{
  "code": 0,
  "data": {
    "restaurant": {
      "id": 1,
      "name": "清真巷手抓饭",
      "district": "上城区",
      "address": "上城区清真巷12号",
      "avgPrice": 88,
      "intro": "主打手抓饭、烤包子和家庭聚餐",
      "businessStatus": "营业中",
      "tags": ["禁酒饮", "禁烟", "城市推荐", "有包厢"],
      "dishes": ["手抓饭", "烤包子", "酸奶", "羊排"],
      "cover": "",
      "hotDiscussions": 28,
      "lastActiveAt": 1714000000000,
      "curatorId": 1,
      "consensus": [
        {"dimension": "alcohol_policy", "label": "禁酒饮", "confidence": 0.93, "state": "高共识"},
        {"dimension": "smoking_policy", "label": "禁烟", "confidence": 0.86, "state": "高共识"},
        {"dimension": "private_room", "label": "有包厢", "confidence": 0.79, "state": "社区高共识"},
        {"dimension": "business_dining", "label": "适合商务接待", "confidence": 0.52, "state": "待确认"}
      ],
      "evidenceSummary": "最近7天有14人帮助完善本店信息"
    },
    "posts": [
      {
        "id": 1,
        "type": "recommend",
        "title": "第一次去清真巷手抓饭...",
        "summary": "...",
        "likes": 48,
        "commentCount": 16,
        "createdAt": 1714000000000,
        "author": {
          "id": 1,
          "nickname": "余余",
          "avatarUrl": "",
          "role": "curator"
        }
      }
    ],
    "curator": {
      "id": 1,
      "nickname": "余余",
      "avatarUrl": "",
      "roleLabel": "杭州主理人",
      "district": "上城区 / 滨江区"
    },
    "isFav": false
  }
}

```

**说明**

*   `isFav` 仅在用户已登录时有效（未登录返回 false）
    
*   `posts` 最多返回30条
    
*   `sort=update` 过滤 type=update 的笔记
    
*   `sort=dish` 过滤 type=dish 的笔记
    

---

## 5. 申请新增餐厅

### POST `/api/v1/restaurants`

> 需要鉴权

**请求**

```json
{
  "name": "马老大清真拉面馆",
  "district": "西湖区",
  "address": "文三路478号",
  "intro": "正宗兰州拉面",
  "avgPrice": 25
}

```

| 字段 | 类型 | 必填 | 校验 | 说明 |
| --- | --- | --- | --- | --- |
| name | string | 是 | ≤30字符 | 餐厅名称 |
| district | string | 是 | \- | 所在区域 |
| address | string | 否 | ≤100字符 | 详细地址 |
| intro | string | 否 | ≤200字符 | 简介 |
| avgPrice | int | 否 | 默认0 | 人均价格 |

**响应**

```json
{
  "code": 0,
  "data": {
    "restaurantId": 42
  }
}

```

**业务逻辑**

1.  参数校验
    
2.  去重检查：同 name + district 不可重复（返回 `duplicate` 错误）
    
3.  文本安全检测（name + district + address + intro 拼接）
    
4.  创建记录，status=pending，需管理员审核
    

---

## 6. 标签投票

### POST `/api/v1/restaurants/{restaurantId}/tag-evidence`

> 需要鉴权

**请求**

```json
{
  "dimension": "alcohol_policy",
  "value": "yes"
}

```

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| dimension | string | 是 | 标签维度: `private_room` / `alcohol_policy` / `smoking_policy` / `business_dining` / `family_dining` |
| value | string | 是 | `yes` / `no` |

**响应**

```json
{
  "code": 0,
  "data": {
    "updated": false
  }
}

```

*   `updated=true` 更新已有投票
    
*   `updated=false` 新建投票
    

**说明**: 同一用户对同一餐厅同一维度只保留一条记录（upsert语义）

---

## 7. 笔记详情

### GET `/api/v1/posts/{postId}`

> 鉴权可选

**响应**

```json
{
  "code": 0,
  "data": {
    "post": {
      "id": 1,
      "restaurantId": 1,
      "authorId": 1,
      "type": "recommend",
      "title": "第一次去清真巷手抓饭...",
      "summary": "...",
      "images": ["https://img.yahabibi.cn/xxx.jpg"],
      "tags": ["禁酒饮"],
      "dishes": ["手抓饭"],
      "likes": 48,
      "commentCount": 16,
      "hotScore": 64,
      "pinned": true,
      "recommended": true,
      "createdAt": 1714000000000,
      "author": {
        "id": 1,
        "nickname": "余余",
        "avatarUrl": "",
        "role": "curator",
        "roleLabel": "杭州主理人"
      },
      "restaurant": {
        "id": 1,
        "name": "清真巷手抓饭",
        "district": "上城区"
      }
    },
    "comments": [
      {
        "id": 1,
        "postId": 1,
        "authorId": 2,
        "content": "确认！上次去也是这样点，没踩雷。",
        "createdAt": 1714000000000,
        "author": {
          "id": 2,
          "nickname": "阿米",
          "avatarUrl": ""
        }
      }
    ]
  }
}

```

**说明**

*   评论按 createdAt ASC 排序，最多100条
    
*   笔记 status=rejected 时返回 `post_rejected` 错误
    
    ---
    
    ## 8. 发布笔记
    
    ### POST `/api/v1/posts`
    
    > 需要鉴权
    
    **请求**
    
    ```json
    {
      "restaurantId": 1,
      "type": "review",
      "title": "周末家庭聚餐体验",
      "summary": "带家人去了清真巷手抓饭...",
      "images": ["https://img.yahabibi.cn/abc.jpg"],
      "tags": ["适合家庭聚餐"],
      "dishes": ["手抓饭", "烤包子"]
    }
    
    ```
    
    | 字段 | 类型 | 必填 | 校验 | 说明 |
    | --- | --- | --- | --- | --- |
    | restaurantId | long | 是 | \- | 关联餐厅ID |
    | type | string | 否 | 默认review | `recommend`/`review`/`dish`/`question`/`comparison`/`update` |
    | title | string | 是 | ≤60字符 | 标题 |
    | summary | string | 是 | ≤1000字符 | 正文 |
    
*   [ ] | 否 | ≤3张 | 图片URL列表 |
    
*   [ ] | 否 | - | 标签 |
    
*   [ ] | 否 | - | 菜品 |
    

**响应**

```json
{
  "code": 0,
  "data": {
    "postId": 42
  }
}

```

**业务逻辑**

1.  参数校验
    
2.  文本安全检测（title + summary）
    
3.  图片安全检测（每张图片）
    
4.  创建笔记，status=approved
    
5.  副作用：餐厅 hotDiscussions+1，作者 exp+3
    

---

## 9. 发表评论

### POST `/api/v1/posts/{postId}/comments`

> 需要鉴权

**请求**

```json
{
  "content": "确认！上次去也是这样点，没踩雷。"
}

```

| 字段 | 类型 | 必填 | 校验 | 说明 |
| --- | --- | --- | --- | --- |
| content | string | 是 | trim后 2~500字符 | 评论内容 |

**响应**

```json
{
  "code": 0,
  "data": {
    "commentId": 88
  }
}

```

**业务逻辑**

1.  校验笔记存在
    
2.  文本安全检测
    
3.  创建评论
    
4.  副作用：笔记 commentCount+1，评论者 exp+1
    

---

## 10. 笔记点赞

### POST `/api/v1/posts/{postId}/like`

> 需要鉴权

**响应**

```json
{
  "code": 0,
  "data": {
    "liked": true
  }
}

```

*   Toggle 语义：已点赞 → 取消，未点赞 → 点赞
    
*   `liked=true` 当前状态为已点赞
    

---

## 11. 用户资料

### GET `/api/v1/users/{userId}`

> 鉴权可选

*   `userId=me` 返回当前用户全部信息 + 收藏数
    
*   其他 userId 返回公开字段
    

**响应（自己）**

```json
{
  "code": 0,
  "data": {
    "user": {
      "id": 1,
      "nickname": "余余",
      "avatarUrl": "",
      "bio": "在杭州出差时专门找清真聚餐的馆子",
      "role": "curator",
      "roleLabel": "杭州主理人",
      "district": "上城区 / 滨江区",
      "exp": 320,
      "level": 5,
      "followers": 830,
      "following": 112,
      "likes": 1290
    },

    "posts": [ ],

    "favoritesCount": 3,
    "isMe": true
  }
}

```

**响应（他人）**

```json
{
  "code": 0,
  "data": {
    "user": {
      "id": 2,
      "nickname": "阿米",
      "avatarUrl": "",
      "bio": "杭州本地，喜欢尝试新店",
      "role": "user",
      "roleLabel": "普通用户",
      "level": 2,
      "exp": 42,
      "followers": 128,
      "likes": 214
    },

    "posts": [ ],

    "favoritesCount": 0,
    "isMe": false
  }
}

```
---

## 12. 更新个人资料

### PUT `/api/v1/users/me`

> 需要鉴权

**请求**

```json
{
  "nickname": "新昵称",
  "avatarUrl": "https://img.yahabibi.cn/avatar.jpg",
  "bio": "新简介"
}

```

| 字段 | 类型 | 必填 | 校验 | 说明 |
| --- | --- | --- | --- | --- |
| nickname | string | 否 | 1~30字符 | 昵称 |
| avatarUrl | string | 否 | ≤500字符 | 头像URL |
| bio | string | 否 | ≤200字符 | 简介 |

**响应**

```json
{
  "code": 0,
  "data": {
    "user": { "...更新后的完整用户对象" }
  }
}

```
---

## 13. 切换收藏

### POST `/api/v1/favorites/toggle`

> 需要鉴权

**请求**

```json
{
  "restaurantId": 1
}

```

**响应**

```json
{
  "code": 0,
  "data": {
    "isFav": true
  }
}

```

*   Toggle 语义：已收藏 → 取消，未收藏 → 收藏
    

---

## 14. 收藏列表

### GET `/api/v1/favorites`

> 需要鉴权

**响应**

```json
{
  "code": 0,
  "data": {
    "restaurants": [
      {
        "id": 1,
        "name": "清真巷手抓饭",
        "district": "上城区",
        "address": "上城区清真巷12号",
        "avgPrice": 88,
        "tags": ["禁酒饮", "禁烟"],
        "cover": "",
        "hotDiscussions": 28
      }
    ]
  }
}

```

*   按收藏时间倒序，最多100条
    

---

## 15. 举报

### POST `/api/v1/reports`

> 需要鉴权

**请求**

```json
{
  "targetType": "post",
  "targetId": 1,
  "reason": "虚假信息",
  "note": "这家店已经不是清真了"
}

```

| 字段 | 类型 | 必填 | 校验 | 说明 |
| --- | --- | --- | --- | --- |
| targetType | string | 是 | 枚举 | `post`/`comment`/`user`/`restaurant` |
| targetId | long | 是 | \- | 目标ID |
| reason | string | 是 | \- | 举报原因 |
| note | string | 否 | ≤500字符 | 补充说明 |

**响应**

```json
{
  "code": 0,
  "data": {
    "alreadyReported": false
  }
}

```

*   `alreadyReported=true` 同一用户对同一目标已有 pending 状态举报
    
*   24小时内同一用户最多20次举报，超出返回 `rate_limited`
    

---

## 16. 申请删号

### POST `/api/v1/account/delete`

> 需要鉴权

**请求**: 无 Body

**响应**

```json
{
  "code": 0,
  "data": {
    "scheduledDeleteAt": 1716592000000,
    "alreadyPending": false
  }
}

```

*   30天冷静期，重新登录自动取消
    
*   `alreadyPending=true` 已有未处理的申请
    

---

## 17. 图片上传

### POST `/api/v1/upload`

> 需要鉴权

**请求**: `multipart/form-data`

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| file | File | 图片文件 (jpg/png/webp/gif, ≤5MB) |

**响应**

```json
{
  "code": 0,
  "data": "https://img.yahabibi.cn/yahabibi/images/20260525/uuid.jpg"
}

```
---

## 18. 逆地理编码

### POST `/api/v1/location/resolve`

> 鉴权可选

**请求**

```json
{
  "latitude": 30.2592,
  "longitude": 120.1614,
  "name": "上城区",
  "city": "杭州市",
  "district": "上城区",
  "province": "浙江省",
  "address": "上城区清真巷附近",
  "source": "wechat_gps"
}

```

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| latitude | float | 是 | 纬度 |
| longitude | float | 是 | 经度 |
| name | string | 否 | 前端已知位置名（fallback） |
| city | string | 否 | 前端已知城市 |
| district | string | 否 | 前端已知区域 |
| province | string | 否 | 前端已知省份 |
| address | string | 否 | 前端已知地址 |
| source | string | 否 | 定位来源标识 |

**响应**

```json
{
  "code": 0,
  "data": {
    "location": {
      "name": "上城区",
      "city": "杭州市",
      "district": "上城区",
      "province": "浙江省",
      "address": "上城区清真巷附近",
      "latitude": 30.2592,
      "longitude": 120.1614,
      "source": "wechat_gps",
      "provider": "amap"
    },
    "mapResolved": true
  }
}

```

*   `mapResolved=true` 通过高德API解析
    
*   `mapResolved=false` 使用前端 fallback 值（API不可用时）
    

---

## 错误码汇总

| 错误码 | code 值 | 含义 |
| --- | --- | --- |
| 未认证 | 401 | 未登录或Token无效 |
| 无权限 | 403 | 权限不足 |
| 资源不存在 | 404 | 对应资源不存在 |
| 参数错误 | 400 | 必填字段缺失或格式错误 |
| content\_blocked | 4001 | 内容安全检测不通过 |
| duplicate | 4002 | 重复数据（如同名同区域餐厅） |
| rate\_limited | 4003 | 频率限制（如举报次数超限） |
| already\_exists | 4004 | 已存在（如已举报） |

---

## 枚举值速查

| 枚举类别 | 可选值 |
| --- | --- |
| 笔记类型 `type` | `recommend` `review` `dish` `question` `comparison` `update` |
| 标签维度 `dimension` | `private_room` `alcohol_policy` `smoking_policy` `business_dining` `family_dining` |
| 用户角色 `role` | `user` `curator` `guest` |
| 内容审核状态 | `approved` `pending` `rejected` |
| 举报处理状态 | `pending` `resolved` `dismissed` |
| 删号申请状态 | `pending` `cancelled` `executed` |
| 举报目标类型 | `post` `comment` `user` `restaurant` |
| Feed 排序 | `hot` `latest` |
| 餐厅搜索排序 | `active` `hot` `distance` |
| 餐厅内笔记排序 | `latest` `hot` `update` `dish` |
| 营业状态 | `营业中` `暂停营业` `已关闭` |

---

## 前端页面与接口映射

| 页面 | 调用接口 |
| --- | --- |
| 首页 | GET /feed |
| 餐馆列表 | GET /restaurants/search |
| 餐厅详情 | GET /restaurants/{id}, POST /favorites/toggle, POST /restaurants/{id}/tag-evidence |
| 写笔记 | POST /upload, POST /posts |
| 笔记详情 | GET /posts/{id}, POST /posts/{id}/comments, POST /posts/{id}/like, POST /reports |
| 我的 | GET /users/me |
| 编辑资料 | POST /upload, PUT /users/me |
| 他人主页 | GET /users/{id} |
| 我的收藏 | GET /favorites |
| 设置 | POST /account/delete |
| 新增餐厅 | POST /restaurants |
| 登录 | POST /auth/login |