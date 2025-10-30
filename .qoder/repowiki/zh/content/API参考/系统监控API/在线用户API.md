# 在线用户API

<cite>
**本文档中引用的文件**
- [SysUserOnlineController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysUserOnlineController.java)
- [SysUserOnline.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysUserOnline.java)
- [ISysUserOnlineService.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/ISysUserOnlineService.java)
- [SysUserOnlineServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysUserOnlineServiceImpl.java)
- [OnlineSessionDAO.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/session/OnlineSessionDAO.java)
- [OnlineSession.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/session/OnlineSession.java)
- [SysUserOnlineMapper.java](file://ruoyi-system/src/main/java/com/ruoyi/system/mapper/SysUserOnlineMapper.java)
- [OnlineStatus.java](file://ruoyi-common/src/main/java/com/ruoyi/common/enums/OnlineStatus.java)
- [online.html](file://ruoyi-admin/src/main/resources/templates/monitor/online/online.html)
- [application.yml](file://ruoyi-admin/src/main/resources/application.yml)
</cite>

## 目录
1. [简介](#简介)
2. [系统架构](#系统架构)
3. [核心组件](#核心组件)
4. [API接口详解](#api接口详解)
5. [数据模型](#数据模型)
6. [会话管理机制](#会话管理机制)
7. [权限控制](#权限控制)
8. [前端集成](#前端集成)
9. [配置说明](#配置说明)
10. [故障排除](#故障排除)

## 简介

在线用户监控系统提供了实时的用户会话管理功能，支持分页查询在线用户列表和强制用户下线操作。该系统基于Apache Shiro框架构建，使用Redis或内存作为Session存储，通过OnlineSessionDAO进行会话数据管理。

### 主要功能特性

- **实时在线用户监控**：提供实时的在线用户列表展示
- **多维度过滤查询**：支持按IP地址、登录名称等条件筛选
- **批量强制下线**：支持单个或批量用户强制下线操作
- **权限控制**：严格的权限验证机制
- **会话状态跟踪**：完整的会话生命周期管理

## 系统架构

```mermaid
graph TB
subgraph "前端层"
A[在线用户页面] --> B[表格展示组件]
A --> C[搜索过滤组件]
end
subgraph "控制器层"
D[SysUserOnlineController] --> E[权限验证]
D --> F[业务逻辑处理]
end
subgraph "服务层"
G[ISysUserOnlineService] --> H[SysUserOnlineServiceImpl]
H --> I[数据访问层]
end
subgraph "数据层"
I --> J[SysUserOnlineMapper]
I --> K[数据库表]
end
subgraph "会话管理层"
L[OnlineSessionDAO] --> M[OnlineSession]
L --> N[会话同步机制]
end
subgraph "配置层"
O[Shiro配置] --> P[Session管理]
O --> Q[权限配置]
end
A --> D
D --> G
G --> L
L --> O
```

**图表来源**
- [SysUserOnlineController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysUserOnlineController.java#L1-L89)
- [SysUserOnlineServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysUserOnlineServiceImpl.java#L1-L141)
- [OnlineSessionDAO.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/session/OnlineSessionDAO.java#L1-L118)

## 核心组件

### 控制器组件

SysUserOnlineController是在线用户监控的主要入口点，负责处理所有与在线用户相关的HTTP请求。

**主要职责**：
- 提供在线用户列表查询接口
- 处理强制下线操作
- 管理权限验证
- 响应数据格式化

### 服务组件

ISysUserOnlineService定义了在线用户服务的核心接口，SysUserOnlineServiceImpl提供了具体的实现。

**核心方法**：
- `selectUserOnlineList()`：查询在线用户列表
- `forceLogout()`：执行强制下线操作
- `removeUserCache()`：清理用户缓存
- `saveOnline()`：保存会话信息

### 会话管理组件

OnlineSessionDAO负责会话数据的持久化和同步，是连接Shiro框架和数据库的关键组件。

**核心功能**：
- 会话读取和写入
- 数据库同步机制
- 会话状态管理
- 异步处理机制

**章节来源**
- [SysUserOnlineController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysUserOnlineController.java#L1-L89)
- [ISysUserOnlineService.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/ISysUserOnlineService.java#L1-L76)
- [OnlineSessionDAO.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/session/OnlineSessionDAO.java#L1-L118)

## API接口详解

### 分页查询在线用户列表

#### GET /monitor/online/list

**功能描述**：分页查询在线用户列表，支持多维度过滤。

**请求参数**：

| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| ipaddr | String | 否 | 登录IP地址过滤条件 |
| loginName | String | 否 | 登录名称过滤条件 |
| pageSize | Integer | 否 | 每页显示数量（默认10） |
| pageNum | Integer | 否 | 当前页码（默认1） |

**响应数据结构**：

```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "rows": [
      {
        "sessionId": "session_123456",
        "loginName": "admin",
        "deptName": "研发部",
        "ipaddr": "192.168.1.100",
        "loginLocation": "北京市",
        "browser": "Chrome",
        "os": "Windows 10",
        "status": "on_line",
        "startTimestamp": "2024-01-15 09:30:00",
        "lastAccessTime": "2024-01-15 14:20:00",
        "expireTime": 1800000
      }
    ],
    "total": 15
  }
}
```

**关键字段说明**：

| 字段名 | 类型 | 描述 |
|--------|------|------|
| sessionId | String | 会话唯一标识符 |
| loginName | String | 登录用户名 |
| deptName | String | 部门名称 |
| ipaddr | String | 主机IP地址 |
| loginLocation | String | 登录地理位置 |
| browser | String | 浏览器类型 |
| os | String | 操作系统 |
| status | String | 会话状态（on_line/off_line） |
| startTimestamp | DateTime | 会话开始时间 |
| lastAccessTime | DateTime | 最后访问时间 |
| expireTime | Long | 会话超时时间（毫秒） |

### 强制用户下线

#### DELETE /monitor/online/batchForceLogout

**功能描述**：批量强制用户下线，支持单个或多个用户同时下线。

**请求参数**：

| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| ids | String | 是 | 以逗号分隔的会话ID列表 |

**请求示例**：
```json
{
  "ids": "session_123456,session_789012,session_345678"
}
```

**响应结果**：

| 状态码 | 描述 |
|--------|------|
| 200 | 操作成功 |
| 400 | 用户已下线或当前登录用户无法强退 |

**处理流程**：

```mermaid
flowchart TD
A[接收下线请求] --> B{验证权限}
B --> |无权限| C[返回权限错误]
B --> |有权限| D{检查会话是否存在}
D --> |不存在| E[返回用户已下线]
D --> |存在| F{检查是否为当前用户}
F --> |是当前用户| G[返回无法强退当前用户]
F --> |非当前用户| H[执行下线操作]
H --> I[删除会话数据]
I --> J[更新状态为离线]
J --> K[清理用户缓存]
K --> L[返回成功响应]
```

**图表来源**
- [SysUserOnlineController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysUserOnlineController.java#L58-L87)

**章节来源**
- [SysUserOnlineController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysUserOnlineController.java#L44-L87)

## 数据模型

### SysUserOnline实体类

SysUserOnline是在线用户数据的核心模型，包含了用户会话的所有关键信息。

**属性定义**：

| 属性名 | 类型 | 描述 | 必填 |
|--------|------|------|------|
| sessionId | String | 会话唯一标识符 | 是 |
| deptName | String | 部门名称 | 是 |
| loginName | String | 登录用户名 | 是 |
| ipaddr | String | 登录IP地址 | 是 |
| loginLocation | String | 登录地理位置 | 否 |
| browser | String | 浏览器类型 | 否 |
| os | String | 操作系统 | 否 |
| startTimestamp | Date | 会话开始时间 | 是 |
| lastAccessTime | Date | 最后访问时间 | 是 |
| expireTime | Long | 会话超时时间 | 是 |
| status | OnlineStatus | 会话状态 | 是 |

**状态枚举**：

```mermaid
classDiagram
class OnlineStatus {
<<enumeration>>
+on_line : 在线
+off_line : 离线
+getInfo() String
}
class SysUserOnline {
+String sessionId
+String deptName
+String loginName
+String ipaddr
+String loginLocation
+String browser
+String os
+Date startTimestamp
+Date lastAccessTime
+Long expireTime
+OnlineStatus status
+getSessionId() String
+setSessionId(String) void
+getStatus() OnlineStatus
+setStatus(OnlineStatus) void
}
SysUserOnline --> OnlineStatus : uses
```

**图表来源**
- [SysUserOnline.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysUserOnline.java#L1-L178)
- [OnlineStatus.java](file://ruoyi-common/src/main/java/com/ruoyi/common/enums/OnlineStatus.java#L1-L23)

**章节来源**
- [SysUserOnline.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysUserOnline.java#L1-L178)
- [OnlineStatus.java](file://ruoyi-common/src/main/java/com/ruoyi/common/enums/OnlineStatus.java#L1-L23)

## 会话管理机制

### 数据来源

在线用户数据来源于以下两种存储方式：

1. **Redis存储**：高性能的分布式缓存存储
2. **内存存储**：本地JVM内存存储

### OnlineSessionDAO管理机制

OnlineSessionDAO是会话数据管理的核心组件，负责会话数据的持久化和同步。

**同步策略**：

```mermaid
sequenceDiagram
participant Client as 客户端
participant Controller as 控制器
participant Service as 服务层
participant DAO as OnlineSessionDAO
participant ShiroService as SysShiroService
participant Database as 数据库
Client->>Controller : 请求在线用户列表
Controller->>Service : 查询在线用户
Service->>DAO : 读取会话数据
DAO->>ShiroService : 获取会话信息
ShiroService->>Database : 查询用户在线信息
Database-->>ShiroService : 返回用户数据
ShiroService-->>DAO : 返回OnlineSession
DAO-->>Service : 返回会话对象
Service-->>Controller : 返回用户列表
Controller-->>Client : 返回JSON响应
```

**图表来源**
- [OnlineSessionDAO.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/session/OnlineSessionDAO.java#L52-L93)
- [SysUserOnlineServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysUserOnlineServiceImpl.java#L30-L40)

**同步机制特点**：

1. **定时同步**：默认每1分钟同步一次会话数据
2. **增量同步**：只同步发生变化的会话属性
3. **异步处理**：使用异步线程池处理数据同步
4. **访客优化**：对访客用户跳过数据库同步

### 会话状态流转

```mermaid
stateDiagram-v2
[*] --> 创建会话
创建会话 --> 在线状态 : 用户登录成功
在线状态 --> 活跃状态 : 用户正常操作
活跃状态 --> 在线状态 : 操作完成
在线状态 --> 过期状态 : 超时未访问
在线状态 --> 强制下线 : 管理员操作
过期状态 --> 已删除 : 自动清理
强制下线 --> 已删除 : 手动清理
已删除 --> [*]
```

**章节来源**
- [OnlineSessionDAO.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/session/OnlineSessionDAO.java#L1-L118)
- [OnlineSession.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/session/OnlineSession.java#L1-L166)

## 权限控制

### 权限配置

系统采用细粒度的权限控制机制，确保只有授权用户才能执行相关操作。

**权限列表**：

| 权限标识 | 描述 | 适用场景 |
|----------|------|----------|
| monitor:online:view | 查看在线用户页面 | 访问在线用户监控界面 |
| monitor:online:list | 查询在线用户列表 | 执行在线用户查询操作 |
| monitor:online:forceLogout | 强制用户下线 | 执行单个用户强制下线 |
| monitor:online:batchForceLogout | 批量强制用户下线 | 执行批量强制下线操作 |

### 权限验证流程

```mermaid
flowchart TD
A[用户发起请求] --> B{检查登录状态}
B --> |未登录| C[返回401未授权]
B --> |已登录| D{验证页面权限}
D --> |无权限| E[返回403禁止访问]
D --> |有权限| F{验证操作权限}
F --> |无权限| G[返回403禁止访问]
F --> |有权限| H[执行业务逻辑]
H --> I[返回操作结果]
```

**权限注解使用**：

- `@RequiresPermissions("monitor:online:view")`：用于页面访问权限
- `@RequiresPermissions("monitor:online:list")`：用于列表查询权限
- `@RequiresPermissions(value = {"monitor:online:batchForceLogout", "monitor:online:forceLogout"}, logical = Logical.OR)`：用于强制下线权限

**章节来源**
- [SysUserOnlineController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysUserOnlineController.java#L41-L87)

## 前端集成

### 页面布局

在线用户监控页面采用现代化的Web设计，提供直观的用户界面。

**页面元素**：

1. **搜索区域**：支持IP地址和登录名称过滤
2. **操作按钮**：批量强制下线功能
3. **数据表格**：展示在线用户详细信息
4. **状态指示**：实时显示用户在线状态

### 前端交互流程

```mermaid
sequenceDiagram
participant User as 用户
participant Frontend as 前端页面
participant Controller as 后端控制器
participant Backend as 后端服务
User->>Frontend : 访问在线用户页面
Frontend->>Controller : GET /monitor/online/list
Controller->>Backend : 查询在线用户
Backend-->>Controller : 返回用户列表
Controller-->>Frontend : 返回JSON数据
Frontend-->>User : 显示用户列表
User->>Frontend : 选择用户并点击强制下线
Frontend->>Controller : POST /monitor/online/batchForceLogout
Controller->>Backend : 执行强制下线
Backend-->>Controller : 返回操作结果
Controller-->>Frontend : 返回成功响应
Frontend-->>User : 显示操作结果
```

**图表来源**
- [online.html](file://ruoyi-admin/src/main/resources/templates/monitor/online/online.html#L1-L152)

### 前端安全处理

1. **权限检查**：动态显示/隐藏操作按钮
2. **确认对话框**：防止误操作
3. **状态反馈**：实时显示操作结果
4. **自动刷新**：操作完成后刷新列表

**章节来源**
- [online.html](file://ruoyi-admin/src/main/resources/templates/monitor/online/online.html#L1-L152)

## 配置说明

### Shiro会话配置

系统通过application.yml进行Shiro会话相关配置：

**核心配置项**：

| 配置项 | 默认值 | 描述 |
|--------|--------|------|
| shiro.session.expireTime | 30 | Session超时时间（分钟） |
| shiro.session.dbSyncPeriod | 1 | 数据库同步周期（分钟） |
| shiro.session.validationInterval | 10 | 会话验证间隔（分钟） |
| shiro.session.maxSession | -1 | 同一用户最大会话数 |

### 数据库配置

**表结构说明**：

```sql
CREATE TABLE sys_user_online (
    sessionId VARCHAR(50) PRIMARY KEY COMMENT '会话编号',
    deptName VARCHAR(50) COMMENT '部门名称',
    loginName VARCHAR(50) COMMENT '登录名称',
    ipaddr VARCHAR(50) COMMENT '主机',
    loginLocation VARCHAR(50) COMMENT '登录地点',
    browser VARCHAR(50) COMMENT '浏览器',
    os VARCHAR(50) COMMENT '操作系统',
    startTimestamp DATETIME COMMENT 'session创建时间',
    lastAccessTime DATETIME COMMENT 'session最后访问时间',
    expireTime BIGINT COMMENT '超时时间',
    status VARCHAR(10) DEFAULT 'on_line' COMMENT '在线状态'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='在线用户记录';
```

### 性能优化配置

1. **会话同步优化**：合理设置dbSyncPeriod避免频繁写入
2. **查询性能优化**：为常用查询字段建立索引
3. **缓存策略**：结合Redis提升查询性能
4. **分页配置**：合理设置pageSize避免大数据量查询

**章节来源**
- [application.yml](file://ruoyi-admin/src/main/resources/application.yml#L100-L130)

## 故障排除

### 常见问题及解决方案

**问题1：在线用户列表为空**
- **原因**：会话数据未正确同步或用户未登录
- **解决**：检查Shiro配置和会话同步机制

**问题2：强制下线失败**
- **原因**：权限不足或会话已过期
- **解决**：验证用户权限和会话有效性

**问题3：会话状态不准确**
- **原因**：数据库同步延迟或并发问题
- **解决**：调整同步周期和增加并发控制

### 监控指标

**关键监控点**：

1. **在线用户数量**：实时统计在线用户总数
2. **会话同步延迟**：监控数据库同步时间
3. **强制下线成功率**：统计操作成功率
4. **权限验证耗时**：监控权限检查性能

### 日志记录

系统记录以下关键操作日志：

- 在线用户查询操作
- 强制下线操作记录
- 权限验证失败记录
- 会话同步异常记录

**章节来源**
- [SysUserOnlineServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysUserOnlineServiceImpl.java#L1-L141)
- [OnlineSessionDAO.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/session/OnlineSessionDAO.java#L52-L93)