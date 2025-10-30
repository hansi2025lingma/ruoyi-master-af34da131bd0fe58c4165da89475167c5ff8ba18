# 岗位管理API

<cite>
**本文档中引用的文件**
- [SysPostController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysPostController.java)
- [SysPost.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysPost.java)
- [ISysPostService.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/ISysPostService.java)
- [SysPostServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysPostServiceImpl.java)
- [SysPostMapper.xml](file://ruoyi-system/src/main/resources/mapper/system/SysPostMapper.xml)
- [SysUserPost.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysUserPost.java)
- [SysUserPostMapper.java](file://ruoyi-system/src/main/java/com/ruoyi/system/mapper/SysUserPostMapper.java)
- [add.html](file://ruoyi-admin/src/main/resources/templates/system/post/add.html)
- [edit.html](file://ruoyi-admin/src/main/resources/templates/system/post/edit.html)
- [post.html](file://ruoyi-admin/src/main/resources/templates/system/post/post.html)
</cite>

## 目录
1. [简介](#简介)
2. [系统架构](#系统架构)
3. [核心数据模型](#核心数据模型)
4. [API端点详解](#api端点详解)
5. [权限控制](#权限控制)
6. [岗位与用户关联关系](#岗位与用户关联关系)
7. [操作流程示例](#操作流程示例)
8. [错误处理](#错误处理)
9. [最佳实践](#最佳实践)

## 简介

RuoYi框架的岗位管理模块提供了完整的岗位信息管理功能，包括岗位的增删改查、导入导出、状态管理等操作。该模块采用前后端分离架构，后端基于Spring Boot框架，前端使用Thymeleaf模板引擎，支持基于Shiro的权限控制。

岗位管理模块主要用于：
- 管理组织内部的各种工作岗位
- 支持岗位与用户的多对多关联关系
- 提供岗位信息的查询、新增、修改、删除功能
- 支持岗位数据的批量操作和导出
- 实现岗位状态的启用和停用管理

## 系统架构

```mermaid
graph TB
subgraph "前端层"
A[岗位管理页面] --> B[岗位列表页]
A --> C[岗位新增页]
A --> D[岗位编辑页]
end
subgraph "控制器层"
E[SysPostController] --> F[岗位管理接口]
end
subgraph "服务层"
G[ISysPostService] --> H[岗位业务逻辑]
I[SysPostServiceImpl] --> J[具体实现]
end
subgraph "数据访问层"
K[SysPostMapper] --> L[岗位数据库操作]
M[SysUserPostMapper] --> N[用户岗位关联操作]
end
subgraph "数据模型层"
O[SysPost] --> P[岗位实体]
Q[SysUserPost] --> R[用户岗位关联实体]
end
A --> E
E --> G
G --> K
G --> M
K --> O
M --> Q
```

**图表来源**
- [SysPostController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysPostController.java#L1-L157)
- [SysPostServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysPostServiceImpl.java#L1-L182)

## 核心数据模型

### 岗位实体 (SysPost)

岗位实体是系统的核心数据模型，包含岗位的基本信息和状态管理。

```mermaid
classDiagram
class SysPost {
+Long postId
+String postCode
+String postName
+String postSort
+String status
+boolean flag
+String createBy
+Date createTime
+String updateBy
+Date updateTime
+String remark
+getPostId() Long
+getPostCode() String
+getPostName() String
+getPostSort() String
+getStatus() String
+isFlag() boolean
+toString() String
}
class BaseEntity {
+String createBy
+Date createTime
+String updateBy
+Date updateTime
+String remark
}
SysPost --|> BaseEntity : 继承
```

**图表来源**
- [SysPost.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysPost.java#L15-L122)

### 用户岗位关联实体 (SysUserPost)

用户岗位关联表实现了用户与岗位之间的多对多关系。

```mermaid
classDiagram
class SysUserPost {
+Long userId
+Long postId
+getUserId() Long
+getPostId() Long
+toString() String
}
```

**图表来源**
- [SysUserPost.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysUserPost.java#L10-L45)

**章节来源**
- [SysPost.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysPost.java#L1-L123)
- [SysUserPost.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysUserPost.java#L1-L45)

## API端点详解

### 基础路径
所有岗位管理API的基础路径为：`/system/post`

### 1. 岗位列表查询

**端点**: `POST /system/post/list`  
**方法**: POST  
**权限**: `system:post:list`  
**描述**: 分页查询岗位信息列表

**请求参数**:
| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| postCode | String | 否 | 岗位编码 |
| postName | String | 否 | 岗位名称 |
| status | String | 否 | 岗位状态（0正常 1停用） |

**响应格式**:
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "rows": [
      {
        "postId": 1,
        "postCode": "ceo",
        "postName": "董事长",
        "postSort": "1",
        "status": "0",
        "flag": false,
        "createBy": "admin",
        "createTime": "2023-01-01 00:00:00"
      }
    ],
    "total": 1
  }
}
```

### 2. 岗位新增

**端点**: `POST /system/post/add`  
**方法**: POST  
**权限**: `system:post:add`  
**描述**: 新增岗位信息

**请求体**:
```json
{
  "postCode": "manager",
  "postName": "部门经理",
  "postSort": "2",
  "status": "0",
  "remark": "负责部门管理工作"
}
```

**响应**:
```json
{
  "code": 200,
  "msg": "新增岗位成功"
}
```

### 3. 岗位编辑

**端点**: `POST /system/post/edit`  
**方法**: POST  
**权限**: `system:post:edit`  
**描述**: 修改岗位信息

**请求体**:
```json
{
  "postId": 1,
  "postCode": "manager",
  "postName": "部门经理",
  "postSort": "2",
  "status": "0",
  "remark": "负责部门管理工作"
}
```

**响应**:
```json
{
  "code": 200,
  "msg": "修改岗位成功"
}
```

### 4. 岗位删除

**端点**: `POST /system/post/remove`  
**方法**: POST  
**权限**: `system:post:remove`  
**描述**: 批量删除岗位

**请求参数**:
| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| ids | String | 是 | 岗位ID字符串，逗号分隔 |

**请求示例**:
```
POST /system/post/remove
Content-Type: application/x-www-form-urlencoded

ids=1,2,3
```

**响应**:
```json
{
  "code": 200,
  "msg": "删除成功"
}
```

### 5. 岗位导出

**端点**: `POST /system/post/export`  
**方法**: POST  
**权限**: `system:post:export`  
**描述**: 导出岗位数据为Excel文件

**请求参数**: 同列表查询参数

**响应**: 返回Excel文件下载流

### 6. 岗位详情查询

**端点**: `GET /system/post/edit/{postId}`  
**方法**: GET  
**权限**: `system:post:edit`  
**描述**: 获取岗位详细信息

**路径参数**:
| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| postId | Long | 是 | 岗位ID |

**响应**:
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "post": {
      "postId": 1,
      "postCode": "ceo",
      "postName": "董事长",
      "postSort": "1",
      "status": "0",
      "remark": "公司最高管理者"
    }
  }
}
```

### 7. 岗位状态校验

**端点**: `POST /system/post/checkPostNameUnique`  
**方法**: POST  
**描述**: 校验岗位名称是否唯一

**请求参数**:
| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| postId | Long | 否 | 岗位ID（编辑时必填） |
| postName | String | 是 | 岗位名称 |

**响应**:
```json
true  // 名称唯一
false // 名称已存在
```

**章节来源**
- [SysPostController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysPostController.java#L44-L157)
- [SysPostServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysPostServiceImpl.java#L30-L181)

## 权限控制

RuoYi框架采用Shiro进行权限控制，岗位管理模块定义了以下权限标识：

### 权限标识对照表

| 权限标识 | 功能描述 | 控制器方法 |
|----------|----------|------------|
| `system:post:view` | 查看岗位管理页面 | `SysPostController.operlog()` |
| `system:post:list` | 查询岗位列表 | `SysPostController.list()` |
| `system:post:add` | 新增岗位 | `SysPostController.addSave()` |
| `system:post:edit` | 修改岗位 | `SysPostController.editSave()` |
| `system:post:remove` | 删除岗位 | `SysPostController.remove()` |
| `system:post:export` | 导出岗位数据 | `SysPostController.export()` |

### 权限验证机制

```mermaid
flowchart TD
A[用户请求] --> B{权限验证}
B --> |通过| C[执行业务逻辑]
B --> |失败| D[返回403错误]
C --> E[记录操作日志]
E --> F[返回结果]
D --> G[返回权限不足提示]
```

**图表来源**
- [SysPostController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysPostController.java#L35-L157)

**章节来源**
- [SysPostController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysPostController.java#L35-L43)

## 岗位与用户关联关系

### 关联关系图

```mermaid
erDiagram
SYS_USER {
bigint user_id PK
varchar login_name
varchar user_name
varchar email
varchar phone_number
char sex
varchar avatar
varchar password
varchar salt
varchar status
datetime create_time
bigint create_by
datetime update_time
bigint update_by
varchar remark
}
SYS_POST {
bigint post_id PK
varchar post_code
varchar post_name
varchar post_sort
varchar status
datetime create_time
varchar create_by
datetime update_time
varchar update_by
varchar remark
}
SYS_USER_POST {
bigint user_id PK,FK
bigint post_id PK,FK
}
SYS_USER ||--o{ SYS_USER_POST : "拥有"
SYS_POST ||--o{ SYS_USER_POST : "被拥有"
```

**图表来源**
- [SysUserPost.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysUserPost.java#L10-L45)
- [SysPostServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysPostServiceImpl.java#L50-L70)

### 关联关系特点

1. **多对多关系**: 一个用户可以拥有多个岗位，一个岗位也可以分配给多个用户
2. **中间表设计**: 使用`sys_user_post`作为关联表，包含`user_id`和`post_id`两个外键
3. **级联操作**: 当用户或岗位被删除时，需要同步处理关联关系
4. **状态标记**: 在查询用户岗位关联时，会设置`flag`字段标记用户是否拥有该岗位

### 岗位使用检查机制

在删除岗位前，系统会检查该岗位是否已被用户引用：

```mermaid
flowchart TD
A[开始删除岗位] --> B[获取岗位ID]
B --> C[查询岗位使用数量]
C --> D{是否有用户使用}
D --> |是| E[抛出异常，提示已分配]
D --> |否| F[执行删除操作]
E --> G[返回错误信息]
F --> H[删除成功]
```

**图表来源**
- [SysPostServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysPostServiceImpl.java#L72-L85)

**章节来源**
- [SysPostServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysPostServiceImpl.java#L50-L85)
- [SysUserPostMapper.java](file://ruoyi-system/src/main/java/com/ruoyi/system/mapper/SysUserPostMapper.java#L1-L43)

## 操作流程示例

### 1. 新增岗位流程

```mermaid
sequenceDiagram
participant U as 用户
participant C as SysPostController
participant S as SysPostService
participant M as SysPostMapper
participant V as 验证器
U->>C : GET /system/post/add
C->>U : 返回新增页面
U->>C : POST /system/post/add (表单数据)
C->>V : 验证岗位名称唯一性
V-->>C : 验证结果
C->>V : 验证岗位编码唯一性
V-->>C : 验证结果
alt 验证通过
C->>S : addSave(post)
S->>M : insertPost(post)
M-->>S : 插入结果
S-->>C : 处理结果
C-->>U : 返回成功响应
else 验证失败
C-->>U : 返回验证错误
end
```

**图表来源**
- [SysPostController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysPostController.java#L75-L93)
- [SysPostServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysPostServiceImpl.java#L100-L115)

### 2. 删除岗位流程

```mermaid
sequenceDiagram
participant U as 用户
participant C as SysPostController
participant S as SysPostService
participant M as SysPostMapper
participant UM as SysUserPostMapper
U->>C : POST /system/post/remove (ids)
C->>S : deletePostByIds(ids)
S->>M : 转换ID数组
loop 每个岗位ID
S->>M : selectPostById(postId)
M-->>S : 岗位信息
S->>UM : countUserPostById(postId)
UM-->>S : 使用数量
alt 有用户使用
S->>S : 抛出ServiceException
S-->>C : 异常信息
else 无用户使用
S->>M : deletePostByIds(postIds)
M-->>S : 删除结果
end
end
S-->>C : 最终结果
C-->>U : 返回响应
```

**图表来源**
- [SysPostServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysPostServiceImpl.java#L72-L85)

### 3. 岗位状态变更流程

岗位状态变更主要涉及启用和停用操作：

1. **状态值定义**:
   - `0`: 正常状态（启用）
   - `1`: 停用状态

2. **状态变更影响**:
   - 影响用户登录权限（某些功能可能受限）
   - 影响岗位在系统中的可见性
   - 不影响已分配的岗位数据

**章节来源**
- [SysPostController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysPostController.java#L75-L157)
- [SysPostServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysPostServiceImpl.java#L72-L181)

## 错误处理

### 常见错误类型

| 错误代码 | 错误消息 | 原因 | 解决方案 |
|----------|----------|------|----------|
| 500 | 岗位已分配,不能删除 | 岗位已被用户引用 | 先解除用户与岗位的关联再删除 |
| 403 | 权限不足 | 缺少相应权限 | 联系管理员分配权限 |
| 400 | 岗位名称已存在 | 岗位名称重复 | 使用唯一的岗位名称 |
| 400 | 岗位编码已存在 | 岗位编码重复 | 使用唯一的岗位编码 |

### 异常处理机制

```mermaid
flowchart TD
A[业务操作] --> B{发生异常}
B --> |权限异常| C[返回403]
B --> |业务异常| D[返回500+错误信息]
B --> |参数异常| E[返回400+参数错误]
B --> |其他异常| F[返回500+通用错误]
C --> G[记录日志]
D --> G
E --> G
F --> G
G --> H[返回客户端]
```

**章节来源**
- [SysPostServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysPostServiceImpl.java#L72-L85)

## 最佳实践

### 1. 岗位命名规范
- 使用简洁明确的岗位名称
- 避免使用特殊字符和过长的名称
- 建议采用职位层级命名法

### 2. 岗位编码规范
- 使用英文缩写或数字编码
- 保持编码的唯一性和可读性
- 建议采用部门+职位的组合编码

### 3. 岗位排序原则
- 按照组织架构层级排序
- 数字越小，级别越高
- 保持排序的连续性和一致性

### 4. 权限管理建议
- 定期审查岗位权限分配
- 避免过度授权
- 建立权限变更审批流程

### 5. 数据备份策略
- 定期备份岗位基础数据
- 保留岗位历史变更记录
- 建立数据恢复机制

### 6. 性能优化建议
- 合理设置分页大小
- 对频繁查询的岗位建立索引
- 使用缓存减少数据库压力

通过以上完整的API文档，开发人员可以全面了解RuoYi框架中岗位管理模块的功能特性、技术实现和使用方法，为系统的二次开发和维护提供有力支持。