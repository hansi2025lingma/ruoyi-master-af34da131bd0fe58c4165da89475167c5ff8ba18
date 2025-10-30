# 登录日志API文档

<cite>
**本文档引用的文件**
- [SysLogininforController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysLogininforController.java)
- [SysLogininfor.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysLogininfor.java)
- [ISysLogininforService.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/ISysLogininforService.java)
- [SysLogininforServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysLogininforServiceImpl.java)
- [SysLogininforMapper.java](file://ruoyi-system/src/main/java/com/ruoyi/system/mapper/SysLogininforMapper.java)
- [SysLogininforMapper.xml](file://ruoyi-system/src/main/resources/mapper/system/SysLogininforMapper.xml)
- [AsyncFactory.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/manager/factory/AsyncFactory.java)
- [AsyncManager.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/manager/AsyncManager.java)
- [SysLoginService.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/service/SysLoginService.java)
- [SysPasswordService.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/service/SysPasswordService.java)
</cite>

## 目录
1. [简介](#简介)
2. [系统架构概览](#系统架构概览)
3. [核心数据模型](#核心数据模型)
4. [API接口详解](#api接口详解)
5. [登录日志记录机制](#登录日志记录机制)
6. [查询与过滤功能](#查询与过滤功能)
7. [异常监控与查询示例](#异常监控与查询示例)
8. [性能考虑](#性能考虑)
9. [故障排除指南](#故障排除指南)
10. [总结](#总结)

## 简介

登录日志模块是RuoYi框架中的重要安全监控组件，负责记录和管理用户的登录行为。该模块提供了完整的登录日志生命周期管理功能，包括日志记录、查询、导出、删除和清理等操作。通过异步记录机制，系统能够在不影响主业务流程的情况下完整记录每次登录事件，为安全审计和异常行为监控提供可靠的数据支撑。

## 系统架构概览

登录日志模块采用分层架构设计，确保系统的可维护性和扩展性：

```mermaid
graph TB
subgraph "表现层"
A[SysLogininforController<br/>登录日志控制器]
end
subgraph "服务层"
B[ISysLogininforService<br/>服务接口]
C[SysLogininforServiceImpl<br/>服务实现]
end
subgraph "数据层"
D[SysLogininforMapper<br/>数据映射器]
E[(SysLogininfor<br/>登录日志表)]
end
subgraph "异步处理层"
F[AsyncManager<br/>异步管理器]
G[AsyncFactory<br/>异步工厂]
end
subgraph "认证层"
H[SysLoginService<br/>登录服务]
I[SysPasswordService<br/>密码服务]
end
A --> B
B --> C
C --> D
D --> E
H --> F
F --> G
G --> C
I --> F
```

**图表来源**
- [SysLogininforController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysLogininforController.java#L1-L95)
- [SysLogininforServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysLogininforServiceImpl.java#L1-L67)
- [AsyncManager.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/manager/AsyncManager.java#L1-L56)

## 核心数据模型

### SysLogininfor实体类

登录日志的核心数据模型包含了完整的登录信息记录：

| 字段名称 | 类型 | 描述 | 备注 |
|---------|------|------|------|
| infoId | Long | 日志唯一标识 | 主键自增 |
| loginName | String | 用户账号 | 支持模糊查询 |
| status | String | 登录状态 | 0：成功，1：失败 |
| ipaddr | String | 登录IP地址 | 支持IP过滤 |
| loginLocation | String | 登录地点 | 基于IP解析的地理位置 |
| browser | String | 浏览器类型 | 客户端信息 |
| os | String | 操作系统 | 客户端操作系统信息 |
| msg | String | 提示消息 | 登录结果详情 |
| loginTime | Date | 访问时间 | 精确到秒 |

```mermaid
classDiagram
class SysLogininfor {
+Long infoId
+String loginName
+String status
+String ipaddr
+String loginLocation
+String browser
+String os
+String msg
+Date loginTime
+getInfoId() Long
+getLoginName() String
+getStatus() String
+getIpaddr() String
+getLoginLocation() String
+getBrowser() String
+getOs() String
+getMsg() String
+getLoginTime() Date
+setInfoId(Long) void
+setLoginName(String) void
+setStatus(String) void
+setIpaddr(String) void
+setLoginLocation(String) void
+setBrowser(String) void
+setOs(String) void
+setMsg(String) void
+setLoginTime(Date) void
}
class BaseEntity {
<<abstract>>
+Date createTime
+String createBy
+Date updateTime
+String updateBy
+String remark
}
SysLogininfor --|> BaseEntity : 继承
```

**图表来源**
- [SysLogininfor.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysLogininfor.java#L1-L159)

**章节来源**
- [SysLogininfor.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysLogininfor.java#L1-L159)

## API接口详解

### 分页查询登录日志 - GET /logininfor/list

**接口描述**: 查询登录日志列表，支持多条件过滤和分页显示。

**请求方式**: POST

**请求URL**: `/monitor/logininfor/list`

**请求参数**:

| 参数名 | 类型 | 必填 | 描述 | 示例值 |
|--------|------|------|------|--------|
| ipaddr | String | 否 | 登录IP地址（支持模糊查询） | 192.168.1.100 |
| loginName | String | 否 | 用户账号（支持模糊查询） | admin |
| status | String | 否 | 登录状态（0：成功，1：失败） | 0 |
| beginTime | Date | 否 | 开始时间 | 2024-01-01 00:00:00 |
| endTime | Date | 否 | 结束时间 | 2024-01-31 23:59:59 |

**响应数据结构**:

```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "rows": [
      {
        "infoId": 1,
        "loginName": "admin",
        "status": "0",
        "ipaddr": "192.168.1.100",
        "loginLocation": "内网IP",
        "browser": "Chrome",
        "os": "Windows",
        "msg": "登录成功",
        "loginTime": "2024-01-15 10:30:25"
      }
    ],
    "total": 156
  }
}
```

**权限控制**: `monitor:logininfor:list`

**章节来源**
- [SysLogininforController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysLogininforController.java#L44-L50)

### 批量删除日志 - DELETE /logininfor/{infoIds}

**接口描述**: 删除指定ID的登录日志记录。

**请求方式**: POST

**请求URL**: `/monitor/logininfor/remove`

**请求参数**:

| 参数名 | 类型 | 必填 | 描述 | 示例值 |
|--------|------|------|------|--------|
| ids | String | 是 | 待删除的日志ID列表（逗号分隔） | 1,2,3,4,5 |

**响应数据**:

```json
{
  "code": 200,
  "msg": "删除成功"
}
```

**权限控制**: `monitor:logininfor:remove`

**章节来源**
- [SysLogininforController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysLogininforController.java#L60-L64)

### 清空日志 - DELETE /logininfor/clean

**接口描述**: 清空所有登录日志记录。

**请求方式**: POST

**请求URL**: `/monitor/logininfor/clean`

**响应数据**:

```json
{
  "code": 200,
  "msg": "清空成功"
}
```

**权限控制**: `monitor:logininfor:remove`

**章节来源**
- [SysLogininforController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysLogininforController.java#L66-L70)

### 导出日志 - POST /logininfor/export

**接口描述**: 导出登录日志为Excel文件。

**请求方式**: POST

**请求URL**: `/monitor/logininfor/export`

**请求参数**: 同分页查询接口参数

**响应数据**: Excel文件下载

**权限控制**: `monitor:logininfor:export`

**章节来源**
- [SysLogininforController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysLogininforController.java#L52-L58)

### 账户解锁 - POST /logininfor/unlock

**接口描述**: 解锁被锁定的用户账户。

**请求方式**: POST

**请求URL**: `/monitor/logininfor/unlock`

**请求参数**:

| 参数名 | 类型 | 必填 | 描述 | 示例值 |
|--------|------|------|------|--------|
| loginName | String | 是 | 用户账号 | admin |

**响应数据**:

```json
{
  "code": 200,
  "msg": "解锁成功"
}
```

**权限控制**: `monitor:logininfor:unlock`

**章节来源**
- [SysLogininforController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysLogininforController.java#L72-L78)

## 登录日志记录机制

### 异步记录流程

登录日志的记录采用异步处理机制，确保不会影响主业务流程的执行效率：

```mermaid
sequenceDiagram
participant Client as 客户端
participant LoginService as 登录服务
participant AsyncManager as 异步管理器
participant AsyncFactory as 异步工厂
participant LogininforService as 登录日志服务
participant Database as 数据库
Client->>LoginService : 发起登录请求
LoginService->>LoginService : 验证登录凭据
LoginService->>AsyncManager : 提交异步任务
AsyncManager->>AsyncFactory : 创建记录任务
AsyncFactory->>AsyncFactory : 获取客户端信息
AsyncFactory->>AsyncFactory : 解析用户代理
AsyncFactory->>AsyncFactory : 获取地理位置
AsyncFactory->>LogininforService : 异步插入日志
LogininforService->>Database : 执行插入操作
Note over AsyncManager,Database : 异步执行，不阻塞主线程
LoginService-->>Client : 返回登录结果
```

**图表来源**
- [SysLoginService.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/service/SysLoginService.java#L50-L188)
- [AsyncManager.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/manager/AsyncManager.java#L1-L56)
- [AsyncFactory.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/manager/factory/AsyncFactory.java#L85-L117)

### 关键记录点

系统在以下关键节点记录登录日志：

1. **验证码验证失败**: 当验证码输入错误时记录失败日志
2. **用户名或密码为空**: 当登录凭据缺失时记录失败日志  
3. **密码格式验证失败**: 当密码长度不符合要求时记录失败日志
4. **用户不存在**: 当指定用户不存在时记录失败日志
5. **用户被禁用**: 当用户账户被禁用时记录失败日志
6. **密码错误**: 当密码验证失败时记录失败日志
7. **登录成功**: 当用户成功登录时记录成功日志

**章节来源**
- [SysLoginService.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/service/SysLoginService.java#L50-L188)
- [SysPasswordService.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/service/SysPasswordService.java#L45-L84)
- [AsyncFactory.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/manager/factory/AsyncFactory.java#L85-L117)

## 查询与过滤功能

### 多维度查询支持

登录日志模块提供了强大的查询和过滤功能，支持多种组合查询条件：

```mermaid
flowchart TD
A[开始查询] --> B{检查查询条件}
B --> |有IP地址过滤| C[添加IP地址查询条件]
B --> |有状态过滤| D[添加状态查询条件]
B --> |有用户名过滤| E[添加用户名查询条件]
B --> |有时限过滤| F[添加时间范围查询条件]
C --> G[构建SQL查询]
D --> G
E --> G
F --> G
G --> H[执行数据库查询]
H --> I[返回查询结果]
style C fill:#e1f5fe
style D fill:#e8f5e8
style E fill:#fff3e0
style F fill:#fce4ec
```

**图表来源**
- [SysLogininforMapper.xml](file://ruoyi-system/src/main/resources/mapper/system/SysLogininforMapper.xml#L20-L35)

### 查询条件详解

| 查询条件 | SQL表达式 | 说明 | 示例 |
|----------|-----------|------|------|
| IP地址过滤 | `ipaddr like concat('%', #{ipaddr}, '%')` | 支持模糊匹配 | 192.168.% |
| 登录状态过滤 | `status = #{status}` | 精确匹配 | 0（成功），1（失败） |
| 用户名过滤 | `login_name like concat('%', #{loginName}, '%')` | 支持模糊匹配 | %admin% |
| 时间范围过滤 | `login_time >= #{params.beginTime} AND login_time <= #{params.endTime}` | 时间区间查询 | 2024-01-01至2024-01-31 |

**章节来源**
- [SysLogininforMapper.xml](file://ruoyi-system/src/main/resources/mapper/system/SysLogininforMapper.xml#L20-L35)

## 异常监控与查询示例

### 频繁失败登录监控

系统能够有效识别和监控异常登录行为，特别是频繁失败的登录尝试：

#### 查询最近7天内登录失败超过5次的用户

```sql
SELECT 
    login_name,
    COUNT(*) as failure_count,
    GROUP_CONCAT(DISTINCT ipaddr) as failed_ips,
    MAX(login_time) as last_failure_time
FROM 
    sys_logininfor
WHERE 
    status = '1'
    AND login_time >= DATE_SUB(NOW(), INTERVAL 7 DAY)
GROUP BY 
    login_name
HAVING 
    failure_count > 5
ORDER BY 
    failure_count DESC
```

#### 查询来自同一IP的连续失败登录

```sql
SELECT 
    ipaddr,
    COUNT(*) as consecutive_failures,
    GROUP_CONCAT(info_id ORDER BY login_time DESC) as failure_log_ids,
    MIN(login_time) as first_failure_time,
    MAX(login_time) as last_failure_time
FROM (
    SELECT 
        *,
        CASE 
            WHEN @prev_ip = ipaddr THEN @rownum := @rownum + 1
            ELSE @rownum := 1
        END AS group_num,
        @prev_ip := ipaddr
    FROM 
        sys_logininfor,
        (SELECT @prev_ip := NULL, @rownum := 0) r
    WHERE 
        status = '1'
        AND login_time >= DATE_SUB(NOW(), INTERVAL 1 HOUR)
    ORDER BY 
        ipaddr, login_time
) t
GROUP BY 
    ipaddr, group_num
HAVING 
    consecutive_failures >= 3
ORDER BY 
    consecutive_failures DESC
```

### 异常登录行为检测

#### 多地区登录检测

```sql
SELECT 
    login_name,
    COUNT(DISTINCT login_location) as distinct_locations,
    GROUP_CONCAT(DISTINCT login_location) as locations,
    GROUP_CONCAT(DISTINCT ipaddr) as ips,
    MIN(login_time) as first_login,
    MAX(login_time) as last_login
FROM 
    sys_logininfor
WHERE 
    status = '0'
    AND login_time >= DATE_SUB(NOW(), INTERVAL 24 HOUR)
GROUP BY 
    login_name
HAVING 
    distinct_locations > 3
ORDER BY 
    distinct_locations DESC
```

#### 异常时间段登录

```sql
SELECT 
    login_name,
    COUNT(*) as night_logins,
    GROUP_CONCAT(DISTINCT ipaddr) as night_ips,
    GROUP_CONCAT(DISTINCT DATE_FORMAT(login_time, '%H:%i')) as login_times
FROM 
    sys_logininfor
WHERE 
    status = '0'
    AND HOUR(login_time) BETWEEN 22 AND 6
GROUP BY 
    login_name
HAVING 
    night_logins > 3
ORDER BY 
    night_logins DESC
```

### 实时监控查询

#### 最近1小时内的异常登录统计

```sql
SELECT 
    status,
    COUNT(*) as count,
    SUM(CASE WHEN ipaddr REGEXP '^[0-9]{1,3}\.[0-9]{1,3}\.' THEN 1 ELSE 0 END) as internal_ips,
    SUM(CASE WHEN ipaddr REGEXP '^192\.168\.' THEN 1 ELSE 0 END) as local_networks
FROM 
    sys_logininfor
WHERE 
    login_time >= DATE_SUB(NOW(), INTERVAL 1 HOUR)
GROUP BY 
    status
ORDER BY 
    status
```

## 性能考虑

### 查询优化策略

1. **索引优化**: 对常用查询字段建立适当索引
   - `login_name` 字段建立普通索引
   - `status` 字段建立索引以加速状态过滤
   - `login_time` 字段建立复合索引支持时间范围查询

2. **分页查询**: 使用分页机制避免大量数据加载
3. **缓存策略**: 对频繁查询的数据进行缓存
4. **异步处理**: 所有日志记录采用异步方式，不影响主业务流程

### 存储优化

1. **定期清理**: 建议定期清理过期的日志数据
2. **归档策略**: 对历史数据进行归档存储
3. **压缩存储**: 可对历史日志数据进行压缩存储

## 故障排除指南

### 常见问题及解决方案

#### 1. 登录日志记录不完整

**问题现象**: 部分登录操作没有记录到日志中

**可能原因**:
- 异步任务队列满载
- 数据库连接异常
- 权限配置问题

**解决步骤**:
1. 检查异步管理器状态
2. 验证数据库连接
3. 确认相关权限配置

#### 2. 查询结果不准确

**问题现象**: 查询不到预期的登录记录

**可能原因**:
- 查询条件设置错误
- 时间范围设置不当
- 数据同步延迟

**解决步骤**:
1. 检查查询参数格式
2. 验证时间戳格式
3. 确认数据完整性

#### 3. 导出功能异常

**问题现象**: Excel导出失败或数据不完整

**可能原因**:
- 内存不足
- 文件路径权限
- 数据量过大

**解决步骤**:
1. 检查服务器内存使用情况
2. 验证文件写入权限
3. 考虑分批导出大数据集

**章节来源**
- [SysLogininforServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysLogininforServiceImpl.java#L1-L67)

## 总结

登录日志模块作为RuoYi框架的安全监控核心组件，提供了完整而强大的登录行为记录和管理功能。通过异步记录机制，系统能够在保证业务性能的同时，完整记录每一次登录事件，为安全审计和异常行为监控提供了可靠的数据基础。

主要特性包括：
- **全面的记录能力**: 涵盖登录过程的各个关键节点
- **灵活的查询功能**: 支持多维度条件组合查询
- **高效的异步处理**: 不影响主业务流程性能
- **完善的管理功能**: 支持批量删除、清空和导出操作
- **强大的监控能力**: 支持异常登录行为的识别和分析

该模块的设计充分体现了现代Web应用对安全性和性能平衡的需求，为构建安全可靠的管理系统提供了重要保障。