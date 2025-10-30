# 参数配置API

<cite>
**本文档中引用的文件**
- [SysConfigController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysConfigController.java)
- [SysConfig.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysConfig.java)
- [ISysConfigService.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/ISysConfigService.java)
- [SysConfigServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysConfigServiceImpl.java)
- [SysConfigMapper.java](file://ruoyi-system/src/main/java/com/ruoyi/system/mapper/SysConfigMapper.java)
- [SysConfigMapper.xml](file://ruoyi-system/src/main/resources/mapper/system/SysConfigMapper.xml)
- [ConfigService.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/web/service/ConfigService.java)
- [Constants.java](file://ruoyi-common/src/main/java/com/ruoyi/common/constant/Constants.java)
- [UserConstants.java](file://ruoyi-common/src/main/java/com/ruoyi/common/constant/UserConstants.java)
- [config.html](file://ruoyi-admin/src/main/resources/templates/system/config/config.html)
- [add.html](file://ruoyi-admin/src/main/resources/templates/system/config/add.html)
- [edit.html](file://ruoyi-admin/src/main/resources/templates/system/config/edit.html)
</cite>

## 目录
1. [简介](#简介)
2. [系统架构](#系统架构)
3. [核心组件](#核心组件)
4. [RESTful API接口](#restful-api接口)
5. [数据模型](#数据模型)
6. [权限控制](#权限控制)
7. [缓存机制](#缓存机制)
8. [安全保护](#安全保护)
9. [使用示例](#使用示例)
10. [故障排除](#故障排除)

## 简介

RuoYi参数配置模块是一个完整的系统参数管理解决方案，提供参数的增删改查、导入导出、配置刷新等功能。该模块采用分层架构设计，支持参数缓存、权限控制和安全保护机制。

### 主要功能特性

- **参数管理**：支持参数的增删改查操作
- **批量操作**：支持批量导入、导出和删除
- **缓存机制**：参数值实时缓存，提升访问性能
- **权限控制**：基于Shiro的细粒度权限管理
- **安全保护**：敏感配置项的安全保护措施
- **配置刷新**：支持运行时配置热更新

## 系统架构

```mermaid
graph TB
subgraph "前端层"
A[参数管理页面]
B[新增参数页面]
C[编辑参数页面]
end
subgraph "控制器层"
D[SysConfigController]
end
subgraph "服务层"
E[ISysConfigService]
F[SysConfigServiceImpl]
G[ConfigService]
end
subgraph "数据访问层"
H[SysConfigMapper]
I[SysConfigMapper.xml]
end
subgraph "数据存储层"
J[(sys_config表)]
K[Redis缓存]
end
A --> D
B --> D
C --> D
D --> E
E --> F
F --> G
F --> H
H --> I
I --> J
F --> K
```

**图表来源**
- [SysConfigController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysConfigController.java#L1-L159)
- [SysConfigServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysConfigServiceImpl.java#L1-L220)
- [SysConfigMapper.java](file://ruoyi-system/src/main/java/com/ruoyi/system/mapper/SysConfigMapper.java#L1-L76)

## 核心组件

### 控制器组件

参数配置控制器负责处理HTTP请求和响应，提供RESTful API接口。

**主要职责**：
- 参数列表查询
- 参数新增、修改、删除
- 参数导入导出
- 缓存刷新操作
- 键名唯一性校验

**节来源**
- [SysConfigController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysConfigController.java#L1-L159)

### 服务组件

参数配置服务层提供业务逻辑处理和数据访问接口。

**核心接口**：
- `selectConfigById()` - 根据ID查询参数
- `selectConfigByKey()` - 根据键名查询参数值
- `selectConfigList()` - 查询参数列表
- `insertConfig()` - 新增参数
- `updateConfig()` - 修改参数
- `deleteConfigByIds()` - 批量删除参数
- `loadingConfigCache()` - 加载缓存
- `resetConfigCache()` - 重置缓存

**节来源**
- [ISysConfigService.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/ISysConfigService.java#L1-L83)
- [SysConfigServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysConfigServiceImpl.java#L1-L220)

### 数据访问组件

参数配置数据访问层负责与数据库交互。

**主要方法**：
- `selectConfig()` - 查询参数信息
- `selectConfigList()` - 查询参数列表
- `insertConfig()` - 插入参数记录
- `updateConfig()` - 更新参数记录
- `deleteConfigById()` - 删除参数记录

**节来源**
- [SysConfigMapper.java](file://ruoyi-system/src/main/java/com/ruoyi/system/mapper/SysConfigMapper.java#L1-L76)
- [SysConfigMapper.xml](file://ruoyi-system/src/main/resources/mapper/system/SysConfigMapper.xml#L1-L117)

## RESTful API接口

### 参数列表查询

**接口描述**：查询系统参数配置列表

**HTTP方法**：POST  
**URL路径**：`/system/config/list`  
**认证方式**：Shiro权限验证  
**权限标识**：`system:config:list`

**请求参数**：
| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| configName | String | 否 | 参数名称（模糊查询） |
| configKey | String | 否 | 参数键名（模糊查询） |
| configType | String | 否 | 系统内置（Y/N） |
| params[beginTime] | String | 否 | 创建开始时间 |
| params[endTime] | String | 否 | 创建结束时间 |

**请求示例**：
```json
{
  "configName": "系统配置",
  "configKey": "sys:",
  "configType": "N",
  "params": {
    "beginTime": "2024-01-01",
    "endTime": "2024-12-31"
  }
}
```

**响应体结构**：
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "rows": [
      {
        "configId": 1,
        "configName": "系统名称",
        "configKey": "sys.name",
        "configValue": "RuoYi管理系统",
        "configType": "N",
        "createTime": "2024-01-01 10:00:00"
      }
    ],
    "total": 1
  }
}
```

### 参数新增

**接口描述**：新增系统参数配置

**HTTP方法**：POST  
**URL路径**：`/system/config/add`  
**认证方式**：Shiro权限验证  
**权限标识**：`system:config:add`

**请求体结构**：
| 字段名 | 类型 | 必填 | 长度限制 | 描述 |
|--------|------|------|----------|------|
| configName | String | 是 | 最大100字符 | 参数名称 |
| configKey | String | 是 | 最大100字符 | 参数键名 |
| configValue | String | 是 | 最大500字符 | 参数键值 |
| configType | String | 否 | - | 系统内置（Y/N） |
| remark | String | 否 | - | 备注说明 |

**请求示例**：
```json
{
  "configName": "邮件服务器配置",
  "configKey": "mail.server",
  "configValue": "{\"host\":\"smtp.example.com\",\"port\":587}",
  "configType": "N",
  "remark": "SMTP邮件服务器配置"
}
```

**响应示例**：
```json
{
  "code": 200,
  "msg": "新增参数成功",
  "data": 1
}
```

### 参数修改

**接口描述**：修改系统参数配置

**HTTP方法**：POST  
**URL路径**：`/system/config/edit`  
**认证方式**：Shiro权限验证  
**权限标识**：`system:config:edit`

**请求体结构**：
| 字段名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| configId | Long | 是 | 参数主键ID |
| configName | String | 是 | 参数名称 |
| configKey | String | 是 | 参数键名 |
| configValue | String | 是 | 参数键值 |
| configType | String | 否 | 系统内置 |
| remark | String | 否 | 备注说明 |

**请求示例**：
```json
{
  "configId": 1,
  "configName": "系统名称",
  "configKey": "sys.name",
  "configValue": "RuoYi企业版",
  "configType": "N",
  "remark": "更新系统名称为企业版"
}
```

**响应示例**：
```json
{
  "code": 200,
  "msg": "修改参数成功",
  "data": 1
}
```

### 参数删除

**接口描述**：删除系统参数配置

**HTTP方法**：POST  
**URL路径**：`/system/config/remove`  
**认证方式**：Shiro权限验证  
**权限标识**：`system:config:remove`

**请求参数**：
| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| ids | String | 是 | 参数ID列表（逗号分隔） |

**请求示例**：
```json
{
  "ids": "1,2,3"
}
```

**响应示例**：
```json
{
  "code": 200,
  "msg": "删除成功",
  "data": 3
}
```

### 参数导入

**接口描述**：导出系统参数配置为Excel文件

**HTTP方法**：POST  
**URL路径**：`/system/config/export`  
**认证方式**：Shiro权限验证  
**权限标识**：`system:config:export`

**请求参数**：同列表查询参数

**响应示例**：
```json
{
  "code": 200,
  "msg": "导出成功",
  "data": "data:application/vnd.ms-excel;base64,..."
}
```

### 缓存刷新

**接口描述**：刷新系统参数缓存

**HTTP方法**：GET  
**URL路径**：`/system/config/refreshCache`  
**认证方式**：Shiro权限验证  
**权限标识**：`system:config:remove`

**响应示例**：
```json
{
  "code": 200,
  "msg": "刷新缓存成功",
  "data": true
}
```

### 键名唯一性校验

**接口描述**：校验参数键名是否唯一

**HTTP方法**：POST  
**URL路径**：`/system/config/checkConfigKeyUnique`  
**认证方式**：无特殊要求

**请求参数**：
| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| configId | Long | 否 | 参数ID（修改时必填） |
| configKey | String | 是 | 参数键名 |

**请求示例**：
```json
{
  "configId": 1,
  "configKey": "sys.name"
}
```

**响应示例**：
```json
{
  "code": 200,
  "msg": "参数键名已存在",
  "data": false
}
```

## 数据模型

### 参数配置实体类

参数配置实体类定义了系统参数的基本属性和约束。

```mermaid
classDiagram
class SysConfig {
+Long configId
+String configName
+String configKey
+String configValue
+String configType
+String createBy
+Date createTime
+String updateBy
+Date updateTime
+String remark
+getConfigId() Long
+setConfigId(Long configId)
+getConfigName() String
+setConfigName(String configName)
+getConfigKey() String
+setConfigKey(String configKey)
+getConfigValue() String
+setConfigValue(String configValue)
+getConfigType() String
+setConfigType(String configType)
}
class BaseEntity {
+String createBy
+Date createTime
+String updateBy
+Date updateTime
+String remark
}
SysConfig --|> BaseEntity
```

**图表来源**
- [SysConfig.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysConfig.java#L1-L111)

### 数据库表结构

| 字段名 | 数据类型 | 长度 | 约束 | 描述 |
|--------|----------|------|------|------|
| config_id | BIGINT | - | PRIMARY KEY | 参数主键 |
| config_name | VARCHAR | 100 | NOT NULL | 参数名称 |
| config_key | VARCHAR | 100 | NOT NULL, UNIQUE | 参数键名 |
| config_value | VARCHAR | 500 | NOT NULL | 参数键值 |
| config_type | CHAR | 1 | DEFAULT 'N' | 系统内置（Y/N） |
| create_by | VARCHAR | 64 | - | 创建者 |
| create_time | DATETIME | - | - | 创建时间 |
| update_by | VARCHAR | 64 | - | 更新者 |
| update_time | DATETIME | - | - | 更新时间 |
| remark | VARCHAR | 500 | - | 备注 |

### 参数类型说明

| configType | 含义 | 说明 |
|------------|------|------|
| Y | 系统内置 | 由系统预设，不可删除 |
| N | 用户自定义 | 用户可自由添加和修改 |

**节来源**
- [SysConfig.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysConfig.java#L1-L111)
- [SysConfigMapper.xml](file://ruoyi-system/src/main/resources/mapper/system/SysConfigMapper.xml#L1-L117)

## 权限控制

### Shiro权限标识

参数配置模块采用Shiro框架进行权限控制，每个操作都有对应的权限标识。

| 操作类型 | 权限标识 | 描述 |
|----------|----------|------|
| 查看参数管理界面 | `system:config:view` | 访问参数管理页面 |
| 查询参数列表 | `system:config:list` | 查询参数配置列表 |
| 新增参数 | `system:config:add` | 添加新的系统参数 |
| 修改参数 | `system:config:edit` | 修改现有系统参数 |
| 删除参数 | `system:config:remove` | 删除系统参数配置 |
| 导出参数 | `system:config:export` | 导出参数配置为Excel |

### 权限验证流程

```mermaid
sequenceDiagram
participant Client as 客户端
participant Controller as 控制器
participant Shiro as Shiro框架
participant Service as 服务层
Client->>Controller : 发送API请求
Controller->>Shiro : 验证权限标识
Shiro->>Shiro : 检查用户角色权限
alt 权限验证通过
Shiro-->>Controller : 权限验证成功
Controller->>Service : 调用业务方法
Service-->>Controller : 返回处理结果
Controller-->>Client : 返回成功响应
else 权限验证失败
Shiro-->>Controller : 权限验证失败
Controller-->>Client : 返回403错误
end
```

**图表来源**
- [SysConfigController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysConfigController.java#L30-L159)

### 内置参数保护

系统内置参数（configType='Y'）受到特殊保护，不允许删除操作。

**保护规则**：
- 内置参数无法通过删除接口移除
- 删除操作会检查参数类型
- 系统启动时自动加载内置参数到缓存

**节来源**
- [SysConfigServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysConfigServiceImpl.java#L100-L120)

## 缓存机制

### 缓存架构

参数配置采用Redis缓存机制，提升参数访问性能。

```mermaid
graph TB
subgraph "应用层"
A[业务代码]
B[ConfigService]
end
subgraph "缓存层"
C[Redis缓存]
end
subgraph "数据层"
D[MySQL数据库]
end
A --> B
B --> C
B --> D
subgraph "缓存策略"
E[缓存键命名规则]
F[缓存过期策略]
G[缓存更新机制]
end
C --> E
C --> F
C --> G
```

**图表来源**
- [SysConfigServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysConfigServiceImpl.java#L150-L220)
- [Constants.java](file://ruoyi-common/src/main/java/com/ruoyi/common/constant/Constants.java#L50-L60)

### 缓存配置

| 配置项 | 值 | 说明 |
|--------|-----|------|
| 缓存名称 | `sys-config` | 参数配置缓存名称 |
| 缓存键前缀 | `sys_config:` | 参数键名前缀 |
| 缓存键格式 | `sys_config:{configKey}` | 完整缓存键格式 |

### 缓存加载机制

系统启动时自动加载所有参数到缓存：

1. **初始化加载**：`@PostConstruct`注解触发
2. **全量加载**：查询所有参数配置
3. **缓存写入**：按键名格式化存储

### 缓存更新策略

| 操作类型 | 缓存处理 | 说明 |
|----------|----------|------|
| 新增参数 | 写入缓存 | 将新参数写入Redis |
| 修改参数 | 更新缓存 | 更新对应键值或重命名键 |
| 删除参数 | 删除缓存 | 移除对应缓存键 |
| 刷新缓存 | 清空重载 | 清空所有缓存并重新加载 |

### 缓存访问流程

```mermaid
flowchart TD
Start([参数访问请求]) --> CheckCache["检查缓存是否存在"]
CheckCache --> CacheExists{"缓存命中?"}
CacheExists --> |是| ReturnCache["返回缓存值"]
CacheExists --> |否| QueryDB["查询数据库"]
QueryDB --> DBExists{"数据库存在?"}
DBExists --> |是| WriteCache["写入缓存"]
DBExists --> |否| ReturnEmpty["返回空字符串"]
WriteCache --> ReturnValue["返回数据库值"]
ReturnCache --> End([结束])
ReturnValue --> End
ReturnEmpty --> End
```

**图表来源**
- [SysConfigServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysConfigServiceImpl.java#L40-L60)

**节来源**
- [SysConfigServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysConfigServiceImpl.java#L150-L220)
- [Constants.java](file://ruoyi-common/src/main/java/com/ruoyi/common/constant/Constants.java#L50-L60)

## 安全保护

### 敏感配置项保护

系统对敏感配置项实施安全保护措施，防止敏感信息泄露。

```mermaid
classDiagram
class Sensitive {
<<annotation>>
+DesensitizedType desensitizedType()
}
class DesensitizedType {
<<enumeration>>
USERNAME
PASSWORD
ID_CARD
PHONE
EMAIL
BANK_CARD
CAR_LICENSE
+desensitizer() Function~String,String~
}
class SensitiveJsonSerializer {
-DesensitizedType desensitizedType
+serialize(String, JsonGenerator, SerializerProvider)
+createContextual(SerializerProvider, BeanProperty)
-desensitization() boolean
}
Sensitive --> DesensitizedType
SensitiveJsonSerializer --> DesensitizedType
```

**图表来源**
- [Sensitive.java](file://ruoyi-common/src/main/java/com/ruoyi/common/annotation/Sensitive.java#L1-L23)
- [DesensitizedType.java](file://ruoyi-common/src/main/java/com/ruoyi/common/enums/DesensitizedType.java#L1-L58)
- [SensitiveJsonSerializer.java](file://ruoyi-common/src/main/java/com/ruoyi/common/config/serializer/SensitiveJsonSerializer.java#L1-L63)

### 脱敏类型说明

| 类型 | 描述 | 示例 |
|------|------|------|
| USERNAME | 姓名脱敏 | 张三 → 张* |
| PASSWORD | 密码脱敏 | 123456 → ****** |
| ID_CARD | 身份证脱敏 | 123456789012345678 → 1234**********5678 |
| PHONE | 手机号脱敏 | 13812345678 → 138****5678 |
| EMAIL | 邮箱脱敏 | user@example.com → u***@example.com |
| BANK_CARD | 银行卡脱敏 | 6225881234567890 → **** **** **** **** 7890 |

### 安全保护规则

1. **管理员可见**：系统管理员用户可以看到完整信息
2. **普通用户脱敏**：非管理员用户看到脱敏后的内容
3. **序列化保护**：JSON序列化时自动应用脱敏规则
4. **字段级别保护**：通过注解标记敏感字段

### 配置项分类

| 分类 | 保护级别 | 说明 |
|------|----------|------|
| 基础配置 | 低 | 系统名称、版本等基本信息 |
| 数据库配置 | 中 | 数据库连接、密码等 |
| 第三方集成 | 高 | API密钥、访问令牌等 |
| 安全配置 | 极高 | 加密密钥、签名算法等 |

**节来源**
- [Sensitive.java](file://ruoyi-common/src/main/java/com/ruoyi/common/annotation/Sensitive.java#L1-L23)
- [DesensitizedType.java](file://ruoyi-common/src/main/java/com/ruoyi/common/enums/DesensitizedType.java#L1-L58)
- [SensitiveJsonSerializer.java](file://ruoyi-common/src/main/java/com/ruoyi/common/config/serializer/SensitiveJsonSerializer.java#L1-L63)

## 使用示例

### 前端调用示例

#### 参数列表查询
```javascript
// 查询参数列表
$.ajax({
    url: '/system/config/list',
    type: 'POST',
    data: {
        configName: '邮件',
        configKey: 'mail',
        configType: 'N'
    },
    success: function(response) {
        console.log('参数列表:', response.data.rows);
    }
});
```

#### 新增参数
```javascript
// 新增参数配置
$('#form-config-add').validate({
    submitHandler: function(form) {
        $.operate.save('/system/config/add', $(form).serialize());
    }
});
```

#### 编辑参数
```javascript
// 编辑参数配置
$("#form-config-edit").validate({
    submitHandler: function(form) {
        $.operate.save('/system/config/edit', $(form).serialize());
    }
});
```

#### 刷新缓存
```javascript
// 刷新参数缓存
function refreshCache() {
    $.operate.get('/system/config/refreshCache', function(response) {
        layer.msg('缓存刷新成功');
    });
}
```

### 后端服务调用示例

#### 获取参数值
```java
// 通过服务层获取参数值
@Autowired
private ISysConfigService configService;

// 获取系统名称
String systemName = configService.selectConfigByKey("sys.name");

// 获取邮件服务器配置
String mailServer = configService.selectConfigByKey("mail.server");
```

#### 通过工具类获取参数
```java
// 通过ConfigService获取参数值
@Autowired
private ConfigService configService;

// 获取配置值
String value = configService.getKey("sys.name");
```

### 批量操作示例

#### 批量删除参数
```java
// 批量删除参数
String ids = "1,2,3,4,5";
configService.deleteConfigByIds(ids);
```

#### 导出参数配置
```java
// 导出参数配置为Excel
SysConfig config = new SysConfig();
config.setConfigName("邮件");
config.setConfigType("N");

ExcelUtil<SysConfig> util = new ExcelUtil<>(SysConfig.class);
List<SysConfig> dataList = configService.selectConfigList(config);
util.exportExcel(dataList, "参数配置");
```

**节来源**
- [config.html](file://ruoyi-admin/src/main/resources/templates/system/config/config.html#L1-L148)
- [add.html](file://ruoyi-admin/src/main/resources/templates/system/config/add.html#L1-L80)
- [edit.html](file://ruoyi-admin/src/main/resources/templates/system/config/edit.html#L1-L84)

## 故障排除

### 常见问题及解决方案

#### 1. 参数键名重复错误

**问题描述**：新增或修改参数时提示键名已存在

**解决步骤**：
1. 检查参数键名是否唯一
2. 使用键名校验接口确认
3. 修改为新的唯一键名

**排查代码**：
```java
// 键名校验
boolean isUnique = configService.checkConfigKeyUnique(config);
if (!isUnique) {
    // 键名冲突处理
}
```

#### 2. 缓存同步问题

**问题描述**：修改参数后立即查询仍返回旧值

**解决步骤**：
1. 执行缓存刷新操作
2. 检查Redis连接状态
3. 验证缓存键格式

**手动刷新缓存**：
```bash
curl -X GET "http://localhost:8080/system/config/refreshCache"
```

#### 3. 权限不足错误

**问题描述**：提示没有相应操作权限

**解决步骤**：
1. 检查用户角色权限
2. 确认Shiro权限配置
3. 验证权限标识正确性

#### 4. 内置参数删除失败

**问题描述**：尝试删除系统内置参数

**解决步骤**：
1. 检查参数类型（configType）
2. 确认参数不是系统内置
3. 如需删除，修改参数类型为"N"

### 性能优化建议

#### 1. 缓存优化
- 合理设置缓存过期时间
- 定期清理无效缓存
- 监控缓存命中率

#### 2. 数据库优化
- 为config_key字段添加索引
- 定期清理历史参数记录
- 优化查询条件

#### 3. 网络优化
- 启用HTTP压缩
- 使用CDN加速静态资源
- 合理设置浏览器缓存

### 监控指标

| 指标类型 | 监控内容 | 告警阈值 |
|----------|----------|----------|
| 响应时间 | API接口响应时间 | >500ms |
| 缓存命中率 | Redis缓存命中率 | <90% |
| 错误率 | 请求错误率 | >5% |
| 并发数 | 同时请求数 | >1000 |

**节来源**
- [SysConfigServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysConfigServiceImpl.java#L100-L120)
- [SysConfigController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysConfigController.java#L70-L90)