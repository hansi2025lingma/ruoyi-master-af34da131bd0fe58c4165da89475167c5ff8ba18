# 系统监控API

<cite>
**本文档引用文件**   
- [SysOperlogController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysOperlogController.java)
- [SysLogininforController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysLogininforController.java)
- [SysUserOnlineController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysUserOnlineController.java)
- [ServerController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/ServerController.java)
- [CacheController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/CacheController.java)
- [DruidController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/DruidController.java)
- [AjaxResult.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/AjaxResult.java)
- [TableDataInfo.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/page/TableDataInfo.java)
- [SysOperLog.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysOperLog.java)
- [SysLogininfor.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysLogininfor.java)
- [SysUserOnline.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysUserOnline.java)
- [Server.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/web/domain/Server.java)
- [CacheService.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/web/service/CacheService.java)
</cite>

## 目录
1. [简介](#简介)
2. [统一响应格式](#统一响应格式)
3. [操作日志API](#操作日志api)
4. [登录日志API](#登录日志api)
5. [在线用户API](#在线用户api)
6. [服务状态API](#服务状态api)
7. [缓存监控API](#缓存监控api)
8. [Druid数据库监控API](#druid数据库监控api)
9. [权限说明](#权限说明)

## 简介
本API文档详细描述了RuoYi系统中监控模块的各项功能接口，包括操作日志、登录日志、在线用户、服务状态和缓存监控等核心功能。所有接口均遵循统一的响应格式，便于运维人员和开发者进行系统监控、数据集成和告警功能的开发。

## 统一响应格式
所有API接口的响应均采用`AjaxResult`统一格式，包含状态码、消息内容和数据对象。

### 响应状态码
| 状态码 | 含义 | 说明 |
|--------|------|------|
| 0 | 成功 | 操作执行成功 |
| 301 | 警告 | 操作执行但存在警告信息 |
| 500 | 错误 | 操作执行失败 |

### 响应数据结构
```json
{
  "code": 0,
  "msg": "操作成功",
  "data": {}
}
```

对于分页查询接口，使用`TableDataInfo`格式：
```json
{
  "code": 0,
  "msg": "操作成功",
  "total": 100,
  "rows": []
}
```

**Section sources**
- [AjaxResult.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/AjaxResult.java#L1-L228)
- [TableDataInfo.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/page/TableDataInfo.java#L1-L85)

## 操作日志API
操作日志模块提供对系统操作记录的查询、详情查看和导出功能。

### 分页查询操作日志
**URL**: `/monitor/operlog/list`  
**HTTP方法**: POST  
**权限**: `monitor:operlog:list`  
**请求参数**: SysOperLog对象的查询条件  
**响应**: TableDataInfo格式的分页数据

**请求参数说明**:
- `title`: 操作模块
- `businessType`: 业务类型（0=其它,1=新增,2=修改,3=删除,4=授权,5=导出,6=导入,7=强退,8=生成代码,9=清空数据）
- `status`: 操作状态（0=正常,1=异常）
- `operName`: 操作人员
- `operTime`: 操作时间范围

**响应数据结构**:
```json
{
  "total": 10,
  "rows": [
    {
      "operId": 1,
      "title": "用户管理",
      "businessType": 1,
      "method": "com.ruoyi.web.controller.system.SysUserController.add",
      "requestMethod": "POST",
      "operName": "admin",
      "deptName": "研发部门",
      "operUrl": "/system/user/add",
      "operIp": "127.0.0.1",
      "operLocation": "内网IP",
      "operParam": "{\"userId\":1,\"userName\":\"test\"}",
      "jsonResult": "{\"code\":0,\"msg\":\"操作成功\"}",
      "status": 0,
      "errorMsg": null,
      "operTime": "2023-01-01 10:00:00",
      "costTime": 50
    }
  ]
}
```

### 导出操作日志
**URL**: `/monitor/operlog/export`  
**HTTP方法**: POST  
**权限**: `monitor:operlog:export`  
**请求参数**: SysOperLog对象的查询条件  
**响应**: Excel文件下载

### 查看操作日志详情
**URL**: `/monitor/operlog/detail/{operId}`  
**HTTP方法**: GET  
**权限**: `monitor:operlog:detail`  
**路径参数**: 
- `operId`: 操作日志ID

### 清空操作日志
**URL**: `/monitor/operlog/clean`  
**HTTP方法**: POST  
**权限**: `monitor:operlog:remove`  
**响应**: AjaxResult格式的成功响应

### 删除操作日志
**URL**: `/monitor/operlog/remove`  
**HTTP方法**: POST  
**权限**: `monitor:operlog:remove`  
**请求参数**: 
- `ids`: 要删除的日志ID，多个ID用逗号分隔  
**响应**: AjaxResult格式的成功响应

**Section sources**
- [SysOperlogController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysOperlogController.java#L1-L91)
- [SysOperLog.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysOperLog.java#L14-L291)

## 登录日志API
登录日志模块提供对系统登录记录的查询和导出功能。

### 分页查询登录日志
**URL**: `/monitor/logininfor/list`  
**HTTP方法**: POST  
**权限**: `monitor:logininfor:list`  
**请求参数**: SysLogininfor对象的查询条件  
**响应**: TableDataInfo格式的分页数据

**请求参数说明**:
- `loginName`: 用户账号
- `status`: 登录状态（0=成功,1=失败）
- `ipaddr`: 登录IP地址
- `loginTime`: 登录时间范围

**响应数据结构**:
```json
{
  "total": 5,
  "rows": [
    {
      "infoId": 1,
      "loginName": "admin",
      "status": "0",
      "ipaddr": "127.0.0.1",
      "loginLocation": "内网IP",
      "browser": "Chrome",
      "os": "Windows 10",
      "msg": "登录成功",
      "loginTime": "2023-01-01 09:00:00"
    }
  ]
}
```

### 导出登录日志
**URL**: `/monitor/logininfor/export`  
**HTTP方法**: POST  
**权限**: `monitor:logininfor:export`  
**请求参数**: SysLogininfor对象的查询条件  
**响应**: Excel文件下载

### 清空登录日志
**URL**: `/monitor/logininfor/clean`  
**HTTP方法**: POST  
**权限**: `monitor:logininfor:remove`  
**响应**: AjaxResult格式的成功响应

### 删除登录日志
**URL**: `/monitor/logininfor/remove`  
**HTTP方法**: POST  
**权限**: `monitor:logininfor:remove`  
**请求参数**: 
- `ids`: 要删除的日志ID，多个ID用逗号分隔  
**响应**: AjaxResult格式的成功响应

### 解锁账户
**URL**: `/monitor/logininfor/unlock`  
**HTTP方法**: POST  
**权限**: `monitor:logininfor:unlock`  
**请求参数**: 
- `loginName`: 要解锁的用户账号  
**响应**: AjaxResult格式的成功响应

**Section sources**
- [SysLogininforController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysLogininforController.java#L1-L95)
- [SysLogininfor.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysLogininfor.java#L14-L158)

## 在线用户API
在线用户模块提供对当前在线用户的监控和管理功能。

### 查询在线用户列表
**URL**: `/monitor/online/list`  
**HTTP方法**: POST  
**权限**: `monitor:online:list`  
**请求参数**: SysUserOnline对象的查询条件  
**响应**: TableDataInfo格式的分页数据

**请求参数说明**:
- `loginName`: 登录名称
- `ipaddr`: IP地址
- `status`: 在线状态

**响应数据结构**:
```json
{
  "total": 3,
  "rows": [
    {
      "sessionId": "session123",
      "deptName": "研发部门",
      "loginName": "admin",
      "ipaddr": "127.0.0.1",
      "loginLocation": "内网IP",
      "browser": "Chrome",
      "os": "Windows 10",
      "startTimestamp": "2023-01-01 08:00:00",
      "lastAccessTime": "2023-01-01 10:30:00",
      "expireTime": 1800000,
      "status": "on_line"
    }
  ]
}
```

### 强制用户下线
**URL**: `/monitor/online/batchForceLogout`  
**HTTP方法**: POST  
**权限**: `monitor:online:batchForceLogout` 或 `monitor:online:forceLogout`  
**请求参数**: 
- `ids`: 要强制下线的会话ID，多个ID用逗号分隔  
**响应**: AjaxResult格式的成功响应

**注意**: 当前登录用户无法强制下线自己。

**Section sources**
- [SysUserOnlineController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysUserOnlineController.java#L1-L89)
- [SysUserOnline.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysUserOnline.java#L13-L176)

## 服务状态API
服务状态模块提供对服务器实时系统指标的监控功能。

### 获取服务器监控信息
**URL**: `/monitor/server`  
**HTTP方法**: GET  
**权限**: `monitor:server:view`  
**响应**: 服务器监控页面，包含以下信息

#### CPU信息
| 指标 | 说明 |
|------|------|
| cpuNum | CPU核心数 |
| total | CPU总的使用率 |
| sys | CPU系统使用率 |
| used | CPU用户使用率 |
| wait | CPU当前等待率 |
| free | CPU当前空闲率 |

#### 内存信息
| 指标 | 说明 |
|------|------|
| total | 内存总量（GB） |
| used | 已用内存（GB） |
| free | 剩余内存（GB） |
| usage | 内存使用率 |

#### JVM信息
| 指标 | 说明 |
|------|------|
| total | 当前JVM占用的内存总数（MB） |
| max | JVM最大可用内存总数（MB） |
| free | JVM空闲内存（MB） |
| used | JVM已用内存（MB） |
| usage | JVM内存使用率 |
| version | JDK版本 |
| home | JDK路径 |
| name | JDK名称 |
| startTime | JDK启动时间 |
| runTime | JDK运行时间 |
| inputArgs | 运行参数 |

#### 服务器信息
| 指标 | 说明 |
|------|------|
| computerName | 服务器名称 |
| computerIp | 服务器IP |
| osName | 操作系统 |
| osArch | 系统架构 |
| userDir | 项目路径 |

#### 磁盘信息
| 指标 | 说明 |
|------|------|
| dirName | 盘符路径 |
| sysTypeName | 盘符类型 |
| typeName | 文件类型 |
| total | 总大小 |
| free | 剩余大小 |
| used | 已使用量 |
| usage | 使用率 |

**Section sources**
- [ServerController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/ServerController.java#L1-L32)
- [Server.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/web/domain/Server.java#L28-L240)

## 缓存监控API
缓存监控模块提供对系统缓存的查看和刷新功能。

### 获取缓存信息
**URL**: `/monitor/cache`  
**HTTP方法**: GET  
**权限**: `monitor:cache:view`  
**响应**: 缓存监控页面，显示所有缓存名称

### 获取缓存名称列表
**URL**: `/monitor/cache/getNames`  
**HTTP方法**: POST  
**权限**: `monitor:cache:view`  
**请求参数**: 
- `fragment`: 片段标识  
**响应**: 包含缓存名称列表的HTML片段

### 获取缓存键名列表
**URL**: `/monitor/cache/getKeys`  
**HTTP方法**: POST  
**权限**: `monitor:cache:view`  
**请求参数**: 
- `fragment`: 片段标识
- `cacheName`: 缓存名称  
**响应**: 包含指定缓存的键名列表的HTML片段

### 获取缓存值
**URL**: `/monitor/cache/getValue`  
**HTTP方法**: POST  
**权限**: `monitor:cache:view`  
**请求参数**: 
- `fragment`: 片段标识
- `cacheName`: 缓存名称
- `cacheKey`: 缓存键名  
**响应**: 包含指定缓存键值的HTML片段

### 清理指定缓存名称
**URL**: `/monitor/cache/clearCacheName`  
**HTTP方法**: POST  
**权限**: `monitor:cache:view`  
**请求参数**: 
- `cacheName`: 要清理的缓存名称  
**响应**: AjaxResult格式的成功响应

### 清理指定缓存键
**URL**: `/monitor/cache/clearCacheKey`  
**HTTP方法**: POST  
**权限**: `monitor:cache:view`  
**请求参数**: 
- `cacheName`: 缓存名称
- `cacheKey`: 要清理的缓存键名  
**响应**: AjaxResult格式的成功响应

### 清理所有缓存
**URL**: `/monitor/cache/clearAll`  
**HTTP方法**: GET  
**权限**: `monitor:cache:view`  
**响应**: AjaxResult格式的成功响应

**Section sources**
- [CacheController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/CacheController.java#L1-L91)
- [CacheService.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/web/service/CacheService.java#L1-L85)

## Druid数据库监控API
Druid数据库监控模块提供对数据库连接池的详细监控功能。

### 访问Druid监控页面
**URL**: `/monitor/data`  
**HTTP方法**: GET  
**权限**: `monitor:data:view`  
**响应**: 重定向到Druid监控页面

**说明**: 该接口将用户重定向到Druid提供的监控页面，可以查看数据库连接池状态、SQL监控、SQL防火墙、Web应用、URI监控、Session监控等详细信息。

**Section sources**
- [DruidController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/DruidController.java#L1-L27)

## 权限说明
所有监控API接口均需要相应的权限才能访问，权限列表如下：

| 权限标识 | 功能说明 |
|---------|---------|
| monitor:operlog:view | 查看操作日志页面 |
| monitor:operlog:list | 查询操作日志列表 |
| monitor:operlog:export | 导出操作日志 |
| monitor:operlog:detail | 查看操作日志详情 |
| monitor:operlog:remove | 删除操作日志 |
| monitor:logininfor:view | 查看登录日志页面 |
| monitor:logininfor:list | 查询登录日志列表 |
| monitor:logininfor:export | 导出登录日志 |
| monitor:logininfor:remove | 删除登录日志 |
| monitor:logininfor:unlock | 解锁账户 |
| monitor:online:view | 查看在线用户页面 |
| monitor:online:list | 查询在线用户列表 |
| monitor:online:batchForceLogout | 批量强制用户下线 |
| monitor:online:forceLogout | 强制用户下线 |
| monitor:server:view | 查看服务状态 |
| monitor:cache:view | 查看缓存监控 |
| monitor:data:view | 查看Druid监控 |

**Section sources**
- [SysOperlogController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysOperlogController.java#L1-L91)
- [SysLogininforController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysLogininforController.java#L1-L95)
- [SysUserOnlineController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysUserOnlineController.java#L1-L89)
- [ServerController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/ServerController.java#L1-L32)
- [CacheController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/CacheController.java#L1-L91)
- [DruidController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/DruidController.java#L1-L27)