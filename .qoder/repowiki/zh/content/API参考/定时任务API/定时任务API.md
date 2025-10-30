# 定时任务API

<cite>
**本文档中引用的文件**
- [SysJobController.java](file://ruoyi-quartz/src/main/java/com/ruoyi/quartz/controller/SysJobController.java)
- [SysJobLogController.java](file://ruoyi-quartz/src/main/java/com/ruoyi/quartz/controller/SysJobLogController.java)
- [SysJob.java](file://ruoyi-quartz/src/main/java/com/ruoyi/quartz/domain/SysJob.java)
- [SysJobLog.java](file://ruoyi-quartz/src/main/java/com/ruoyi/quartz/domain/SysJobLog.java)
- [AjaxResult.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/AjaxResult.java)
- [ISysJobService.java](file://ruoyi-quartz/src/main/java/com/ruoyi/quartz/service/ISysJobService.java)
- [ISysJobLogService.java](file://ruoyi-quartz/src/main/java/com/ruoyi/quartz/service/ISysJobLogService.java)
- [CronUtils.java](file://ruoyi-quartz/src/main/java/com/ruoyi/quartz/util/CronUtils.java)
- [ScheduleConstants.java](file://ruoyi-common/src/main/java/com/ruoyi/common/constant/ScheduleConstants.java)
- [QuartzDisallowConcurrentExecution.java](file://ruoyi-quartz/src/main/java/com/ruoyi/quartz/util/QuartzDisallowConcurrentExecution.java)
- [ScheduleUtils.java](file://ruoyi-quartz/src/main/java/com/ruoyi/quartz/util/ScheduleUtils.java)
- [Constants.java](file://ruoyi-common/src/main/java/com/ruoyi/common/constant/Constants.java)
- [job.html](file://ruoyi-quartz/src/main/resources/templates/monitor/job/job.html)
- [jobLog.html](file://ruoyi-quartz/src/main/resources/templates/monitor/job/jobLog.html)
</cite>

## 目录
1. [概述](#概述)
2. [系统架构](#系统架构)
3. [定时任务管理API](#定时任务管理api)
4. [任务日志管理API](#任务日志管理api)
5. [数据模型说明](#数据模型说明)
6. [权限控制](#权限控制)
7. [Cron表达式验证](#cron表达式验证)
8. [并发控制机制](#并发控制机制)
9. [响应数据格式](#响应数据格式)
10. [常见问题排查](#常见问题排查)

## 概述

定时任务模块基于Quartz框架实现，提供了完整的任务调度管理功能。系统支持任务的增删改查、状态控制（启动/暂停）、立即执行、Cron表达式验证等核心功能，并提供详细的任务执行日志记录。

### 核心特性

- **Quartz集成**：基于成熟的Quartz调度框架
- **权限控制**：细粒度的权限管理机制
- **并发控制**：支持任务并发执行控制
- **日志记录**：完整的任务执行日志追踪
- **Cron表达式验证**：强大的表达式校验功能

## 系统架构

```mermaid
graph TB
subgraph "前端界面"
A[任务列表页面] --> B[任务详情页面]
A --> C[日志列表页面]
A --> D[Cron表达式生成器]
end
subgraph "控制器层"
E[SysJobController] --> F[SysJobLogController]
end
subgraph "服务层"
G[ISysJobService] --> H[ISysJobLogService]
G --> I[SysJobServiceImpl]
H --> J[SysJobLogServiceImpl]
end
subgraph "数据层"
K[SysJobMapper] --> L[SysJobLogMapper]
end
subgraph "Quartz调度"
M[Quartz调度器] --> N[任务执行器]
N --> O[AbstractQuartzJob]
O --> P[QuartzDisallowConcurrentExecution]
O --> Q[QuartzJobExecution]
end
A --> E
E --> G
G --> K
G --> M
F --> H
H --> L
```

**图表来源**
- [SysJobController.java](file://ruoyi-quartz/src/main/java/com/ruoyi/quartz/controller/SysJobController.java#L36-L249)
- [SysJobLogController.java](file://ruoyi-quartz/src/main/java/com/ruoyi/quartz/controller/SysJobLogController.java#L36-L104)
- [ScheduleUtils.java](file://ruoyi-quartz/src/main/java/com/ruoyi/quartz/util/ScheduleUtils.java#L25-L141)

## 定时任务管理API

### 任务列表查询

**接口地址**：`POST /monitor/job/list`

**请求参数**：
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| jobName | String | 否 | 任务名称（模糊查询） |
| jobGroup | String | 否 | 任务组名 |
| status | String | 否 | 任务状态（0正常 1暂停） |

**响应示例**：
```json
{
  "code": 0,
  "msg": "操作成功",
  "data": {
    "rows": [
      {
        "jobId": 1,
        "jobName": "系统清理任务",
        "jobGroup": "system",
        "invokeTarget": "ryTask.testParams('ry')",
        "cronExpression": "0 0 2 * * ?",
        "status": "0",
        "createTime": "2024-01-01 10:00:00"
      }
    ],
    "total": 1
  }
}
```

**权限要求**：`monitor:job:list`

### 任务状态修改

**接口地址**：`POST /monitor/job/changeStatus`

**请求参数**：
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| jobId | Long | 是 | 任务ID |
| status | String | 是 | 状态值（0正常 1暂停） |

**响应示例**：
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

**权限要求**：`monitor:job:changeStatus`

### 立即执行任务

**接口地址**：`POST /monitor/job/run`

**请求参数**：
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| jobId | Long | 是 | 任务ID |

**响应示例**：
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

**权限要求**：`monitor:job:changeStatus`

### 任务新增

**接口地址**：`POST /monitor/job/add`

**请求参数**：
| 参数名 | 类型 | 必填 | 说明 | 格式要求 |
|--------|------|------|------|----------|
| jobName | String | 是 | 任务名称 | 长度不超过64字符 |
| jobGroup | String | 是 | 任务组名 | 字符串 |
| invokeTarget | String | 是 | 调用目标字符串 | 长度不超过1000字符 |
| cronExpression | String | 是 | Cron表达式 | 必须是有效的Cron表达式 |
| misfirePolicy | String | 否 | 灾难恢复策略 | 默认0，可选1-3 |
| concurrent | String | 否 | 并发控制 | 0允许 1禁止，默认0 |
| status | String | 否 | 任务状态 | 0正常 1暂停，默认0 |
| remark | String | 否 | 备注 | 字符串 |

**响应示例**：
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

**权限要求**：`monitor:job:add`

### 任务修改

**接口地址**：`POST /monitor/job/edit`

**请求参数**：同新增任务，但必须包含`jobId`字段

**响应示例**：
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

**权限要求**：`monitor:job:edit`

### 任务删除

**接口地址**：`POST /monitor/job/remove`

**请求参数**：
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| ids | String | 是 | 任务ID列表，逗号分隔 |

**响应示例**：
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

**权限要求**：`monitor:job:remove`

### 任务详情查看

**接口地址**：`GET /monitor/job/detail/{jobId}`

**路径参数**：
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| jobId | Long | 是 | 任务ID |

**响应示例**：
```json
{
  "code": 0,
  "msg": "操作成功",
  "data": {
    "jobId": 1,
    "jobName": "系统清理任务",
    "jobGroup": "system",
    "invokeTarget": "ryTask.testParams('ry')",
    "cronExpression": "0 0 2 * * ?",
    "status": "0",
    "concurrent": "0",
    "misfirePolicy": "0",
    "remark": "每日凌晨2点清理临时文件",
    "createTime": "2024-01-01 10:00:00",
    "updateTime": "2024-01-02 15:30:00"
  }
}
```

**权限要求**：`monitor:job:detail`

### Cron表达式验证

**接口地址**：`POST /monitor/job/checkCronExpressionIsValid`

**请求参数**：
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| cronExpression | String | 是 | Cron表达式 |

**响应示例**：
```json
{
  "code": 0,
  "msg": "操作成功",
  "data": true
}
```

### Cron表达式时间查询

**接口地址**：`GET /monitor/job/queryCronExpression`

**请求参数**：
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| cronExpression | String | 是 | Cron表达式 |

**响应示例**：
```json
{
  "code": 0,
  "msg": "操作成功",
  "data": [
    "2024-01-01 02:00:00",
    "2024-01-02 02:00:00",
    "2024-01-03 02:00:00"
  ]
}
```

**权限要求**：无需特殊权限

### 任务导出

**接口地址**：`POST /monitor/job/export`

**请求参数**：同列表查询

**响应示例**：
```json
{
  "code": 0,
  "msg": "操作成功",
  "data": "文件下载链接"
}
```

**权限要求**：`monitor:job:export`

**章节来源**
- [SysJobController.java](file://ruoyi-quartz/src/main/java/com/ruoyi/quartz/controller/SysJobController.java#L45-L249)

## 任务日志管理API

### 日志列表查询

**接口地址**：`POST /monitor/jobLog/list`

**请求参数**：
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| jobName | String | 否 | 任务名称（模糊查询） |
| jobGroup | String | 否 | 任务组名 |
| status | String | 否 | 执行状态（0正常 1失败） |
| params[beginTime] | String | 否 | 开始时间 |
| params[endTime] | String | 否 | 结束时间 |

**响应示例**：
```json
{
  "code": 0,
  "msg": "操作成功",
  "data": {
    "rows": [
      {
        "jobLogId": 1,
        "jobName": "系统清理任务",
        "jobGroup": "system",
        "invokeTarget": "ryTask.testParams('ry')",
        "jobMessage": "清理完成，删除100个文件",
        "status": "0",
        "startTime": "2024-01-01 02:00:00",
        "endTime": "2024-01-01 02:00:05",
        "createTime": "2024-01-01 02:00:06"
      }
    ],
    "total": 1
  }
}
```

**权限要求**：`monitor:job:list`

### 日志详情查看

**接口地址**：`GET /monitor/jobLog/detail/{jobLogId}`

**路径参数**：
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| jobLogId | Long | 是 | 日志ID |

**响应示例**：
```json
{
  "code": 0,
  "msg": "操作成功",
  "data": {
    "jobLogId": 1,
    "jobName": "系统清理任务",
    "jobGroup": "system",
    "invokeTarget": "ryTask.testParams('ry')",
    "jobMessage": "清理完成，删除100个文件",
    "status": "0",
    "exceptionInfo": "",
    "startTime": "2024-01-01 02:00:00",
    "endTime": "2024-01-01 02:00:05",
    "createTime": "2024-01-01 02:00:06"
  }
}
```

**权限要求**：`monitor:job:detail`

### 日志删除

**接口地址**：`POST /monitor/jobLog/remove`

**请求参数**：
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| ids | String | 是 | 日志ID列表，逗号分隔 |

**响应示例**：
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

**权限要求**：`monitor:job:remove`

### 日志清空

**接口地址**：`POST /monitor/jobLog/clean`

**响应示例**：
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

**权限要求**：`monitor:job:remove`

### 日志导出

**接口地址**：`POST /monitor/jobLog/export`

**请求参数**：同日志列表查询

**响应示例**：
```json
{
  "code": 0,
  "msg": "操作成功",
  "data": "文件下载链接"
}
```

**权限要求**：`monitor:job:export`

**章节来源**
- [SysJobLogController.java](file://ruoyi-quartz/src/main/java/com/ruoyi/quartz/controller/SysJobLogController.java#L45-L104)

## 数据模型说明

### SysJob任务实体

| 字段名 | 类型 | 说明 | 数据长度限制 | 枚举值 |
|--------|------|------|--------------|--------|
| jobId | Long | 任务ID | - | 主键自增 |
| jobName | String | 任务名称 | 最大64字符 | 必填 |
| jobGroup | String | 任务组名 | - | 可选 |
| invokeTarget | String | 调用目标字符串 | 最大1000字符 | 必填 |
| cronExpression | String | Cron执行表达式 | 最大255字符 | 必填 |
| misfirePolicy | String | 灾难恢复策略 | - | 默认0 |
| concurrent | String | 并发执行控制 | - | 0允许 1禁止 |
| status | String | 任务状态 | - | 0正常 1暂停 |
| remark | String | 备注 | - | 可选 |

**状态枚举**：
- `0`：正常
- `1`：暂停

**并发控制枚举**：
- `0`：允许并发执行
- `1`：禁止并发执行

**灾难恢复策略枚举**：
- `0`：默认策略
- `1`：忽略错过执行
- `2`：触发一次执行
- `3`：不触发立即执行

### SysJobLog日志实体

| 字段名 | 类型 | 说明 | 数据长度限制 |
|--------|------|------|--------------|
| jobLogId | Long | 日志ID | - |
| jobName | String | 任务名称 | - |
| jobGroup | String | 任务组名 | - |
| invokeTarget | String | 调用目标字符串 | - |
| jobMessage | String | 日志信息 | - |
| status | String | 执行状态 | - |
| exceptionInfo | String | 异常信息 | - |
| startTime | Date | 开始时间 | - |
| endTime | Date | 结束时间 | - |

**执行状态枚举**：
- `0`：正常
- `1`：失败

**章节来源**
- [SysJob.java](file://ruoyi-quartz/src/main/java/com/ruoyi/quartz/domain/SysJob.java#L20-L169)
- [SysJobLog.java](file://ruoyi-quartz/src/main/java/com/ruoyi/quartz/domain/SysJobLog.java#L15-L156)

## 权限控制

系统采用Shiro权限框架进行权限控制，主要权限点如下：

### 任务管理权限

| 权限标识 | 说明 | 接口范围 |
|----------|------|----------|
| `monitor:job:view` | 查看任务列表 | `/monitor/job` |
| `monitor:job:list` | 查询任务列表 | `/monitor/job/list` |
| `monitor:job:add` | 新增任务 | `/monitor/job/add` |
| `monitor:job:edit` | 修改任务 | `/monitor/job/edit` |
| `monitor:job:remove` | 删除任务 | `/monitor/job/remove` |
| `monitor:job:detail` | 查看任务详情 | `/monitor/job/detail` |
| `monitor:job:changeStatus` | 修改任务状态 | `/monitor/job/changeStatus` |
| `monitor:job:export` | 导出任务 | `/monitor/job/export` |

### 日志管理权限

| 权限标识 | 说明 | 接口范围 |
|----------|------|----------|
| `monitor:job:view` | 查看日志列表 | `/monitor/jobLog` |
| `monitor:job:list` | 查询日志列表 | `/monitor/jobLog/list` |
| `monitor:job:remove` | 删除日志 | `/monitor/jobLog/remove` |
| `monitor:job:detail` | 查看日志详情 | `/monitor/jobLog/detail` |
| `monitor:job:export` | 导出日志 | `/monitor/jobLog/export` |

### 权限验证流程

```mermaid
flowchart TD
A[API请求] --> B{权限检查}
B --> |通过| C[业务逻辑处理]
B --> |失败| D[返回403错误]
C --> E[数据库操作]
E --> F[返回结果]
D --> G[权限不足提示]
```

**图表来源**
- [SysJobController.java](file://ruoyi-quartz/src/main/java/com/ruoyi/quartz/controller/SysJobController.java#L42-L45)
- [SysJobLogController.java](file://ruoyi-quartz/src/main/java/com/ruoyi/quartz/controller/SysJobLogController.java#L42-L45)

**章节来源**
- [job.html](file://ruoyi-quartz/src/main/resources/templates/monitor/job/job.html#L36-L66)
- [jobLog.html](file://ruoyi-quartz/src/main/resources/templates/monitor/job/jobLog.html#L50-L62)

## Cron表达式验证

### 验证规则

系统提供完善的Cron表达式验证机制：

1. **语法验证**：使用Quartz内置的CronExpression验证
2. **安全性检查**：防止恶意表达式执行
3. **时间计算**：提供未来执行时间预测

### 支持的Cron格式

| 字段 | 允许值 | 特殊字符 |
|------|--------|----------|
| 秒 | 0-59 | , - * / |
| 分钟 | 0-59 | , - * / |
| 小时 | 0-23 | , - * / |
| 日期 | 1-31 | , - * ? / L W |
| 月份 | 1-12 或 JAN-DEC | , - * / |
| 星期 | 1-7 或 SUN-SAT | , - * ? / L # |
| 年（可选） | 空 或 1970-2099 | , - * / |

### 常见表达式示例

| 表达式 | 说明 | 执行频率 |
|--------|------|----------|
| `0 0 2 * * ?` | 每天凌晨2点执行 | 每天一次 |
| `0 0/5 8-17 * * ?` | 工作时间每5分钟执行 | 工作时间每小时12次 |
| `0 0 12 ? * MON-FRI` | 工作日中午12点执行 | 每周一至周五一次 |
| `0 0 1 ? * SUN` | 每周日凌晨1点执行 | 每周一次 |

### 时间预测功能

系统提供未来10次执行时间的预测：

**接口**：`GET /monitor/job/queryCronExpression`

**输入**：Cron表达式字符串  
**输出**：格式化的时间列表（YYYY-MM-DD HH:mm:ss）

**章节来源**
- [CronUtils.java](file://ruoyi-quartz/src/main/java/com/ruoyi/quartz/util/CronUtils.java#L20-L95)
- [SysJobController.java](file://ruoyi-quartz/src/main/java/com/ruoyi/quartz/controller/SysJobController.java#L230-L249)

## 并发控制机制

### Quartz并发控制

系统基于Quartz框架实现了两种并发控制模式：

```mermaid
classDiagram
class AbstractQuartzJob {
<<abstract>>
+doExecute(context, sysJob)
}
class QuartzDisallowConcurrentExecution {
+doExecute(context, sysJob)
}
class QuartzJobExecution {
+doExecute(context, sysJob)
}
AbstractQuartzJob <|-- QuartzDisallowConcurrentExecution
AbstractQuartzJob <|-- QuartzJobExecution
note for QuartzDisallowConcurrentExecution "@DisallowConcurrentExecution<br/>禁止并发执行"
note for QuartzJobExecution "允许并发执行"
```

**图表来源**
- [QuartzDisallowConcurrentExecution.java](file://ruoyi-quartz/src/main/java/com/ruoyi/quartz/util/QuartzDisallowConcurrentExecution.java#L10-L22)

### 控制策略

1. **禁止并发执行** (`@DisallowConcurrentExecution`)
   - 当前任务未完成时，后续任务会被阻塞
   - 适用于资源敏感型任务
   - 使用`QuartzDisallowConcurrentExecution`类

2. **允许并发执行**
   - 多个相同任务可以同时执行
   - 适用于无状态任务
   - 使用`QuartzJobExecution`类

### 实现机制

并发控制通过`ScheduleUtils.getQuartzJobClass()`方法动态选择：

```java
private static Class<? extends Job> getQuartzJobClass(SysJob sysJob) {
    boolean isConcurrent = "0".equals(sysJob.getConcurrent());
    return isConcurrent ? QuartzJobExecution.class : QuartzDisallowConcurrentExecution.class;
}
```

**章节来源**
- [ScheduleUtils.java](file://ruoyi-quartz/src/main/java/com/ruoyi/quartz/util/ScheduleUtils.java#L28-L32)
- [QuartzDisallowConcurrentExecution.java](file://ruoyi-quartz/src/main/java/com/ruoyi/quartz/util/QuartzDisallowConcurrentExecution.java#L10-L22)

## 响应数据格式

### AjaxResult标准格式

所有API接口均使用统一的响应格式：

```json
{
  "code": 0,           // 状态码：0成功，500错误，301警告
  "msg": "操作成功",   // 提示信息
  "data": {}          // 返回数据（可选）
}
```

### 状态码定义

| 状态码 | 说明 | 使用场景 |
|--------|------|----------|
| 0 | 成功 | 操作成功完成 |
| 301 | 警告 | 存在警告信息 |
| 500 | 错误 | 操作失败 |

### 响应方法

系统提供了多种响应方法：

```java
// 成功响应
AjaxResult.success();              // 空数据成功
AjaxResult.success("操作成功");    // 带消息的成功
AjaxResult.success(data);          // 带数据的成功

// 错误响应
AjaxResult.error();               // 默认错误
AjaxResult.error("错误信息");     // 带错误消息
AjaxResult.error("错误信息", data); // 带错误消息和数据

// 警告响应
AjaxResult.warn("警告信息");
AjaxResult.warn("警告信息", data);
```

**章节来源**
- [AjaxResult.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/AjaxResult.java#L15-L228)

## 常见问题排查

### 任务无法启动

**可能原因**：
1. Cron表达式格式错误
2. 任务状态为暂停
3. 调用目标字符串无效
4. 权限不足

**排查步骤**：
1. 使用`/monitor/job/checkCronExpressionIsValid`验证表达式
2. 检查任务状态是否为"正常"
3. 验证调用目标字符串格式
4. 确认用户权限

### 任务执行失败

**排查方法**：
1. 查看任务日志详情
2. 检查异常信息字段
3. 验证任务依赖的服务可用性
4. 检查系统资源使用情况

### 并发问题

**解决方案**：
1. 根据任务特性选择合适的并发控制模式
2. 对于资源敏感任务，使用禁止并发执行
3. 对于无状态任务，使用允许并发执行

### 性能优化建议

1. **合理设置Cron表达式**：避免过于频繁的执行
2. **任务拆分**：将复杂任务拆分为多个简单任务
3. **资源监控**：定期检查系统资源使用情况
4. **日志清理**：定期清理历史任务日志

### 安全注意事项

1. **调用目标白名单**：系统限制了可执行的包名
2. **禁止危险操作**：阻止RMI、LDAP等危险调用
3. **权限控制**：严格控制API访问权限
4. **输入验证**：对所有输入参数进行严格验证

**章节来源**
- [Constants.java](file://ruoyi-common/src/main/java/com/ruoyi/common/constant/Constants.java#L85-L95)
- [ScheduleUtils.java](file://ruoyi-quartz/src/main/java/com/ruoyi/quartz/util/ScheduleUtils.java#L115-L141)