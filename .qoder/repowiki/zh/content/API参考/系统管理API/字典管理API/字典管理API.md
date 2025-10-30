# 字典管理API

<cite>
**本文档中引用的文件**
- [SysDictTypeController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDictTypeController.java)
- [SysDictDataController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDictDataController.java)
- [SysDictType.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/entity/SysDictType.java)
- [SysDictData.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/entity/SysDictData.java)
- [ISysDictTypeService.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/ISysDictTypeService.java)
- [ISysDictDataService.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/ISysDictDataService.java)
- [SysDictTypeServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysDictTypeServiceImpl.java)
- [SysDictDataServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysDictDataServiceImpl.java)
- [DictService.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/web/service/DictService.java)
- [DictUtils.java](file://ruoyi-common/src/main/java/com/ruoyi/common/utils/DictUtils.java)
- [type.html](file://ruoyi-admin/src/main/resources/templates/system/dict/type/type.html)
- [data.html](file://ruoyi-admin/src/main/resources/templates/system/dict/data/data.html)
</cite>

## 目录
1. [简介](#简介)
2. [系统架构](#系统架构)
3. [字典类型接口](#字典类型接口)
4. [字典数据接口](#字典数据接口)
5. [字典缓存机制](#字典缓存机制)
6. [权限控制](#权限控制)
7. [使用场景](#使用场景)
8. [错误处理](#错误处理)
9. [最佳实践](#最佳实践)

## 简介

RuoYi框架提供了完整的字典管理系统，支持字典类型和字典数据的统一管理。该系统采用分层架构设计，包含字典类型管理（SysDictType）和字典数据管理（SysDictData）两个核心组件，通过缓存机制提升性能，并提供完善的权限控制和数据校验功能。

## 系统架构

```mermaid
graph TB
subgraph "前端层"
A[字典类型页面] --> B[字典数据页面]
A --> C[字典树选择器]
end
subgraph "控制器层"
D[SysDictTypeController] --> E[SysDictDataController]
end
subgraph "服务层"
F[ISysDictTypeService] --> G[ISysDictDataService]
F --> H[DictService]
end
subgraph "实现层"
I[SysDictTypeServiceImpl] --> J[SysDictDataServiceImpl]
I --> K[DictServiceImpl]
end
subgraph "数据访问层"
L[SysDictTypeMapper] --> M[SysDictDataMapper]
end
subgraph "工具层"
N[DictUtils] --> O[CacheUtils]
end
A --> D
B --> E
D --> F
E --> G
F --> I
G --> J
I --> L
J --> M
I --> N
N --> O
```

**图表来源**
- [SysDictTypeController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDictTypeController.java#L1-L189)
- [SysDictDataController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDictDataController.java#L1-L123)
- [ISysDictTypeService.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/ISysDictTypeService.java#L1-L108)
- [ISysDictDataService.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/ISysDictDataService.java#L1-L61)

## 字典类型接口

### 字典类型实体模型

字典类型（SysDictType）包含以下核心字段：

| 字段名 | 类型 | 必填 | 描述 | 验证规则 |
|--------|------|------|------|----------|
| dictId | Long | 是 | 字典主键 | 自增主键 |
| dictName | String | 是 | 字典名称 | 非空，最大100字符 |
| dictType | String | 是 | 字典类型 | 非空，格式：小写字母开头+字母数字下划线组合 |
| status | String | 否 | 状态（0正常 1停用） | 默认0 |

### 字典类型管理接口

#### 1. 查询字典类型列表

**HTTP方法**: GET  
**URL路径**: `/system/dict/list`  
**权限标识**: `system:dict:list`  
**请求参数**: 
- dictName: 字典名称（可选）
- dictType: 字典类型（可选）
- status: 状态（可选）

**响应体**:
```json
{
  "code": 200,
  "msg": "success",
  "rows": [
    {
      "dictId": 1,
      "dictName": "用户性别",
      "dictType": "sys_user_sex",
      "status": "0",
      "remark": "用户性别列表"
    }
  ],
  "total": 1
}
```

#### 2. 新增字典类型

**HTTP方法**: POST  
**URL路径**: `/system/dict/add`  
**权限标识**: `system:dict:add`  
**请求体**:
```json
{
  "dictName": "用户性别",
  "dictType": "sys_user_sex",
  "status": "0",
  "remark": "用户性别列表"
}
```

**响应体**:
```json
{
  "code": 200,
  "msg": "新增成功"
}
```

#### 3. 修改字典类型

**HTTP方法**: POST  
**URL路径**: `/system/dict/edit`  
**权限标识**: `system:dict:edit`  
**请求体**:
```json
{
  "dictId": 1,
  "dictName": "用户性别",
  "dictType": "sys_user_sex",
  "status": "0",
  "remark": "用户性别列表"
}
```

**响应体**:
```json
{
  "code": 200,
  "msg": "修改成功"
}
```

#### 4. 删除字典类型

**HTTP方法**: POST  
**URL路径**: `/system/dict/remove`  
**权限标识**: `system:dict:remove`  
**请求参数**: `ids` (逗号分隔的字典类型ID列表)

**响应体**:
```json
{
  "code": 200,
  "msg": "删除成功"
}
```

#### 5. 刷新字典缓存

**HTTP方法**: GET  
**URL路径**: `/system/dict/refreshCache`  
**权限标识**: `system:dict:remove`  

**响应体**:
```json
{
  "code": 200,
  "msg": "刷新成功"
}
```

#### 6. 校验字典类型唯一性

**HTTP方法**: POST  
**URL路径**: `/system/dict/checkDictTypeUnique`  
**权限标识**: `system:dict:list`  
**请求参数**:
- dictId: 字典ID（可选）
- dictType: 字典类型

**响应体**:
```json
{
  "code": 200,
  "msg": "字典类型已存在",
  "data": false
}
```

**章节来源**
- [SysDictTypeController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDictTypeController.java#L40-L189)
- [SysDictType.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/entity/SysDictType.java#L1-L95)

## 字典数据接口

### 字典数据实体模型

字典数据（SysDictData）包含以下核心字段：

| 字段名 | 类型 | 必填 | 描述 | 验证规则 |
|--------|------|------|------|----------|
| dictCode | Long | 是 | 字典编码 | 自增主键 |
| dictSort | Long | 否 | 字典排序 | 数值类型，默认0 |
| dictLabel | String | 是 | 字典标签 | 非空，最大100字符 |
| dictValue | String | 是 | 字典键值 | 非空，最大100字符 |
| dictType | String | 是 | 字典类型 | 非空，最大100字符 |
| cssClass | String | 否 | 样式属性 | 最大100字符 |
| listClass | String | 否 | 表格字典样式 | 最大100字符 |
| isDefault | String | 否 | 是否默认（Y/N） | 默认N |
| status | String | 否 | 状态（0正常 1停用） | 默认0 |

### 字典数据管理接口

#### 1. 查询字典数据列表

**HTTP方法**: POST  
**URL路径**: `/system/dict/data/list`  
**权限标识**: `system:dict:list`  
**请求参数**:
- dictType: 字典类型（必填）
- dictLabel: 字典标签（可选）
- status: 状态（可选）

**响应体**:
```json
{
  "code": 200,
  "msg": "success",
  "rows": [
    {
      "dictCode": 1,
      "dictSort": 1,
      "dictLabel": "男",
      "dictValue": "0",
      "dictType": "sys_user_sex",
      "status": "0",
      "remark": "性别男"
    }
  ],
  "total": 3
}
```

#### 2. 新增字典数据

**HTTP方法**: POST  
**URL路径**: `/system/dict/data/add`  
**权限标识**: `system:dict:add`  
**请求体**:
```json
{
  "dictSort": 1,
  "dictLabel": "男",
  "dictValue": "0",
  "dictType": "sys_user_sex",
  "status": "0",
  "remark": "性别男"
}
```

**响应体**:
```json
{
  "code": 200,
  "msg": "新增成功"
}
```

#### 3. 修改字典数据

**HTTP方法**: POST  
**URL路径**: `/system/dict/data/edit`  
**权限标识**: `system:dict:edit`  
**请求体**:
```json
{
  "dictCode": 1,
  "dictSort": 1,
  "dictLabel": "男",
  "dictValue": "0",
  "dictType": "sys_user_sex",
  "status": "0",
  "remark": "性别男"
}
```

**响应体**:
```json
{
  "code": 200,
  "msg": "修改成功"
}
```

#### 4. 删除字典数据

**HTTP方法**: POST  
**URL路径**: `/system/dict/data/remove`  
**权限标识**: `system:dict:remove`  
**请求参数**: `ids` (逗号分隔的字典数据ID列表)

**响应体**:
```json
{
  "code": 200,
  "msg": "删除成功"
}
```

#### 5. 导出字典数据

**HTTP方法**: POST  
**URL路径**: `/system/dict/data/export`  
**权限标识**: `system:dict:export`  
**请求参数**: 同查询接口参数

**响应体**:
```json
{
  "code": 200,
  "msg": "导出成功",
  "fileName": "字典数据.xlsx"
}
```

**章节来源**
- [SysDictDataController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDictDataController.java#L40-L123)
- [SysDictData.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/entity/SysDictData.java#L1-L177)

## 字典缓存机制

### 缓存架构设计

```mermaid
flowchart TD
A[系统启动] --> B[加载字典缓存]
B --> C[初始化缓存]
C --> D[定时刷新]
E[字典变更] --> F[更新缓存]
F --> G[清理相关缓存]
H[前端请求] --> I{缓存命中?}
I --> |是| J[返回缓存数据]
I --> |否| K[查询数据库]
K --> L[更新缓存]
L --> J
M[手动刷新] --> N[清空缓存]
N --> O[重新加载]
```

**图表来源**
- [SysDictTypeServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysDictTypeServiceImpl.java#L140-L170)
- [DictUtils.java](file://ruoyi-common/src/main/java/com/ruoyi/common/utils/DictUtils.java#L25-L50)

### 缓存操作接口

#### 1. 加载字典缓存

系统启动时自动加载所有启用状态的字典数据到内存缓存中。

#### 2. 清空字典缓存

**接口**: `clearDictCache()`  
**触发时机**: 系统重启或手动刷新时

#### 3. 重置字典缓存

**接口**: `resetDictCache()`  
**触发时机**: 字典类型删除或修改后

#### 4. 缓存键命名规范

- 缓存名称: `SYS_DICT_CACHE`
- 缓存键: `SYS_DICT_KEY + dictType`

### 缓存刷新策略

1. **自动刷新**: 系统启动时自动加载
2. **变更刷新**: 字典类型或数据变更时自动更新
3. **手动刷新**: 提供刷新按钮手动触发
4. **定时刷新**: 支持定时任务定期刷新

**章节来源**
- [SysDictTypeServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysDictTypeServiceImpl.java#L148-L170)
- [DictUtils.java](file://ruoyi-common/src/main/java/com/ruoyi/common/utils/DictUtils.java#L217-L245)

## 权限控制

### 权限标识对照表

| 功能模块 | 权限标识 | 描述 |
|----------|----------|------|
| 字典类型查看 | `system:dict:view` | 查看字典类型列表 |
| 字典类型查询 | `system:dict:list` | 查询字典类型数据 |
| 字典类型新增 | `system:dict:add` | 新增字典类型 |
| 字典类型修改 | `system:dict:edit` | 修改字典类型 |
| 字典类型删除 | `system:dict:remove` | 删除字典类型 |
| 字典类型导出 | `system:dict:export` | 导出字典类型数据 |
| 字典数据查看 | `system:dict:view` | 查看字典数据列表 |
| 字典数据查询 | `system:dict:list` | 查询字典数据 |
| 字典数据新增 | `system:dict:add` | 新增字典数据 |
| 字典数据修改 | `system:dict:edit` | 修改字典数据 |
| 字典数据删除 | `system:dict:remove` | 删除字典数据 |
| 字典数据导出 | `system:dict:export` | 导出字典数据 |

### 权限验证流程

```mermaid
sequenceDiagram
participant U as 用户
participant C as 控制器
participant S as 服务层
participant D as 数据库
U->>C : 发起API请求
C->>C : 权限验证
alt 权限不足
C-->>U : 返回403错误
else 权限充足
C->>S : 调用业务逻辑
S->>D : 数据操作
D-->>S : 返回结果
S-->>C : 返回结果
C-->>U : 返回响应
end
```

**图表来源**
- [SysDictTypeController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDictTypeController.java#L35-L189)
- [SysDictDataController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDictDataController.java#L35-L123)

**章节来源**
- [SysDictTypeController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDictTypeController.java#L35-L189)
- [SysDictDataController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDictDataController.java#L35-L123)

## 使用场景

### 前端下拉框动态加载

字典系统广泛应用于前端界面的动态数据绑定，特别是下拉框、单选框等控件的数据源。

#### 实现方式

1. **Thymeleaf模板集成**:
   ```html
   <!-- 字典类型查询 -->
   <select th:with="sexTypes=${@dict.getType('sys_user_sex')}">
       <option th:each="item : ${sexTypes}" 
               th:text="${item.dictLabel}" 
               th:value="${item.dictValue}">
       </option>
   </select>
   ```

2. **JavaScript动态加载**:
   ```javascript
   // 获取字典数据
   var sexTypes = [[${@dict.getType('sys_user_sex')}]];
   
   // 构建下拉框
   $.each(sexTypes, function(index, item) {
       $('#sexSelect').append(
           $('<option>', {
               value: item.dictValue,
               text: item.dictLabel
           })
       );
   });
   ```

### 数据验证和转换

字典系统提供数据标准化和验证功能：

1. **数据验证**: 确保输入值符合预定义范围
2. **格式转换**: 在字典值和标签之间双向转换
3. **状态管理**: 统一管理启用/禁用状态

### 多语言支持

通过字典系统可以实现多语言界面支持：
- 定义语言字典类型
- 存储不同语言的标签
- 动态切换显示语言

**章节来源**
- [DictService.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/web/service/DictService.java#L1-L47)
- [type.html](file://ruoyi-admin/src/main/resources/templates/system/dict/type/type.html#L67-L112)

## 错误处理

### 常见错误类型

#### 1. 字典类型唯一性冲突

**错误信息**: "新增字典'xxx'失败，字典类型已存在"

**解决方案**: 
- 检查字典类型是否重复
- 使用校验接口确认唯一性
- 修改字典类型名称

#### 2. 字典数据关联错误

**错误信息**: "删除失败，存在关联的字典数据"

**解决方案**:
- 先删除关联的字典数据
- 或者级联删除相关数据

#### 3. 缓存同步错误

**错误信息**: "字典缓存刷新失败"

**解决方案**:
- 手动刷新缓存
- 检查缓存配置
- 重启应用服务

### 错误处理流程

```mermaid
flowchart TD
A[API请求] --> B{参数验证}
B --> |失败| C[返回参数错误]
B --> |成功| D{权限检查}
D --> |失败| E[返回权限错误]
D --> |成功| F{业务逻辑执行}
F --> |失败| G[返回业务错误]
F --> |成功| H[返回成功响应]
G --> I[记录错误日志]
C --> I
E --> I
I --> J[返回通用错误信息]
```

**章节来源**
- [SysDictTypeController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDictTypeController.java#L95-L105)
- [SysDictTypeServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysDictTypeServiceImpl.java#L180-L195)

## 最佳实践

### 字典类型设计原则

1. **命名规范**: 使用小写字母开头，单词间用下划线分隔
2. **语义明确**: 字典类型名称应清晰表达用途
3. **分类合理**: 按功能模块或业务领域进行分类
4. **避免冗余**: 不同类型的字典应独立管理

### 字典数据维护建议

1. **有序管理**: 使用dictSort字段保持数据顺序
2. **状态控制**: 启用/禁用状态便于灵活控制
3. **标签优化**: 字典标签应简洁易懂
4. **键值规范**: 字典键值使用简短的英文或数字

### 性能优化策略

1. **缓存利用**: 充分利用字典缓存机制
2. **批量操作**: 对于大量数据操作使用批量接口
3. **索引优化**: 在数据库层面建立适当索引
4. **分页查询**: 大量数据查询使用分页机制

### 安全注意事项

1. **权限控制**: 严格控制字典管理权限
2. **数据验证**: 严格验证输入参数
3. **审计日志**: 记录重要操作日志
4. **备份恢复**: 定期备份字典数据

### 开发建议

1. **单元测试**: 为字典相关功能编写单元测试
2. **集成测试**: 测试字典与业务系统的集成
3. **监控告警**: 监控字典系统的运行状态
4. **文档维护**: 及时更新字典使用文档

**章节来源**
- [SysDictType.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/entity/SysDictType.java#L50-L70)
- [SysDictData.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/entity/SysDictData.java#L50-L90)