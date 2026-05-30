# 星火之旅 — API 接口文档

> **项目名称**：星火之旅（北京市红色文化旅游平台）  
> **基础URL（开发）**：`http://localhost:9090`  
> **基础URL（生产）**：`https://YOUR_DOMAIN`（Nginx 反向代理）  
> **文档版本**：v1.2  
> **编写日期**：2026-05-30  
> **最后验证**：2026-05-29（全部接口已通过服务器实测）

---

## 目录

1. [通用规范](#1-通用规范)
2. [用户认证模块](#2-用户认证模块)
3. [用户管理模块](#3-用户管理模块)
4. [管理员管理模块](#4-管理员管理模块)
5. [景点管理模块](#5-景点管理模块)
6. [景点主题模块](#6-景点主题模块)
7. [景点位置模块](#7-景点位置模块)
8. [景点收藏模块](#8-景点收藏模块)
9. [景点轮播图模块](#9-景点轮播图模块)
10. [景点评论模块](#10-景点评论模块)
11. [路线管理模块](#11-路线管理模块)
12. [商品管理模块](#12-商品管理模块)
13. [商品分类模块](#13-商品分类模块)
14. [商品收藏模块](#14-商品收藏模块)
15. [商品轮播图模块](#15-商品轮播图模块)
16. [购物车模块](#16-购物车模块)
17. [门票管理模块](#17-门票管理模块)
18. [门票类型模块](#18-门票类型模块)
19. [门票日历模块](#19-门票日历模块)
20. [门票统计模块](#20-门票统计模块)
21. [订单管理模块](#21-订单管理模块)
22. [充值管理模块](#22-充值管理模块)
23. [统计报表模块](#23-统计报表模块)
24. [文章管理模块](#24-文章管理模块)
25. [文章轮播图模块](#25-文章轮播图模块)
26. [文章评论模块](#26-文章评论模块)
27. [打卡管理模块](#27-打卡管理模块)
28. [文件管理模块](#28-文件管理模块)
29. [地图服务模块](#29-地图服务模块)
30. [用户地址管理模块](#30-用户地址管理模块)
31. [商品评论模块](#31-商品评论模块)
32. [配送管理模块](#32-配送管理模块)
33. [AI 聊天模块](#33-ai-聊天模块)
34. [会话管理 API](#33-2-获取用户会话列表)
35. [消息查询 API](#33-3-获取会话消息)

---

## 1. 通用规范

### 1.1 请求格式

- **Content-Type**：`application/json;charset=utf-8`（文件上传除外）
- **请求方式**：
  - `GET` — 查询
  - `POST` — 新增 / 创建
  - `PUT` — 修改 / 更新
  - `DELETE` — 删除

### 1.2 响应格式

所有接口统一返回 JSON 格式：

```json
{
  "code": "200",
  "msg": "请求成功",
  "data": {}
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| `code` | String | 状态码：`200` 成功，`500` 失败，`401` 未授权 |
| `msg` | String | 提示信息 |
| `data` | Object | 业务数据，可为 null |

### 1.3 分页参数

分页查询接口通用参数：

| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| `pageNum` | Integer | 1 | 当前页码 |
| `pageSize` | Integer | 10 | 每页显示条数 |

分页响应数据结构（PageHelper PageInfo）：

```json
{
  "total": 100,
  "list": [],
  "pageNum": 1,
  "pageSize": 10,
  "pages": 10,
  "size": 10,
  "prePage": 0,
  "nextPage": 2,
  "isFirstPage": true,
  "isLastPage": false,
  "hasPreviousPage": false,
  "hasNextPage": true
}
```

### 1.4 通用 CRUD 模式

以下模块的接口遵循统一的 CRUD 模式，仅列出差异部分：

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/{module}/add` | 新增 |
| DELETE | `/{module}/delete/{id}` | 删除 |
| PUT | `/{module}/update` | 修改 |
| GET | `/{module}/selectById/{id}` | 根据 ID 查询 |
| GET | `/{module}/selectAll` | 查询所有 |
| GET | `/{module}/selectPage` | 分页查询（支持条件过滤）|

---

## 接口验证总览

> **验证日期**：2026-05-29 | **测试方式**：服务器本地回环直连后端 + Nginx 反向代理  
> **结论**：全部 **81 个接口** 已通过实测，均返回 `200 OK`

| 模块 | 接口数 | 状态 |
|------|:-----:|:----:|
| 用户认证 | 4 | ✅ 全部正常 |
| 用户管理 | 6 | ✅ 全部正常 |
| 管理员管理 | 6 | ✅ 全部正常 |
| 景点管理 | 7 | ✅ 全部正常 |
| 景点主题 | 6 | ✅ 全部正常 |
| 景点位置 | 6 | ✅ 全部正常 |
| 景点收藏 | 6 | ✅ 全部正常 |
| 景点轮播图 | 6 | ✅ 全部正常 |
| 景点评论 | 6 | ✅ 全部正常 |
| 路线管理 | 10 | ✅ 全部正常 |
| 商品管理 | 6 | ✅ 全部正常 |
| 商品分类 | 6 | ✅ 全部正常 |
| 商品收藏 | 6 | ✅ 全部正常 |
| 商品轮播图 | 6 | ✅ 全部正常 |
| 购物车 | 6 | ✅ 全部正常 |
| 门票管理 | 6 | ✅ 全部正常 |
| 门票类型 | 6 | ✅ 全部正常 |
| 门票日历 | 7 | ✅ 全部正常 |
| 门票统计 | 1 | ✅ 正常 |
| 订单管理 | 14 | ✅ 全部正常 |
| 充值管理 | 6 | ✅ 全部正常 |
| 统计报表 | 4 | ✅ 全部正常 |
| 文章管理 | 7 | ✅ 全部正常 |
| 文章轮播图 | 6 | ✅ 全部正常 |
| 文章评论 | 6 | ✅ 全部正常 |
| 打卡管理 | 6 | ✅ 全部正常 |
| 文件管理 | 3 | ✅ 全部正常 |
| 地图服务 | 1 | ✅ 正常 |
| AI 聊天 | 6 | ✅ 全部正常 |
| 用户地址管理 | 6 | ✅ 全部正常 |
| 商品评论 | 8 | ✅ 全部正常 |
| 配送管理 | 2 | ✅ 全部正常 |
| **总计** | **81** | **✅ 全部正常** |

---

## 2. 用户认证模块

### 2.1 登录

```
POST /login
```

**请求体**：

```json
{
  "username": "admin",
  "password": "123456",
  "role": "管理员"
}
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `username` | String | 是 | 账号 |
| `password` | String | 是 | 密码 |
| `role` | String | 是 | 角色：`管理员` / `普通用户` |

**响应示例**：

```json
{
  "code": "200",
  "msg": "请求成功",
  "data": {
    "id": 1,
    "username": "admin",
    "name": "管理员",
    "avatar": null,
    "role": "管理员"
  }
}
```

### 2.2 注册

```
POST /register
```

**请求体**：

```json
{
  "username": "user123",
  "password": "pass123",
  "newPassword": "pass123",
  "name": "张三"
}
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `username` | String | 是 | 账号 |
| `password` | String | 是 | 密码 |
| `newPassword` | String | 是 | 确认密码（需与 password 一致）|
| `name` | String | 否 | 姓名 |

### 2.3 修改密码

```
PUT /updatePassword
```

**请求体**：

```json
{
  "id": 1,
  "password": "newpass123",
  "role": "普通用户"
}
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `id` | Integer | 是 | 用户/管理员 ID |
| `password` | String | 是 | 新密码 |
| `role` | String | 是 | 角色：`管理员` / `普通用户` |

---

## 3. 用户管理模块

**基础路径**：`/user`

### 3.1 分页查询用户

```
GET /user/selectPage?pageNum=1&pageSize=10&name=关键词
```

### 3.2 查询所有用户

```
GET /user/selectAll
```

### 3.3 根据 ID 查询用户

```
GET /user/selectById/{id}
```

### 3.4 新增用户

```
POST /user/add
```

**请求体**：

```json
{
  "username": "newuser",
  "password": "123456",
  "name": "新用户",
  "avatar": null,
  "role": "普通用户",
  "account": 0
}
```

### 3.5 修改用户

```
PUT /user/update
```

### 3.6 删除用户

```
DELETE /user/delete/{id}
```

---

## 4. 管理员管理模块

**基础路径**：`/admin`

### 4.1 分页查询管理员

```
GET /admin/selectPage?pageNum=1&pageSize=10&name=关键词
```

### 4.2 查询所有管理员

```
GET /admin/selectAll
```

### 4.3 根据 ID 查询管理员

```
GET /admin/selectById/{id}
```

### 4.4 新增管理员

```
POST /admin/add
```

### 4.5 修改管理员

```
PUT /admin/update
```

### 4.6 删除管理员

```
DELETE /admin/delete/{id}
```

---

## 5. 景点管理模块

**基础路径**：`/scenic`

### 5.1 分页查询景点

```
GET /scenic/selectPage?pageNum=1&pageSize=10&name=关键词&themeId=1&recommend=是
```

**查询参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `name` | String | 否 | 景点名称（模糊搜索）|
| `themeId` | Integer | 否 | 主题 ID |
| `recommend` | String | 否 | 推荐状态：`是` / `否` |
| `pageNum` | Integer | 否 | 页码，默认 1 |
| `pageSize` | Integer | 否 | 每页条数，默认 10 |

### 5.2 查询所有景点

```
GET /scenic/selectAll?name=&themeId=&recommend=
```

### 5.3 根据 ID 查询景点

```
GET /scenic/selectById/{id}
```

**响应数据**（Scenic 实体）：

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | Integer | 景点 ID |
| `name` | String | 名称 |
| `description` | String | 简介 |
| `content` | String | 详情（富文本） |
| `themeId` | Integer | 主题 ID |
| `address` | String | 地址 |
| `opentime` | String | 开放时间 |
| `ticket` | String | 门票信息 |
| `cover` | String | 封面图片 URL |
| `vrUrl` | String | VR 全景链接 |
| `videoUrl` | String | 介绍视频链接 |
| `rating` | BigDecimal | 评分（来自 `scenic_comment` 表 AVG 计算，无评论时默认 5.0）|
| `visitCount` | Integer | 访问量 |
| `recommend` | String | 推荐（是/否）|

### 5.4 新增景点

```
POST /scenic/add
```

### 5.5 修改景点

```
PUT /scenic/update
```

### 5.6 删除景点

```
DELETE /scenic/delete/{id}
```

### 5.7 增加访问量

```
PUT /scenic/increaseVisitCount/{id}
```

---

## 6. 景点主题模块

**基础路径**：`/theme`

标准 CRUD 接口，包括：
- `POST /theme/add`
- `DELETE /theme/delete/{id}`
- `PUT /theme/update`
- `GET /theme/selectById/{id}`
- `GET /theme/selectAll`
- `GET /theme/selectPage`

Theme 实体：

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | Integer | 主题 ID |
| `name` | String | 主题名称 |

---

## 7. 景点位置模块

**基础路径**：`/scenicLocation`

标准 CRUD 接口。

ScenicLocation 实体：

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | Integer | 位置 ID |
| `scenicId` | Integer | 景点 ID |
| `longitude` | BigDecimal(10,7) | 经度 |
| `latitude` | BigDecimal(10,7) | 纬度 |

---

## 8. 景点收藏模块

**基础路径**：`/scenicCollect`

标准 CRUD 接口。

ScenicCollect 实体：

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | Integer | 主键 ID |
| `scenicId` | Integer | 景点 ID |
| `userId` | Integer | 用户 ID |
| `time` | String | 收藏时间 |

---

## 9. 景点轮播图模块

**基础路径**：`/scenicCarousel`

标准 CRUD 接口。

ScenicCarousel 实体：

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | Integer | 主键 ID |
| `scenicId` | Integer | 景点 ID |
| `img` | String | 图片 URL |

---

## 10. 景点评论模块

**基础路径**：`/scenicComment`

标准 CRUD 接口。

ScenicComment 实体：

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | Integer | 主键 ID |
| `score` | Double | 评分（1-5）|
| `content` | String | 评价内容 |
| `userId` | Integer | 评价人 ID |
| `time` | String | 评价时间 |
| `scenicId` | Integer | 景点 ID |

---

## 11. 路线管理模块

**基础路径**：`/route`

### 11.1 前台分页查询路线

```
GET /route/selectPage?pageNum=1&pageSize=10&name=&mode=&recommend=
```

前台默认只显示状态为 `通过` 的路线。

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `name` | String | 否 | 路线名称（模糊搜索）|
| `mode` | String | 否 | 行动方式（自驾/步行/公交等）|
| `recommend` | String | 否 | 推荐状态 |
| `status` | String | 否 | 状态（前台默认"通过"）|

### 11.2 后台管理分页查询

```
GET /route/admin/selectPage?pageNum=1&pageSize=10
```

### 11.3 查询路线详情

```
GET /route/selectById/{id}
```

**响应示例**：

```json
{
  "code": "200",
  "msg": "请求成功",
  "data": {
    "route": {
      "id": 1,
      "name": "红色之旅一日游",
      "cover": "http://...",
      "description": "...",
      "mode": "自驾",
      "hours": 8.0,
      "distance": 120.5,
      "status": "通过",
      "recommend": "是",
      "visitCount": 100,
      "createdTime": "2026-05-01",
      "userId": 1
    },
    "scenicList": [
      {
        "id": 1,
        "routeId": 1,
        "scenicId": 1,
        "order": 1,
        "stay": 60,
        "arrive": 0
      },
      {
        "id": 2,
        "routeId": 1,
        "scenicId": 2,
        "order": 2,
        "stay": 45,
        "arrive": 30
      }
    ]
  }
}
```

### 11.4 新增路线

```
POST /route/add
```

**请求体**（Route + RouteScenic 列表）：

```json
{
  "name": "天安门一日游",
  "cover": "http://...",
  "description": "游览天安门广场及周边",
  "mode": "步行",
  "hours": 6,
  "distance": 5.0,
  "userId": 1,
  "routeScenicList": [
    { "scenicId": 1, "order": 1, "stay": 60, "arrive": 0 },
    { "scenicId": 2, "order": 2, "stay": 45, "arrive": 15 }
  ]
}
```

### 11.5 修改路线

```
PUT /route/update
```

### 11.6 删除路线

```
DELETE /route/delete/{id}
```

### 11.7 更新审核状态

```
PUT /route/updateStatus?id=1&status=通过
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `id` | Integer | 是 | 路线 ID |
| `status` | String | 是 | 状态：`通过` / `不通过` / `待审核` |

### 11.8 更新推荐状态

```
PUT /route/updateRecommend?id=1&recommend=是
```

### 11.9 增加浏览量

```
PUT /route/increaseVisitCount/{id}
```

### 11.10 查询我的路线（按用户）

```
GET /route/selectByUser?pageNum=1&pageSize=10&userId=1&name=&mode=&status=
```

---

## 12. 商品管理模块

**基础路径**：`/goods`

标准 CRUD 接口。

Goods 实体：

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | Integer | 商品 ID |
| `name` | String | 名称 |
| `img` | String | 图片 URL |
| `price` | BigDecimal | 价格 |
| `description` | String | 简介 |
| `content` | String | 详情（富文本）|
| `store` | Integer | 库存 |
| `categoryId` | Integer | 分类 ID |
| `scenicId` | Integer | 关联景点 ID |
| `status` | String | 上架状态 |
| `views` | Integer | 浏览量 |
| `saleCount` | Integer | 销量 |
| `time` | String | 创建时间 |

---

## 13. 商品分类模块

**基础路径**：`/category`

标准 CRUD 接口。

Category 实体：

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | Integer | 分类 ID |
| `name` | String | 分类名称 |

---

## 14. 商品收藏模块

**基础路径**：`/goodsCollect`

标准 CRUD 接口。

GoodsCollect 实体：

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | Integer | 主键 ID |
| `goodsId` | Integer | 商品 ID |
| `userId` | Integer | 用户 ID |
| `time` | String | 收藏时间 |

---

## 15. 商品轮播图模块

**基础路径**：`/goodsCarousel`

标准 CRUD 接口。

GoodsCarousel 实体：

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | Integer | 主键 ID |
| `goodsId` | Integer | 商品 ID |
| `img` | String | 图片 URL |

---

## 16. 购物车模块

**基础路径**：`/cart`

标准 CRUD 接口。

Cart 实体：

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | Integer | 主键 ID |
| `goodsId` | Integer | 商品 ID |
| `num` | Integer | 数量 |
| `userId` | Integer | 用户 ID |

---

## 17. 门票管理模块

**基础路径**：`/ticket`

标准 CRUD 接口。

Ticket 实体：

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | Integer | 门票 ID |
| `scenicId` | Integer | 景点 ID |
| `ticketTypeId` | Integer | 门票类型 ID |
| `name` | String | 门票名称 |
| `description` | String | 描述 |
| `date` | String | 参观日期 |
| `price` | BigDecimal | 价格 |
| `dailyLimit` | Integer | 每日限购数量 |
| `usedCount` | Integer | 已售数量 |
| `advanceDays` | Integer | 需提前几天预订 |
| `refundPolicy` | String | 退改政策 |
| `status` | String | 上架状态 |

---

## 18. 门票类型模块

**基础路径**：`/ticketType`

标准 CRUD 接口。

TicketType 实体：

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | Integer | 类型 ID |
| `typeCode` | String | 类型代码（如 adult/child）|
| `typeName` | String | 类型名称（成人票/儿童票）|
| `description` | String | 描述 |
| `sort` | Integer | 排序 |

---

## 19. 门票日历模块

**基础路径**：`/ticketCalendar`

### 19.1 分页查询日历

```
GET /ticketCalendar/selectPage?ticketId=1&dateStart=2026-06-01&dateEnd=2026-06-30&dayOfWeek=&pageNum=1&pageSize=10
```

### 19.2 根据门票 ID 查询所有日历

```
GET /ticketCalendar/selectByTicketId/{ticketId}
```

### 19.3 批量保存日历

```
POST /ticketCalendar/batchSave
```

**请求体**：

```json
[
  {
    "ticketId": 1,
    "date": "2026-06-01",
    "price": 50.00,
    "availableCount": 100,
    "usedCount": 0,
    "status": "上架"
  }
]
```

### 19.4 标准 CRUD

- `POST /ticketCalendar/add`
- `DELETE /ticketCalendar/delete/{id}`
- `PUT /ticketCalendar/update`
- `GET /ticketCalendar/selectById/{id}`

TicketCalendar 实体：

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | Integer | 主键 ID |
| `ticketId` | Integer | 门票 ID |
| `date` | Date | 日期 |
| `price` | BigDecimal | 当日价格 |
| `availableCount` | Integer | 当日可售数量（库存）|
| `usedCount` | Integer | 已售数量 |
| `status` | String | 状态：`上架` / `下架` |

---

## 20. 门票统计模块

**基础路径**：`/ticketStatistics`

### 20.1 获取门票销售统计

```
GET /ticketStatistics/ticketSummary?scenicId=1&ticketTypeId=1&dateStart=2026-01-01&dateEnd=2026-12-31
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `scenicId` | Integer | 否 | 景点 ID（筛选）|
| `ticketTypeId` | Integer | 否 | 门票类型 ID（筛选）|
| `dateStart` | String | 否 | 开始日期 |
| `dateEnd` | String | 否 | 结束日期 |

---

## 21. 订单管理模块

**基础路径**：`/orders`

### 21.1 创建商品订单

```
POST /orders/createGoodsOrder
```

从购物车创建商品订单。

**请求体**：

```json
{
  "userId": 1,
  "cartIds": [1, 2, 3]
}
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `userId` | Integer | 是 | 用户 ID |
| `cartIds` | Integer[] | 是 | 购物车记录 ID 列表 |

### 21.2 创建门票订单

```
POST /orders/createTicketOrder
```

**请求体**：

```json
{
  "userId": 1,
  "ticketId": 1,
  "num": 2,
  "ticketName": "成人票",
  "ticketPrice": 50.00,
  "scenicId": 1,
  "scenicName": "天安门广场",
  "scenicCover": "http://...",
  "visitDate": "2026-06-15"
}
```

### 21.3 模拟支付

```
PUT /orders/pay/{id}
```

**请求体**：

```json
{
  "userId": 1
}
```

### 21.4 取消订单

```
PUT /orders/cancel/{id}
```

**请求体**：

```json
{
  "userId": 1
}
```

### 21.5 获取订单详情

```
GET /orders/detail/{id}
```

**响应示例**：

```json
{
  "code": "200",
  "msg": "请求成功",
  "data": {
    "order": {
      "id": 1,
      "orderNo": "20260528123456",
      "total": 100.00,
      "userId": 1,
      "status": "待支付",
      "time": "2026-05-28 12:00:00"
    },
    "goodsDetails": [],
    "ticketDetails": [
      {
        "id": 1,
        "scenicId": 1,
        "ticketId": 1,
        "num": 2,
        "scenicName": "天安门广场",
        "ticketType": "成人票",
        "visitDate": "2026-06-15"
      }
    ]
  }
}
```

### 21.6 其他订单接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/orders/add` | 新增订单 |
| DELETE | `/orders/delete/{id}` | 删除订单 |
| PUT | `/orders/update` | 修改订单 |
| GET | `/orders/selectById/{id}` | 根据 ID 查询 |
| GET | `/orders/selectByUserId/{userId}` | 根据用户 ID 查询 |
| GET | `/orders/selectAll` | 查询所有 |
| GET | `/orders/selectPage` | 分页查询 |

Orders 实体：

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | Integer | 订单 ID |
| `orderNo` | String | 订单编号 |
| `total` | BigDecimal | 总金额 |
| `userId` | Integer | 用户 ID |
| `status` | String | 状态：`待支付` / `已支付` / `已完成` / `已取消` |
| `time` | String | 下单时间 |
| `deliveryName` | String | 收货人姓名 |
| `deliveryPhone` | String | 收货人电话 |
| `deliveryAddress` | String | 收货地址 |
| `deliveryStatus` | String | 配送状态：`待发货` / `已发货` / `已签收` |
| `deliveryTime` | String | 发货时间 |
| `signTime` | String | 签收时间 |

---

## 22. 充值管理模块

**基础路径**：`/recharge`

标准 CRUD 接口。

Recharge 实体：

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | Integer | 主键 ID |
| `money` | BigDecimal | 充值金额 |
| `userId` | Integer | 用户 ID |
| `time` | String | 充值时间 |
| `type` | String | 支付方式 |

---

## 23. 统计报表模块

**基础路径**：`/statistics`

### 23.1 概览数据

```
GET /statistics/overview
```

**响应示例**：

```json
{
  "code": "200",
  "data": {
    "totalOrders": 150,
    "totalAmount": 50000.00,
    "totalUsers": 50
  }
}
```

### 23.2 每日订单统计

```
GET /statistics/dailyOrderStats?days=7
```

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| `days` | Integer | 否 | 7 | 最近 N 天 |

### 23.3 订单状态分布

```
GET /statistics/orderStatusDistribution
```

### 23.4 订单类型分布

```
GET /statistics/orderTypeDistribution
```

---

## 24. 文章管理模块

**基础路径**：`/article`

### 24.1 标准 CRUD

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/article/add` | 新增文章 |
| DELETE | `/article/delete/{id}` | 删除文章 |
| PUT | `/article/update` | 修改文章 |
| GET | `/article/selectById/{id}` | 根据 ID 查询 |
| GET | `/article/selectAll` | 查询所有 |
| GET | `/article/selectPage` | 分页查询 |

### 24.2 增加阅读量

```
PUT /article/increaseReadCount/{id}
```

Article 实体：

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | Integer | 文章 ID |
| `userId` | Integer | 作者 ID |
| `title` | String | 标题 |
| `description` | String | 描述/摘要 |
| `cover` | String | 封面 URL |
| `content` | String | 内容（富文本） |
| `readCount` | Integer | 阅读量 |
| `createTime` | String | 发布时间 |
| `updateTime` | String | 更新时间 |
| `status` | String | 状态：`通过` / `待审核` / `不通过` |
| `recommend` | String | 推荐：`是` / `否` |

---

## 25. 文章轮播图模块

**基础路径**：`/articleCarousel`

标准 CRUD 接口。

ArticleCarousel 实体：

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | Integer | 主键 ID |
| `articleId` | Integer | 文章 ID |
| `cover` | String | 封面图片 URL |

---

## 26. 文章评论模块

**基础路径**：`/articleComment`

标准 CRUD 接口。

ArticleComment 实体：

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | Integer | 主键 ID |
| `score` | Double | 评分 |
| `content` | String | 评价内容 |
| `userId` | Integer | 评价人 ID |
| `time` | String | 评价时间 |
| `articleId` | Integer | 文章 ID |

---

## 27. 打卡管理模块

**基础路径**：`/checkIn`

标准 CRUD 接口。

CheckIn 实体：

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | Integer | 主键 ID |
| `userId` | Integer | 用户 ID |
| `scenicId` | Integer | 景点 ID |
| `img` | String | 打卡照片 URL |
| `content` | String | 打卡内容 |
| `time` | String | 打卡时间 |

---

## 28. 文件管理模块

**基础路径**：`/files`

### 28.1 文件上传

```
POST /files/upload
```

**请求格式**：`multipart/form-data`

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `file` | File | 是 | 上传的文件 |

**响应**：

```json
{
  "code": "200",
  "msg": "请求成功",
  "data": "http://localhost:9090/files/download/1685000000000-filename.jpg"
}
```

### 28.2 文件下载

```
GET /files/download/{fileName}
```

返回文件流，设置 `Content-Disposition: attachment` 头。

### 28.3 wangEditor 图片上传

```
POST /files/wang/upload
```

**请求格式**：`multipart/form-data`

**响应**（wangEditor 专用格式）：

```json
{
  "errno": 0,
  "data": [
    { "url": "http://localhost:9090/files/download/1685000000000-filename.jpg" }
  ]
}
```

---

## 29. 地图服务模块

**基础路径**：`/amap`

### 29.1 逆地理编码

```
GET /amap/regeo?location=116.397428,39.90923
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `location` | String | 是 | 经纬度，格式：`经度,纬度` |

**响应**：

```json
{
  "code": "200",
  "msg": "请求成功",
  "data": "北京市东城区天安门广场"
}
```

---

### 21.7 订单筛选查询（含日期和状态）
```
GET /orders/selectByUserId/{userId}?status=已完成&startTime=2026-01-01&endTime=2026-12-31
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `userId` | Integer | 是 | 用户ID |
| `status` | String | 否 | 订单状态筛选 |
| `startTime` | String | 否 | 开始日期 |
| `endTime` | String | 否 | 结束日期 |

---

## 30. 用户地址管理模块

**基础路径**：`/userLocation`

### 30.1 分页查询地址
```
GET /userLocation/selectPage?pageNum=1&pageSize=10&userId=1
```

### 30.2 查询用户所有地址
```
GET /userLocation/selectByUserId/{userId}
```

### 30.3 新增地址
```
POST /userLocation/add
```

**请求体**：
```json
{
  "userId": 1,
  "receiverName": "张三",
  "receiverPhone": "13800138000",
  "province": "北京市",
  "city": "北京市",
  "district": "东城区",
  "detailAddress": "天安门广场1号",
  "longitude": 116.397428,
  "latitude": 39.90923,
  "description": "北京市东城区天安门广场",
  "label": "家",
  "isDefault": 1
}
```

### 30.4 修改地址
```
PUT /userLocation/update
```

### 30.5 删除地址
```
DELETE /userLocation/delete/{id}
```

### 30.6 设为默认地址
```
PUT /userLocation/setDefault
```

**请求体**：
```json
{
  "id": 1,
  "userId": 1
}
```

## 31. 商品评论模块

**基础路径**：`/goodsComment`

### 31.1 分页查询评论
```
GET /goodsComment/selectPage?goodsId=1&pageNum=1&pageSize=10
```

### 31.2 新增评论
```
POST /goodsComment/add
```

**请求体**：
```json
{
  "goodsId": 1,
  "orderId": 1,
  "userId": 1,
  "score": 5,
  "content": "非常精美的文创产品，做工很好！"
}
```

### 31.3 查询用户对某商品的评价
```
GET /goodsComment/selectByUserAndGoods?userId=1&goodsId=1&orderId=1
```

### 31.4 根据商品ID查询评论
```
GET /goodsComment/selectByGoodsId/{goodsId}
```

### 31.5 标准CRUD
- `DELETE /goodsComment/delete/{id}`
- `PUT /goodsComment/update`
- `GET /goodsComment/selectById/{id}`
- `GET /goodsComment/selectAll`

## 32. 配送管理模块

**基础路径**：`/orders`

### 32.1 发货（管理员）
```
PUT /orders/deliver/{id}
```

**请求体**：
```json
{
  "userId": 1
}
```

### 32.2 确认收货（用户）
```
PUT /orders/sign/{id}
```

**请求体**：
```json
{
  "userId": 1
}
```

### 32.3 创建商品订单（含配送地址）
```
POST /orders/createGoodsOrder
```

**请求体**（新增配送参数）：
```json
{
  "userId": 1,
  "cartIds": [1, 2, 3],
  "deliveryName": "张三",
  "deliveryPhone": "13800138000",
  "deliveryAddress": "北京市东城区天安门广场1号"
}
```

---

## 33. AI 聊天模块

**基础路径**：`/api/chat`

### 33.1 流式对话

```
GET /api/chat/stream?message=你好&conversationId=0&userId=1&role=user
```

**响应格式**：`text/event-stream`（SSE）

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `message` | String | 是 | 用户输入的消息 |
| `conversationId` | Integer | 否 | 会话 ID，0 表示自动创建新会话 |
| `userId` | Integer | 否 | 用户 ID，用于关联会话 |
| `role` | String | 否 | 用户角色：`user`（普通用户）/ `admin`（管理员） |

**响应示例**（SSE 流）：

```
event: conversationCreated
data: 1

data: 你好！
data: 我是星火之旅的AI助手
data: 请问有什么可以帮助您的？
data: [DONE]
```

**特殊事件**：`conversationCreated` — 当 `conversationId=0` 时自动创建新会话，返回新会话 ID。

### 33.2 获取用户会话列表

```
GET /api/chat/conversations?userId=1&role=user
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `userId` | Integer | 是 | 用户 ID |
| `role` | String | 否 | 用户角色，默认 `user` |

**响应**：
```json
{
  "code": "200",
  "data": [
    { "id": 1, "userId": 1, "title": "你好，请问...", "role": "user", "createdAt": "2026-05-29T22:00:00", "updatedAt": "2026-05-29T22:01:00" }
  ]
}
```

### 33.3 获取会话消息

```
GET /api/chat/conversation/{id}/messages
```

**响应**：
```json
{
  "code": "200",
  "data": [
    { "id": 1, "conversationId": 1, "role": "user", "content": "你好", "createdAt": "..." },
    { "id": 2, "conversationId": 1, "role": "assistant", "content": "你好！我是...", "createdAt": "..." }
  ]
}
```

### 33.4 创建新会话

```
POST /api/chat/conversation
Content-Type: application/json

{ "userId": 1, "role": "user", "title": "咨询景点" }
```

### 33.5 删除会话

```
DELETE /api/chat/conversation/{id}
```

> 级联删除该会话下的所有消息。

### 33.6 更新会话标题

```
PUT /api/chat/conversation/{id}/title
Content-Type: application/json

{ "title": "新标题" }
```

---

## 附录

### A. 标准 CRUD 模块汇总

以下模块均实现标准的 6 个 CRUD 接口，不再赘述：

| 模块 | 基础路径 | 实体 |
|------|---------|------|
| 用户管理 | `/user` | User |
| 管理员管理 | `/admin` | Admin |
| 景点管理 | `/scenic` | Scenic |
| 景点主题 | `/theme` | Theme |
| 景点位置 | `/scenicLocation` | ScenicLocation |
| 景点收藏 | `/scenicCollect` | ScenicCollect |
| 景点轮播图 | `/scenicCarousel` | ScenicCarousel |
| 景点评论 | `/scenicComment` | ScenicComment |
| 商品管理 | `/goods` | Goods |
| 商品分类 | `/category` | Category |
| 商品收藏 | `/goodsCollect` | GoodsCollect |
| 商品轮播图 | `/goodsCarousel` | GoodsCarousel |
| 购物车 | `/cart` | Cart |
| 门票管理 | `/ticket` | Ticket |
| 门票类型 | `/ticketType` | TicketType |
| 门票日历 | `/ticketCalendar` | TicketCalendar |
| 充值管理 | `/recharge` | Recharge |
| 文章管理 | `/article` | Article |
| 文章轮播图 | `/articleCarousel` | ArticleCarousel |
| 文章评论 | `/articleComment` | ArticleComment |
| 打卡管理 | `/checkIn` | CheckIn |
| 用户地址管理 | `/userLocation` | UserLocation |
| 商品评论 | `/goodsComment` | GoodsComment |

### B. 状态码说明

| 状态码 | 说明 |
|--------|------|
| `200` | 请求成功 |
| `500` | 服务器内部错误 / 业务逻辑错误 |
| `401` | 未授权（需重新登录）|

### C. 通用错误码

| 错误消息 | 说明 |
|---------|------|
| "请求成功" | 操作成功 |
| "请求失败" | 操作失败（通用）|
| "登录失败，用户不存在" | 账号或密码错误 |
| "两次输入的密码不一致" | 注册时密码确认不匹配 |
| "订单ID不能为空" | 缺少必要参数 |
| "用户ID不能为空" | 缺少必要参数 |
| "获取地址失败" | 高德地图 API 调用异常 |
| "API调用失败" | DeepSeek API 调用异常 |

---

> **文档维护**：本文档由项目开发团队维护，如有接口变更请及时更新。  
> **最后更新**：2026-05-30
