# 缓存监控API

<cite>
**本文档引用的文件**
- [CacheController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/CacheController.java)
- [CacheService.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/web/service/CacheService.java)
- [CacheUtils.java](file://ruoyi-common/src/main/java/com/ruoyi/common/utils/CacheUtils.java)
- [cache.html](file://ruoyi-admin/src/main/resources/templates/monitor/cache/cache.html)
- [application.yml](file://ruoyi-admin/src/main/resources/application.yml)
- [ehcache-shiro.xml](file://ruoyi-admin/src/main/resources/ehcache/ehcache-shiro.xml)
- [ShiroConfig.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/config/ShiroConfig.java)
- [PermissionConstants.java](file://ruoyi-common/src/main/java/com/ruoyi/common/constant/PermissionConstants.java)
</cite>

## 目录
1. [简介](#简介)
2. [架构概述](#架构概述)
3. [API接口详解](#api接口详解)
4. [权限控制](#权限控制)
5. [缓存实现机制](#缓存实现机制)
6. [安全风险与防护](#安全风险与防护)
7. [运维使用指南](#运维使用指南)
8. [故障排除](#故障排除)

## 简介

RuoYi框架提供了完整的缓存监控API，用于管理和监控系统中的缓存状态。该模块支持对Ehcache和Redis缓存进行实时监控、查询和清理操作，帮助运维人员及时了解缓存使用情况并进行必要的维护操作。

## 架构概述

缓存监控模块采用分层架构设计，包含以下核心组件：

```mermaid
graph TB
subgraph "前端界面"
UI[缓存监控页面]
JS[JavaScript交互逻辑]
end
subgraph "控制器层"
CC[CacheController]
end
subgraph "服务层"
CS[CacheService]
end
subgraph "工具层"
CU[CacheUtils]
end
subgraph "缓存实现"
EC[Ehcache]
RC[Redis]
end
UI --> JS
JS --> CC
CC --> CS
CS --> CU
CU --> EC
CU --> RC
```

**图表来源**
- [CacheController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/CacheController.java#L1-L91)
- [CacheService.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/web/service/CacheService.java#L1-L85)
- [CacheUtils.java](file://ruoyi-common/src/main/java/com/ruoyi/common/utils/CacheUtils.java#L1-L198)

**章节来源**
- [CacheController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/CacheController.java#L1-L91)
- [CacheService.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/web/service/CacheService.java#L1-L85)

## API接口详解

### 1. 获取缓存状态信息

**接口地址**: `GET /monitor/cache`

**功能描述**: 获取缓存状态信息，包括Redis或Ehcache的命中率、内存使用、键数量等。

**请求参数**: 无

**响应格式**: 
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "cacheNames": ["sys-cache", "sys-config", "sys-dict"],
    "cacheStats": {
      "hitRate": 0.85,
      "memoryUsage": "45%",
      "keyCount": 1250
    }
  }
}
```

**章节来源**
- [CacheController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/CacheController.java#L29-L33)

### 2. 获取缓存名称列表

**接口地址**: `POST /monitor/cache/getNames`

**功能描述**: 获取系统中所有可用的缓存名称列表。

**请求参数**:
- `fragment`: 页面片段标识

**响应格式**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": ["sys-cache", "sys-config", "sys-dict"]
}
```

**章节来源**
- [CacheController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/CacheController.java#L35-L41)

### 3. 根据缓存名称查询键列表

**接口地址**: `POST /monitor/cache/getKeys/{cacheName}`

**功能描述**: 根据指定的缓存名称获取该缓存中的所有键名列表。

**路径参数**:
- `cacheName`: 缓存名称

**请求参数**:
- `fragment`: 页面片段标识

**响应格式**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": ["key1", "key2", "key3"]
}
```

**章节来源**
- [CacheController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/CacheController.java#L43-L49)

### 4. 获取指定缓存键的值

**接口地址**: `POST /monitor/cache/getValue/{cacheName}/{cacheKey}`

**功能描述**: 获取指定缓存键对应的值内容。

**路径参数**:
- `cacheName`: 缓存名称
- `cacheKey`: 缓存键名

**请求参数**:
- `fragment`: 页面片段标识

**响应格式**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "cacheName": "sys-config",
    "cacheKey": "system.name",
    "cacheValue": "RuoYi管理系统"
  }
}
```

**安全风险**: 此接口可能暴露敏感数据，需谨慎使用。

**章节来源**
- [CacheController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/CacheController.java#L51-L59)

### 5. 清空指定名称的缓存

**接口地址**: `POST /monitor/cache/clearCacheName/{cacheName}`

**功能描述**: 清空指定名称的所有缓存数据。

**路径参数**:
- `cacheName`: 缓存名称

**请求参数**: 无

**响应格式**:
```json
{
  "code": 200,
  "msg": "操作成功"
}
```

**章节来源**
- [CacheController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/CacheController.java#L61-L67)

### 6. 清空指定缓存键

**接口地址**: `POST /monitor/cache/clearCacheKey/{cacheName}/{cacheKey}`

**功能描述**: 清空指定缓存键的数据。

**路径参数**:
- `cacheName`: 缓存名称
- `cacheKey`: 缓存键名

**请求参数**: 无

**响应格式**:
```json
{
  "code": 200,
  "msg": "操作成功"
}
```

**章节来源**
- [CacheController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/CacheController.java#L69-L75)

### 7. 清空所有缓存

**接口地址**: `GET /monitor/cache/clearAll`

**功能描述**: 清空系统中所有的缓存数据。

**请求参数**: 无

**响应格式**:
```json
{
  "code": 200,
  "msg": "操作成功"
}
```

**章节来源**
- [CacheController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/CacheController.java#L77-L83)

## 权限控制

### 权限注解

所有缓存监控接口都使用了`@RequiresPermissions("monitor:cache:view")`注解进行权限控制，确保只有具备相应权限的用户才能访问这些功能。

### 权限常量

```mermaid
classDiagram
class PermissionConstants {
+String ADD_PERMISSION
+String EDIT_PERMISSION
+String REMOVE_PERMISSION
+String EXPORT_PERMISSION
+String VIEW_PERMISSION
+String LIST_PERMISSION
}
class CacheController {
+@RequiresPermissions("monitor : cache : view")
+cache() String
+getCacheNames() String
+getCacheKeys() String
+getCacheValue() String
+clearCacheName() AjaxResult
+clearCacheKey() AjaxResult
+clearAll() AjaxResult
}
PermissionConstants --> CacheController : "requires"
```

**图表来源**
- [PermissionConstants.java](file://ruoyi-common/src/main/java/com/ruoyi/common/constant/PermissionConstants.java#L1-L26)
- [CacheController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/CacheController.java#L28-L83)

**章节来源**
- [CacheController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/CacheController.java#L28-L83)
- [PermissionConstants.java](file://ruoyi-common/src/main/java/com/ruoyi/common/constant/PermissionConstants.java#L1-L26)

## 缓存实现机制

### 缓存架构

RuoYi框架支持多种缓存实现，主要基于Apache Shiro的缓存抽象层：

```mermaid
graph TB
subgraph "缓存抽象层"
CM[CacheManager]
C[Cache接口]
end
subgraph "Ehcache实现"
ECM[EhCacheManager]
ECH[CacheManager]
EC[Ehcache实例]
end
subgraph "Redis实现"
RCM[RedisCacheManager]
RT[RedisTemplate]
R[Redis实例]
end
subgraph "应用层"
CU[CacheUtils]
CS[CacheService]
CC[CacheController]
end
CM --> ECM
CM --> RCM
ECM --> ECH
ECH --> EC
RCM --> RT
RT --> R
C --> EC
C --> R
CU --> CM
CS --> CU
CC --> CS
```

**图表来源**
- [CacheUtils.java](file://ruoyi-common/src/main/java/com/ruoyi/common/utils/CacheUtils.java#L18-L20)
- [ShiroConfig.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/config/ShiroConfig.java#L144-L187)

### 缓存配置

系统默认使用Ehcache作为缓存实现，配置文件位于`ruoyi-admin/src/main/resources/ehcache/ehcache-shiro.xml`，包含以下关键缓存：

| 缓存名称 | 功能描述 | 配置特点 |
|---------|----------|----------|
| sys-cache | 系统通用缓存 | 永久有效，支持磁盘存储 |
| sys-config | 系统参数缓存 | 永久有效，支持磁盘存储 |
| sys-dict | 系统字典缓存 | 永久有效，支持磁盘存储 |
| loginRecordCache | 登录记录缓存 | 10分钟有效期 |
| sys-userCache | 系统用户缓存 | 无过期时间 |

**章节来源**
- [CacheUtils.java](file://ruoyi-common/src/main/java/com/ruoyi/common/utils/CacheUtils.java#L1-L198)
- [ehcache-shiro.xml](file://ruoyi-admin/src/main/resources/ehcache/ehcache-shiro.xml#L1-L89)

## 安全风险与防护

### 主要安全风险

1. **敏感数据泄露**: `GET /monitor/cache/getValue`接口可能暴露敏感配置信息
2. **权限绕过**: 未正确配置权限可能导致未经授权的访问
3. **缓存击穿**: 大量并发访问可能导致缓存失效问题

### 防护措施

1. **严格的权限控制**: 所有接口均使用`@RequiresPermissions`注解保护
2. **输入验证**: 对所有路径参数进行严格验证
3. **审计日志**: 记录所有缓存操作的访问日志
4. **访问限制**: 可通过配置限制特定用户的访问频率

### 最佳实践

1. **最小权限原则**: 仅授予必要的缓存监控权限
2. **定期审计**: 定期检查缓存访问日志
3. **敏感信息脱敏**: 对敏感字段进行脱敏处理
4. **网络隔离**: 在生产环境中限制缓存监控接口的访问范围

## 运维使用指南

### 常见运维场景

#### 场景1: 缓存性能监控
```bash
# 获取所有缓存名称
curl -X POST "http://localhost:80/monitor/cache/getNames"

# 查看特定缓存的键列表
curl -X POST "http://localhost:80/monitor/cache/getKeys/sys-config"

# 查看特定键的值
curl -X POST "http://localhost:80/monitor/cache/getValue/sys-config/system.name"
```

#### 场景2: 缓存清理操作
```bash
# 清空特定缓存
curl -X POST "http://localhost:80/monitor/cache/clearCacheName/sys-config"

# 清空特定键
curl -X POST "http://localhost:80/monitor/cache/clearCacheKey/sys-config/system.name"

# 清空所有缓存
curl -X GET "http://localhost:80/monitor/cache/clearAll"
```

### 运维脚本示例

```bash
#!/bin/bash
# 缓存监控脚本

BASE_URL="http://localhost:80"
TOKEN="your_auth_token_here"

# 获取缓存列表
echo "获取缓存列表..."
curl -X POST "${BASE_URL}/monitor/cache/getNames" \
  -H "Authorization: Bearer ${TOKEN}"

# 清空指定缓存
echo "清空sys-config缓存..."
curl -X POST "${BASE_URL}/monitor/cache/clearCacheName/sys-config" \
  -H "Authorization: Bearer ${TOKEN}"

# 清空所有缓存
echo "清空所有缓存..."
curl -X GET "${BASE_URL}/monitor/cache/clearAll" \
  -H "Authorization: Bearer ${TOKEN}"
```

### 性能优化建议

1. **缓存预热**: 在系统启动时预加载重要缓存数据
2. **批量操作**: 尽量使用批量清理而非逐个清理
3. **异步处理**: 对于大量数据的操作使用异步处理
4. **监控告警**: 设置缓存使用率的监控告警

## 故障排除

### 常见问题及解决方案

#### 1. 缓存监控页面无法访问
**症状**: 访问缓存监控页面返回403错误
**原因**: 用户缺少`monitor:cache:view`权限
**解决**: 检查用户权限配置，确保分配了相应的权限

#### 2. 获取缓存键列表为空
**症状**: 调用`getKeys`接口返回空数组
**原因**: 缓存名称不存在或缓存中没有数据
**解决**: 
- 确认缓存名称正确
- 检查缓存是否已初始化
- 验证是否有对应的数据存储

#### 3. 清空缓存失败
**症状**: 调用清理接口返回失败
**原因**: 缓存名称不存在或权限不足
**解决**:
- 验证缓存名称是否存在
- 检查用户权限配置
- 查看系统日志获取详细错误信息

#### 4. 缓存数据不一致
**症状**: 获取的缓存数据与实际不符
**原因**: 缓存同步延迟或数据更新问题
**解决**:
- 执行缓存清理后重新加载
- 检查数据源连接状态
- 验证缓存配置的正确性

### 调试工具

#### 缓存状态检查命令
```bash
# 检查所有缓存状态
curl -X GET "http://localhost:80/monitor/cache"

# 检查特定缓存详情
curl -X POST "http://localhost:80/monitor/cache/getKeys/cache_name"
```

#### 日志分析
```bash
# 查看缓存操作日志
tail -f logs/ruoyi.log | grep "CacheUtils"
```

**章节来源**
- [CacheController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/CacheController.java#L1-L91)
- [CacheService.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/web/service/CacheService.java#L1-L85)
- [CacheUtils.java](file://ruoyi-common/src/main/java/com/ruoyi/common/utils/CacheUtils.java#L1-L198)