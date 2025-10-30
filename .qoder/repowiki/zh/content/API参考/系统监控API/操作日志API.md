# 操作日志API文档

<cite>
**本文档引用的文件**
- [SysOperlogController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysOperlogController.java)
- [AjaxResult.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/AjaxResult.java)
- [SysOperLog.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysOperLog.java)
- [LogAspect.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/aspectj/LogAspect.java)
- [Log.java](file://ruoyi-common/src/main/java/com/ruoyi/common/annotation/Log.java)
- [ISysOperLogService.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/ISysOperLogService.java)
- [SysOperLogServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysOperLogServiceImpl.java)
- [SysOperLogMapper.java](file://ruoyi-system/src/main/java/com/ruoyi/system/mapper/SysOperLogMapper.java)
- [SysOperLogMapper.xml](file://ruoyi-system/src/main/resources/mapper/system/SysOperLogMapper.xml)
</cite>

## 目录
1. [简介](#简介)
2. [系统架构](#系统架构)
3. [核心组件](#核心组件)
4. [API端点详解](#api端点详解)
5. [数据模型](#数据模型)
6. [日志记录机制](#日志记录机制)
7. [查询参数说明](#查询参数说明)
8. [响应格式](#响应格式)
9. [使用示例](#使用示例)
10. [权限控制](#权限控制)

## 简介

RuoYi框架的操作日志模块提供了完整的企业级操作审计功能，支持对系统中所有重要操作进行自动记录和管理。该模块采用AOP切面技术实现无侵入式的日志记录，同时提供丰富的查询、导出和管理功能。

## 系统架构

```mermaid
graph TB
subgraph "前端层"
A[操作日志页面] --> B[查询表单]
A --> C[列表展示]
end
subgraph "控制层"
D[SysOperlogController] --> E[权限验证]
D --> F[参数处理]
end
subgraph "服务层"
G[ISysOperLogService] --> H[业务逻辑]
I[SysOperLogServiceImpl] --> J[具体实现]
end
subgraph "数据访问层"
K[SysOperLogMapper] --> L[MyBatis映射]
M[SysOperLogMapper.xml] --> N[SQL语句]
end
subgraph "切面层"
O[LogAspect] --> P[AOP拦截]
Q[@Log注解] --> R[方法标记]
end
subgraph "数据存储"
S[(sys_oper_log表)] --> T[MySQL数据库]
end
A --> D
D --> G
G --> K
O --> D
Q --> O
K --> S
```

**图表来源**
- [SysOperlogController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysOperlogController.java#L1-L91)
- [LogAspect.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/aspectj/LogAspect.java#L1-L258)
- [SysOperLogMapper.xml](file://ruoyi-system/src/main/resources/mapper/system/SysOperLogMapper.xml#L1-L86)

## 核心组件

### 控制器组件
SysOperlogController作为操作日志模块的主要控制器，负责处理所有与操作日志相关的HTTP请求。它继承自BaseController，提供了标准的CRUD操作接口。

### 切面组件
LogAspect通过AOP技术实现自动化的日志记录功能，无需在业务代码中手动添加日志记录逻辑。

### 数据模型组件
SysOperLog类定义了操作日志的数据结构，包含了操作的所有关键信息。

**章节来源**
- [SysOperlogController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysOperlogController.java#L25-L35)
- [LogAspect.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/aspectj/LogAspect.java#L30-L40)
- [SysOperLog.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysOperLog.java#L15-L30)

## API端点详解

### 分页查询操作日志 - GET /monitor/operlog/list

**功能描述**: 查询系统操作日志列表，支持分页和多条件筛选。

**HTTP方法**: POST  
**URL路径**: `/monitor/operlog/list`  
**权限要求**: `monitor:operlog:list`

**请求参数**:
| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| pageNum | Integer | 否 | 当前页码，默认为1 |
| pageSize | Integer | 否 | 每页显示条数，默认为10 |
| title | String | 否 | 操作模块名称 |
| businessType | Integer | 否 | 业务类型（0其它 1新增 2修改 3删除） |
| businessTypes | Integer[] | 否 | 业务类型数组（支持多选） |
| operName | String | 否 | 操作人员姓名 |
| operIp | String | 否 | 操作IP地址 |
| status | Integer | 否 | 操作状态（0正常 1异常） |
| beginTime | Date | 否 | 开始时间 |
| endTime | Date | 否 | 结束时间 |

**响应结构**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "rows": [
      {
        "operId": 1,
        "title": "用户管理",
        "businessType": 1,
        "method": "com.ruoyi.web.controller.system.SysUserController.addSave",
        "requestMethod": "POST",
        "operatorType": 1,
        "operName": "admin",
        "deptName": "研发部",
        "operUrl": "/system/user/add",
        "operIp": "127.0.0.1",
        "operLocation": "本地",
        "operParam": "{\"userName\":\"test\",\"deptId\":100}",
        "jsonResult": "{\"code\":200,\"msg\":\"操作成功\"}",
        "status": 0,
        "errorMsg": "",
        "operTime": "2024-01-01 10:00:00",
        "costTime": 150
      }
    ],
    "total": 100
  }
}
```

### 查看单条日志详情 - GET /monitor/operlog/detail/{operId}

**功能描述**: 根据操作ID查询具体的日志详情。

**HTTP方法**: GET  
**URL路径**: `/monitor/operlog/detail/{operId}`  
**权限要求**: `monitor:operlog:detail`

**路径参数**:
| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| operId | Long | 是 | 操作日志ID |

**响应结构**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "operId": 1,
    "title": "用户管理",
    "businessType": 1,
    "method": "com.ruoyi.web.controller.system.SysUserController.addSave",
    "requestMethod": "POST",
    "operatorType": 1,
    "operName": "admin",
    "deptName": "研发部",
    "operUrl": "/system/user/add",
    "operIp": "127.0.0.1",
    "operLocation": "本地",
    "operParam": "{\"userName\":\"test\",\"deptId\":100}",
    "jsonResult": "{\"code\":200,\"msg\":\"操作成功\"}",
    "status": 0,
    "errorMsg": "",
    "operTime": "2024-01-01 10:00:00",
    "costTime": 150
  }
}
```

### 删除日志 - DELETE /monitor/operlog/remove

**功能描述**: 批量删除指定的操作日志。

**HTTP方法**: POST  
**URL路径**: `/monitor/operlog/remove`  
**权限要求**: `monitor:operlog:remove`

**请求参数**:
| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| ids | String | 是 | 待删除的日志ID字符串，多个ID用逗号分隔 |

**响应结构**:
```json
{
  "code": 200,
  "msg": "删除成功",
  "data": 5
}
```

### 清空日志 - DELETE /monitor/operlog/clean

**功能描述**: 清空所有操作日志记录。

**HTTP方法**: POST  
**URL路径**: `/monitor/operlog/clean`  
**权限要求**: `monitor:operlog:remove`

**响应结构**:
```json
{
  "code": 200,
  "msg": "清空成功",
  "data": null
}
```

### 导出日志 - POST /monitor/operlog/export

**功能描述**: 导出符合条件的操作日志为Excel文件。

**HTTP方法**: POST  
**URL路径**: `/monitor/operlog/export`  
**权限要求**: `monitor:operlog:export`

**请求参数**: 与分页查询相同，支持所有查询条件

**响应结构**:
```json
{
  "code": 200,
  "msg": "导出成功",
  "data": "data:application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;base64,UEsDB..."
}
```

**章节来源**
- [SysOperlogController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysOperlogController.java#L44-L89)

## 数据模型

### SysOperLog实体属性

操作日志实体包含了完整的操作信息记录，每个属性都有明确的业务含义：

| 属性名 | 类型 | 描述 | 备注 |
|--------|------|------|------|
| operId | Long | 日志主键 | 主键标识 |
| title | String | 操作模块 | 如"用户管理"、"菜单管理" |
| businessType | Integer | 业务类型 | 0其它 1新增 2修改 3删除 4授权 5导出 6导入 7强退 8生成代码 9清空数据 |
| method | String | 请求方法 | 完整的方法签名 |
| requestMethod | String | 请求方式 | GET/POST/PUT/DELETE |
| operatorType | Integer | 操作类别 | 0其它 1后台用户 2手机端用户 |
| operName | String | 操作人员 | 登录用户名 |
| deptName | String | 部门名称 | 操作人员所属部门 |
| operUrl | String | 请求URL | 完整的请求路径 |
| operIp | String | 操作IP | 客户端IP地址 |
| operLocation | String | 操作地点 | IP对应的地理位置 |
| operParam | String | 请求参数 | 请求参数的JSON字符串 |
| jsonResult | String | 返回结果 | 响应结果的JSON字符串 |
| status | Integer | 操作状态 | 0正常 1异常 |
| errorMsg | String | 错误信息 | 异常时的错误描述 |
| operTime | Date | 操作时间 | 操作发生的精确时间 |
| costTime | Long | 消耗时间 | 方法执行耗时（毫秒） |

**章节来源**
- [SysOperLog.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysOperLog.java#L15-L292)

## 日志记录机制

### 自动化日志记录流程

```mermaid
sequenceDiagram
participant Client as 客户端
participant Controller as 控制器
participant Aspect as LogAspect
participant Service as 业务服务
participant DB as 数据库
Client->>Controller : 发起请求
Controller->>Aspect : 方法执行前拦截
Aspect->>Aspect : 记录开始时间
Controller->>Service : 调用业务方法
Service-->>Controller : 返回执行结果
Controller->>Aspect : 方法执行后拦截
Aspect->>Aspect : 计算执行耗时
Aspect->>Aspect : 构建操作日志对象
Aspect->>DB : 异步保存日志
Controller-->>Client : 返回业务结果
```

**图表来源**
- [LogAspect.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/aspectj/LogAspect.java#L45-L85)
- [SysOperlogController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysOperlogController.java#L44-L46)

### @Log注解使用

通过@Log注解可以灵活控制日志记录行为：

```java
@Log(
    title = "用户管理", 
    businessType = BusinessType.INSERT,
    isSaveRequestData = true,
    isSaveResponseData = true
)
@PostMapping("/add")
public AjaxResult add(@RequestBody SysUser user) {
    // 业务逻辑
}
```

**注解参数说明**:
- `title`: 操作模块名称
- `businessType`: 业务类型枚举
- `operatorType`: 操作人类别
- `isSaveRequestData`: 是否保存请求参数
- `isSaveResponseData`: 是否保存响应结果
- `excludeParamNames`: 排除的参数名称数组

### 切面处理逻辑

LogAspect切面实现了以下核心功能：
1. **请求拦截**: 在方法执行前后进行拦截
2. **参数提取**: 提取请求参数和响应结果
3. **异常捕获**: 捕获方法执行过程中的异常
4. **性能监控**: 计算方法执行耗时
5. **异步存储**: 使用异步线程池保存日志

**章节来源**
- [LogAspect.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/aspectj/LogAspect.java#L30-L258)
- [Log.java](file://ruoyi-common/src/main/java/com/ruoyi/common/annotation/Log.java#L15-L51)

## 查询参数说明

### 基础查询条件

| 参数名 | 类型 | 说明 | 示例值 |
|--------|------|------|--------|
| title | String | 操作模块名称 | "用户管理" |
| operName | String | 操作人员 | "admin" |
| operIp | String | 操作IP | "192.168.1.100" |
| status | Integer | 操作状态 | 0(正常) / 1(异常) |

### 业务类型筛选

支持按业务类型进行精确或范围查询：
- 单个业务类型: `businessType=1` (新增)
- 多个业务类型: `businessTypes=1&businessTypes=2` (新增+修改)

### 时间范围查询

支持精确的时间范围查询：
- 开始时间: `beginTime=2024-01-01 00:00:00`
- 结束时间: `endTime=2024-01-31 23:59:59`

### 组合查询示例

```bash
# 查询2024年1月1日至1月31日之间，用户管理模块的所有操作
GET /monitor/operlog/list?pageNum=1&pageSize=10
{
  "title": "用户管理",
  "beginTime": "2024-01-01 00:00:00",
  "endTime": "2024-01-31 23:59:59"
}

# 查询新增和修改类型的日志
GET /monitor/operlog/list
{
  "businessTypes": [1, 2]  # 新增和修改
}

# 查询操作异常的日志
GET /monitor/operlog/list
{
  "status": 1
}
```

**章节来源**
- [SysOperLogMapper.xml](file://ruoyi-system/src/main/resources/mapper/system/SysOperLogMapper.xml#L30-L60)

## 响应格式

### 统一响应结构

所有API接口都遵循AjaxResult统一响应格式：

```json
{
  "code": 200,           // 状态码：200成功，500失败
  "msg": "操作成功",     // 响应消息
  "data": {}             // 响应数据
}
```

### AjaxResult状态码

| 状态码 | 类型 | 描述 |
|--------|------|------|
| 200 | SUCCESS | 操作成功 |
| 301 | WARN | 警告信息 |
| 500 | ERROR | 操作失败 |

### 分页响应结构

对于列表查询，data字段包含TableDataInfo对象：

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "rows": [],         // 数据列表
    "total": 100        // 总记录数
  }
}
```

**章节来源**
- [AjaxResult.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/AjaxResult.java#L20-L228)

## 使用示例

### 分页查询示例

```bash
# 查询第1页，每页10条，按操作时间降序排列
curl -X POST "http://localhost:8080/monitor/operlog/list" \
  -H "Content-Type: application/json" \
  -d '{
    "pageNum": 1,
    "pageSize": 10,
    "orderByColumn": "oper_time",
    "isAsc": "desc"
  }'
```

### 条件查询示例

```bash
# 查询特定用户在指定时间段内的操作日志
curl -X POST "http://localhost:8080/monitor/operlog/list" \
  -H "Content-Type: application/json" \
  -d '{
    "operName": "admin",
    "beginTime": "2024-01-01 00:00:00",
    "endTime": "2024-01-31 23:59:59",
    "businessType": 1
  }'
```

### 导出Excel示例

```bash
# 导出符合条件的日志为Excel文件
curl -X POST "http://localhost:8080/monitor/operlog/export" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "用户管理",
    "beginTime": "2024-01-01 00:00:00",
    "endTime": "2024-01-31 23:59:59"
  }' \
  --output operlog.xlsx
```

### 删除操作示例

```bash
# 删除ID为1,2,3的操作日志
curl -X POST "http://localhost:8080/monitor/operlog/remove" \
  -H "Content-Type: application/json" \
  -d '{"ids": "1,2,3"}'
```

### 查看详情示例

```bash
# 查看ID为1的操作日志详情
curl -X GET "http://localhost:8080/monitor/operlog/detail/1"
```

## 权限控制

### 角色权限矩阵

| 功能 | 权限标识 | 描述 |
|------|----------|------|
| 查看页面 | monitor:operlog:view | 访问操作日志页面 |
| 列表查询 | monitor:operlog:list | 查询操作日志列表 |
| 查看详情 | monitor:operlog:detail | 查看日志详情 |
| 导出功能 | monitor:operlog:export | 导出操作日志 |
| 删除功能 | monitor:operlog:remove | 删除操作日志 |
| 清空功能 | monitor:operlog:remove | 清空所有日志 |

### 权限验证机制

系统通过Shiro框架进行权限控制，每个API端点都标注了相应的权限要求：

```java
@RequiresPermissions("monitor:operlog:list")
@PostMapping("/list")
@ResponseBody
public TableDataInfo list(SysOperLog operLog) {
    // 只有拥有monitor:operlog:list权限的用户才能访问
}
```

### 安全考虑

1. **参数过滤**: 敏感参数自动过滤，不记录密码等敏感信息
2. **权限隔离**: 不同角色只能查看对应权限范围内的日志
3. **异步存储**: 日志记录不影响业务性能
4. **数据脱敏**: 敏感字段自动脱敏处理

**章节来源**
- [SysOperlogController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysOperlogController.java#L35-L89)