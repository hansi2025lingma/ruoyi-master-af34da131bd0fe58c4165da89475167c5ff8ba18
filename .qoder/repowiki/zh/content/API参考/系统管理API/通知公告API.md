# 通知公告API文档

<cite>
**本文档中引用的文件**
- [SysNoticeController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysNoticeController.java)
- [SysNotice.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysNotice.java)
- [ISysNoticeService.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/ISysNoticeService.java)
- [SysNoticeServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysNoticeServiceImpl.java)
- [SysNoticeMapper.java](file://ruoyi-system/src/main/java/com/ruoyi/system/mapper/SysNoticeMapper.java)
- [SysNoticeMapper.xml](file://ruoyi-system/src/main/resources/mapper/system/SysNoticeMapper.xml)
- [Xss.java](file://ruoyi-common/src/main/java/com/ruoyi/common/xss/Xss.java)
- [XssValidator.java](file://ruoyi-common/src/main/java/com/ruoyi/common/xss/XssValidator.java)
- [PermissionConstants.java](file://ruoyi-common/src/main/java/com/ruoyi/common/constant/PermissionConstants.java)
- [notice.html](file://ruoyi-admin/src/main/resources/templates/system/notice/notice.html)
- [add.html](file://ruoyi-admin/src/main/resources/templates/system/notice/add.html)
- [edit.html](file://ruoyi-admin/src/main/resources/templates/system/notice/edit.html)
- [view.html](file://ruoyi-admin/src/main/resources/templates/system/notice/view.html)
</cite>

## 目录
1. [简介](#简介)
2. [项目架构](#项目架构)
3. [核心数据模型](#核心数据模型)
4. [RESTful API端点](#restful-api端点)
5. [权限控制系统](#权限控制系统)
6. [安全过滤机制](#安全过滤机制)
7. [富文本处理](#富文本处理)
8. [字典配置](#字典配置)
9. [请求响应示例](#请求响应示例)
10. [错误处理](#错误处理)
11. [最佳实践](#最佳实践)

## 简介

通知公告模块是RuoYi框架中的重要功能组件，提供了完整的公告信息发布、管理和展示功能。该模块支持多种公告类型（通知、公告），具备完善的安全防护机制，并集成了富文本编辑功能。

### 主要特性

- **多类型公告支持**：区分通知（1）和公告（2）
- **状态管理**：正常（0）和关闭（1）两种状态
- **富文本编辑**：基于Summernote的可视化编辑器
- **安全防护**：XSS攻击防护和内容过滤
- **权限控制**：基于Shiro的细粒度权限管理
- **富媒体支持**：图片上传和嵌入功能

## 项目架构

```mermaid
graph TB
subgraph "前端层"
A[notice.html<br/>公告列表页面]
B[add.html<br/>新增公告页面]
C[edit.html<br/>编辑公告页面]
D[view.html<br/>查看公告页面]
end
subgraph "控制层"
E[SysNoticeController<br/>公告控制器]
end
subgraph "服务层"
F[ISysNoticeService<br/>公告服务接口]
G[SysNoticeServiceImpl<br/>公告服务实现]
end
subgraph "数据访问层"
H[SysNoticeMapper<br/>公告数据映射]
I[SysNoticeMapper.xml<br/>SQL映射配置]
end
subgraph "数据模型层"
J[SysNotice<br/>公告实体类]
end
subgraph "安全层"
K[Xss<br/>XSS注解]
L[XssValidator<br/>XSS验证器]
M[XssFilter<br/>XSS过滤器]
end
subgraph "数据库"
N[(sys_notice<br/>公告表)]
end
A --> E
B --> E
C --> E
D --> E
E --> F
F --> G
G --> H
H --> I
I --> N
J --> H
K --> L
L --> M
```

**图表来源**
- [SysNoticeController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysNoticeController.java#L1-L126)
- [SysNoticeServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysNoticeServiceImpl.java#L1-L83)
- [SysNoticeMapper.xml](file://ruoyi-system/src/main/resources/mapper/system/SysNoticeMapper.xml#L1-L85)

## 核心数据模型

### SysNotice 实体类

公告实体类包含了公告的所有核心属性和业务逻辑。

```mermaid
classDiagram
class SysNotice {
+Long noticeId
+String noticeTitle
+String noticeType
+String noticeContent
+String status
+String createBy
+Date createTime
+String updateBy
+Date updateTime
+String remark
+getNoticeId() Long
+setNoticeId(Long) void
+getNoticeTitle() String
+setNoticeTitle(String) void
+getNoticeType() String
+setNoticeType(String) void
+getNoticeContent() String
+setNoticeContent(String) void
+getStatus() String
+setStatus(String) void
+toString() String
}
class BaseEntity {
+String createBy
+Date createTime
+String updateBy
+Date updateTime
+String remark
}
SysNotice --|> BaseEntity : 继承
```

**图表来源**
- [SysNotice.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysNotice.java#L15-L103)

### 数据库表结构

| 字段名 | 类型 | 长度 | 是否主键 | 默认值 | 描述 |
|--------|------|------|----------|--------|------|
| notice_id | BIGINT | - | 是 | - | 公告ID，自增主键 |
| notice_title | VARCHAR | 50 | 否 | - | 公告标题，最大50字符 |
| notice_type | CHAR | 1 | 否 | - | 公告类型（1通知 2公告） |
| notice_content | LONGTEXT | - | 否 | NULL | 公告内容，富文本格式 |
| status | CHAR | 1 | 否 | '0' | 公告状态（0正常 1关闭） |
| create_by | VARCHAR | 64 | 否 | '' | 创建者用户名 |
| create_time | DATETIME | - | 否 | - | 创建时间 |
| update_by | VARCHAR | 64 | 否 | '' | 更新者用户名 |
| update_time | DATETIME | - | 否 | - | 更新时间 |
| remark | VARCHAR | 255 | 否 | NULL | 备注信息 |

**节来源**
- [SysNotice.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysNotice.java#L15-L103)
- [SysNoticeMapper.xml](file://ruoyi-system/src/main/resources/mapper/system/SysNoticeMapper.xml#L174-L190)

## RESTful API端点

### 公告列表查询

**端点**: `POST /system/notice/list`  
**权限**: `system:notice:list`  
**描述**: 分页查询公告列表，支持条件筛选

| 参数名 | 类型 | 必填 | 描述 | 示例 |
|--------|------|------|------|------|
| noticeTitle | String | 否 | 公告标题（模糊匹配） | "系统维护通知" |
| noticeType | String | 否 | 公告类型（1通知 2公告） | "1" |
| createBy | String | 否 | 创建者用户名（模糊匹配） | "admin" |

**请求示例**:
```json
{
  "noticeTitle": "系统维护",
  "noticeType": "1",
  "createBy": "admin",
  "pageNum": 1,
  "pageSize": 10
}
```

**响应示例**:
```json
{
  "code": 200,
  "msg": "查询成功",
  "data": {
    "rows": [
      {
        "noticeId": 1,
        "noticeTitle": "系统维护通知",
        "noticeType": "1",
        "status": "0",
        "createBy": "admin",
        "createTime": "2024-01-15 10:30:00"
      }
    ],
    "total": 1
  }
}
```

### 新增公告

**端点**: `POST /system/notice/add`  
**权限**: `system:notice:add`  
**描述**: 创建新的公告信息

| 参数名 | 类型 | 必填 | 描述 | 验证规则 |
|--------|------|------|------|----------|
| noticeTitle | String | 是 | 公告标题 | 非空，最大50字符，XSS过滤 |
| noticeType | String | 是 | 公告类型 | 枚举值：1（通知）、2（公告） |
| noticeContent | String | 是 | 公告内容 | 富文本格式，长度无限制 |
| status | String | 是 | 公告状态 | 枚举值：0（正常）、1（关闭） |
| remark | String | 否 | 备注信息 | 最大255字符 |

**请求示例**:
```json
{
  "noticeTitle": "春节放假通知",
  "noticeType": "2",
  "noticeContent": "<p>公司将于春节期间放假，请各位同事提前安排工作。</p>",
  "status": "0",
  "remark": "重要通知"
}
```

### 修改公告

**端点**: `POST /system/notice/edit`  
**权限**: `system:notice:edit`  
**描述**: 更新现有公告信息

**请求参数**:
- `noticeId`: 公告ID（路径参数）
- 其他字段与新增公告相同

**请求示例**:
```json
{
  "noticeId": 1,
  "noticeTitle": "春节放假通知（修正版）",
  "noticeType": "2",
  "noticeContent": "<p>公司将于春节期间放假，具体时间为1月20日至2月5日。</p>",
  "status": "0"
}
```

### 删除公告

**端点**: `POST /system/notice/remove`  
**权限**: `system:notice:remove`  
**描述**: 批量删除公告

| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| ids | String | 是 | 公告ID列表，逗号分隔 |

**请求示例**:
```json
{
  "ids": "1,2,3"
}
```

### 查看公告详情

**端点**: `GET /system/notice/view/{noticeId}`  
**权限**: `system:notice:list`  
**描述**: 获取指定公告的详细信息

**路径参数**:
- `noticeId`: 公告ID

**响应示例**:
```json
{
  "code": 200,
  "msg": "查询成功",
  "data": {
    "noticeId": 1,
    "noticeTitle": "系统维护通知",
    "noticeType": "1",
    "noticeContent": "<p>系统将于今晚进行维护，预计影响时间为2小时。</p>",
    "status": "0",
    "createBy": "admin",
    "createTime": "2024-01-15 10:30:00",
    "updateBy": "admin",
    "updateTime": "2024-01-15 11:00:00"
  }
}
```

**节来源**
- [SysNoticeController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysNoticeController.java#L40-L125)

## 权限控制系统

### Shiro权限标识

通知公告模块采用基于Shiro的权限控制体系，每个操作都有对应的权限标识：

| 操作 | 权限标识 | 描述 |
|------|----------|------|
| 查看公告列表 | `system:notice:list` | 查询公告列表权限 |
| 查看公告详情 | `system:notice:list` | 查看单个公告详情权限 |
| 新增公告 | `system:notice:add` | 创建新公告权限 |
| 修改公告 | `system:notice:edit` | 编辑现有公告权限 |
| 删除公告 | `system:notice:remove` | 删除公告权限 |
| 查看公告页面 | `system:notice:view` | 访问公告管理页面权限 |

### 权限验证流程

```mermaid
sequenceDiagram
participant User as 用户
participant Controller as 控制器
participant Shiro as Shiro权限框架
participant Service as 业务服务
User->>Controller : 发起API请求
Controller->>Shiro : 验证权限(system : notice : add)
Shiro->>Shiro : 检查用户权限
alt 权限验证通过
Shiro-->>Controller : 权限验证成功
Controller->>Service : 调用业务方法
Service-->>Controller : 返回业务结果
Controller-->>User : 返回成功响应
else 权限验证失败
Shiro-->>Controller : 权限不足
Controller-->>User : 返回403 Forbidden
end
```

**图表来源**
- [SysNoticeController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysNoticeController.java#L35-L125)

### 权限常量定义

系统定义了通用的权限常量，便于统一管理：

| 常量名 | 值 | 用途 |
|--------|-----|------|
| `ADD_PERMISSION` | "add" | 新增权限 |
| `EDIT_PERMISSION` | "edit" | 修改权限 |
| `REMOVE_PERMISSION` | "remove" | 删除权限 |
| `EXPORT_PERMISSION` | "export" | 导出权限 |
| `VIEW_PERMISSION` | "view" | 查看权限 |
| `LIST_PERMISSION` | "list" | 列表权限 |

**节来源**
- [PermissionConstants.java](file://ruoyi-common/src/main/java/com/ruoyi/common/constant/PermissionConstants.java#L1-L28)

## 安全过滤机制

### XSS防护体系

通知公告模块实现了多层次的XSS攻击防护机制：

```mermaid
flowchart TD
A[用户输入] --> B{XSS注解验证}
B --> |验证失败| C[返回错误信息]
B --> |验证通过| D{XSS过滤器检查}
D --> |发现恶意内容| E[内容被过滤]
D --> |内容安全| F[进入业务处理]
E --> F
F --> G[数据库存储]
H[前端渲染] --> I{HTML转义处理}
I --> |需要转义| J[HTML特殊字符转义]
I --> |无需转义| K[直接显示]
J --> L[安全显示给用户]
K --> L
```

**图表来源**
- [Xss.java](file://ruoyi-common/src/main/java/com/ruoyi/common/xss/Xss.java#L1-L28)
- [XssValidator.java](file://ruoyi-common/src/main/java/com/ruoyi/common/xss/XssValidator.java#L1-L38)

### XSS注解验证

在公告标题字段上应用了自定义的XSS验证注解：

```java
@Xss(message = "公告标题不能包含脚本字符")
@NotBlank(message = "公告标题不能为空")
@Size(min = 0, max = 50, message = "公告标题不能超过50个字符")
public String getNoticeTitle() {
    return noticeTitle;
}
```

### XSS验证器实现

XSS验证器使用正则表达式检测潜在的恶意HTML标签：

```java
private static final String HTML_PATTERN = "<(\\S*?)[^>]*>.*?|<.*? />";

@Override
public boolean isValid(String value, ConstraintValidatorContext context) {
    if (StringUtils.isBlank(value)) {
        return true;
    }
    return !containsHtml(value);
}
```

### HTML过滤器

系统还提供了全局的HTML过滤器，对所有请求进行二次防护：

- 移除注释标签
- 过滤危险属性
- 限制允许的HTML元素
- 转义特殊字符

**节来源**
- [Xss.java](file://ruoyi-common/src/main/java/com/ruoyi/common/xss/Xss.java#L1-L28)
- [XssValidator.java](file://ruoyi-common/src/main/java/com/ruoyi/common/xss/XssValidator.java#L1-L38)

## 富文本处理

### Summernote编辑器集成

通知公告模块集成了强大的富文本编辑器Summernote，支持丰富的文本格式和多媒体内容：

```mermaid
graph LR
A[用户编辑] --> B[Summernote编辑器]
B --> C[富文本内容]
C --> D[内容验证]
D --> E[数据库存储]
F[内容展示] --> G[HTML渲染]
G --> H[安全过滤]
H --> I[用户界面显示]
J[图片上传] --> K[文件处理]
K --> L[图片嵌入]
L --> M[富文本中显示]
```

**图表来源**
- [add.html](file://ruoyi-admin/src/main/resources/templates/system/notice/add.html#L50-L70)
- [edit.html](file://ruoyi-admin/src/main/resources/templates/system/notice/edit.html#L50-L70)

### 图片上传功能

编辑器支持图片上传和嵌入：

| 功能 | 实现方式 | 描述 |
|------|----------|------|
| 图片上传 | AJAX异步上传 | 支持拖拽和点击选择图片 |
| 文件格式 | 多格式支持 | JPG、PNG、GIF等常见格式 |
| 上传大小 | 限制控制 | 可配置的文件大小限制 |
| 错误处理 | 友好提示 | 上传失败时的错误信息显示 |

### 内容存储格式

富文本内容以HTML格式存储在数据库中，支持：
- 文本样式（粗体、斜体、下划线）
- 列表和表格
- 链接和图片
- 代码块和引用

**节来源**
- [add.html](file://ruoyi-admin/src/main/resources/templates/system/notice/add.html#L50-L98)
- [edit.html](file://ruoyi-admin/src/main/resources/templates/system/notice/edit.html#L50-L103)

## 字典配置

### 公告类型字典

系统预定义了公告类型的字典配置：

| 字典编码 | 字典名称 | 字典类型 | 字典值 | 排序 | 状态 | 备注 |
|----------|----------|----------|--------|------|------|------|
| sys_notice_type | 通知类型 | sys_notice_type | 1 | 1 | Y | 通知 |
| sys_notice_type | 通知类型 | sys_notice_type | 2 | 2 | N | 公告 |

### 公告状态字典

公告状态的字典配置：

| 字典编码 | 字典名称 | 字典类型 | 字典值 | 排序 | 状态 | 备注 |
|----------|----------| 字典类型 | 字典值 | 排序 | 状态 | 备注 |
| sys_notice_status | 通知状态 | sys_notice_status | 0 | 1 | Y | 正常 |
| sys_notice_status | 通知状态 | sys_notice_status | 1 | 2 | N | 关闭 |

### 字典查询接口

前端可以通过以下方式获取字典数据：

```javascript
// 获取公告类型字典
var types = [[${@dict.getType('sys_notice_type')}]]

// 获取公告状态字典  
var datas = [[${@dict.getType('sys_notice_status')}]]
```

**节来源**
- [notice.html](file://ruoyi-admin/src/main/resources/templates/system/notice/notice.html#L20-L35)

## 请求响应示例

### 成功响应格式

所有API接口都遵循统一的成功响应格式：

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    // 具体业务数据
  }
}
```

### 分页响应格式

列表查询返回分页数据：

```json
{
  "code": 200,
  "msg": "查询成功",
  "data": {
    "rows": [
      // 数据列表
    ],
    "total": 100
  }
}
```

### 错误响应格式

当发生错误时，返回标准化的错误响应：

```json
{
  "code": 500,
  "msg": "操作失败：参数验证失败",
  "data": null
}
```

### 特定场景响应

#### 公告不存在
```json
{
  "code": 500,
  "msg": "公告不存在或已删除",
  "data": null
}
```

#### 权限不足
```json
{
  "code": 403,
  "msg": "您没有权限执行此操作",
  "data": null
}
```

## 错误处理

### 常见错误类型

| 错误代码 | 错误信息 | 原因 | 解决方案 |
|----------|----------|------|----------|
| 400 | 参数验证失败 | 请求参数不符合要求 | 检查必填参数和格式 |
| 403 | 权限不足 | 用户缺少相应权限 | 联系管理员分配权限 |
| 500 | 服务器内部错误 | 系统异常 | 查看服务器日志 |
| 500 | 公告不存在 | ID无效或已删除 | 检查公告ID |

### 错误处理流程

```mermaid
flowchart TD
A[API请求] --> B{参数验证}
B --> |验证失败| C[返回400错误]
B --> |验证通过| D{权限检查}
D --> |权限不足| E[返回403错误]
D --> |权限通过| F{业务处理}
F --> |业务异常| G[返回500错误]
F --> |处理成功| H[返回200成功]
C --> I[记录错误日志]
E --> I
G --> I
I --> J[错误响应]
```

### 日志记录

系统会自动记录所有API调用的日志，包括：
- 请求时间
- 用户信息
- 请求参数
- 响应结果
- 异常信息

## 最佳实践

### 开发建议

1. **权限控制**：确保每个API端点都正确配置了权限注解
2. **参数验证**：利用JSR-303注解进行参数验证
3. **异常处理**：统一异常处理机制，避免敏感信息泄露
4. **日志记录**：关键操作需要记录详细的审计日志
5. **性能优化**：合理使用缓存，避免频繁的数据库查询

### 安全建议

1. **输入验证**：对所有用户输入进行严格验证和过滤
2. **XSS防护**：双重防护机制，注解验证+过滤器保护
3. **CSRF防护**：启用CSRF令牌验证
4. **敏感信息**：避免在日志中记录敏感信息
5. **文件上传**：严格限制上传文件的类型和大小

### 使用建议

1. **富文本内容**：谨慎处理用户提交的富文本内容
2. **图片上传**：对上传的图片进行安全扫描
3. **批量操作**：限制批量操作的数量，防止系统过载
4. **状态管理**：及时更新公告状态，避免无效信息传播
5. **版本控制**：对于重要的公告内容，考虑版本控制机制

### 性能优化

1. **分页查询**：大数据量查询必须使用分页
2. **索引优化**：为常用查询字段建立适当索引
3. **缓存策略**：对静态数据实施缓存
4. **连接池**：合理配置数据库连接池参数
5. **监控告警**：建立API性能监控和告警机制

**节来源**
- [SysNoticeController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysNoticeController.java#L1-L126)
- [SysNoticeServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysNoticeServiceImpl.java#L1-L83)