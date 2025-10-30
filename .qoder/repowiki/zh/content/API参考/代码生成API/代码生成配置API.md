# 代码生成配置API文档

<cite>
**本文档引用的文件**
- [GenController.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/controller/GenController.java)
- [GenTable.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/domain/GenTable.java)
- [GenTableColumn.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/domain/GenTableColumn.java)
- [GenConfig.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/config/GenConfig.java)
- [generator.yml](file://ruoyi-generator/src/main/resources/generator.yml)
- [GenConstants.java](file://ruoyi-common/src/main/java/com/ruoyi/common/constant/GenConstants.java)
- [GenUtils.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/util/GenUtils.java)
- [IGenTableService.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/service/IGenTableService.java)
- [GenTableServiceImpl.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/service/impl/GenTableServiceImpl.java)
- [gen.html](file://ruoyi-generator/src/main/resources/templates/tool/gen/gen.html)
</cite>

## 目录
1. [简介](#简介)
2. [项目架构](#项目架构)
3. [核心实体模型](#核心实体模型)
4. [API接口详解](#api接口详解)
5. [配置文件说明](#配置文件说明)
6. [数据类型映射](#数据类型映射)
7. [常见问题与解决方案](#常见问题与解决方案)
8. [最佳实践](#最佳实践)
9. [总结](#总结)

## 简介

RuoYi框架的代码生成配置API提供了完整的代码生成解决方案，支持从数据库表结构自动生成功能代码。该系统通过RESTful API接口，实现了表结构查询、配置修改、同步等功能，为开发者提供了高效的代码生成自动化工具。

## 项目架构

代码生成模块采用经典的三层架构设计，包含控制器层、服务层和数据访问层：

```mermaid
graph TB
subgraph "前端界面"
UI[代码生成界面]
Form[配置表单]
Preview[代码预览]
end
subgraph "控制器层"
GC[GenController<br/>代码生成控制器]
end
subgraph "服务层"
GS[IGenTableService<br/>接口]
GSI[GenTableServiceImpl<br/>实现类]
end
subgraph "数据层"
GM[GenTableMapper<br/>表映射器]
GCM[GenTableColumnMapper<br/>列映射器]
end
subgraph "工具层"
GU[GenUtils<br/>生成工具]
VC[VelocityUtils<br/>模板引擎]
end
UI --> GC
Form --> GC
Preview --> GC
GC --> GS
GS --> GSI
GSI --> GM
GSI --> GCM
GSI --> GU
GSI --> VC
```

**图表来源**
- [GenController.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/controller/GenController.java#L33-L88)
- [IGenTableService.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/service/IGenTableService.java#L1-L130)
- [GenTableServiceImpl.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/service/impl/GenTableServiceImpl.java#L1-L200)

**章节来源**
- [GenController.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/controller/GenController.java#L1-L309)
- [IGenTableService.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/service/IGenTableService.java#L1-L130)

## 核心实体模型

### GenTable实体结构

GenTable是代码生成的核心实体，包含了表的基本信息和生成配置：

```mermaid
classDiagram
class GenTable {
+Long tableId
+String tableName
+String tableComment
+String className
+String packageName
+String moduleName
+String businessName
+String functionName
+String functionAuthor
+String tplCategory
+String genType
+String genPath
+GenTableColumn pkColumn
+GenTableColumn[] columns
+String options
+String treeCode
+String treeParentCode
+String treeName
+validateEdit() void
+isSub() boolean
+isTree() boolean
+isCrud() boolean
}
class GenTableColumn {
+Long columnId
+Long tableId
+String columnName
+String columnComment
+String columnType
+String javaType
+String javaField
+String isPk
+String isIncrement
+String isRequired
+String isInsert
+String isEdit
+String isList
+String isQuery
+String queryType
+String htmlType
+String dictType
+Integer sort
+isPk() boolean
+isIncrement() boolean
+isRequired() boolean
+isInsert() boolean
+isEdit() boolean
+isList() boolean
+isQuery() boolean
}
GenTable --> GenTableColumn : "包含多个"
```

**图表来源**
- [GenTable.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/domain/GenTable.java#L15-L384)
- [GenTableColumn.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/domain/GenTableColumn.java#L10-L372)

### 关键字段说明

| 字段名 | 类型 | 必填 | 说明 | 约束条件 |
|--------|------|------|------|----------|
| tableName | String | 是 | 数据库表名称 | 不能为空，用于标识表 |
| tableComment | String | 是 | 表描述信息 | 不能为空，用于生成注释 |
| className | String | 是 | 实体类名称 | 首字母大写，驼峰命名 |
| packageName | String | 是 | 生成包路径 | 不能为空，如com.ruoyi.system |
| moduleName | String | 是 | 生成模块名 | 不能为空，对应模块目录 |
| businessName | String | 是 | 生成业务名 | 不能为空，用于URL和方法名 |
| functionName | String | 是 | 生成功能名 | 不能为空，用于页面标题 |
| functionAuthor | String | 是 | 作者信息 | 不能为空，生成文件头注释 |

**章节来源**
- [GenTable.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/domain/GenTable.java#L20-L100)

## API接口详解

### 1. 获取数据库表列表

**接口地址**: `/tool/gen/db/list`  
**请求方式**: POST  
**权限要求**: tool:gen:list  
**功能描述**: 查询数据库中的所有表结构信息

**请求参数**:
```json
{
  "tableName": "sys_user",      // 表名称（可选）
  "tableComment": "用户表"      // 表描述（可选）
}
```

**响应示例**:
```json
{
  "code": 200,
  "msg": "success",
  "rows": [
    {
      "tableId": 1,
      "tableName": "sys_user",
      "tableComment": "用户信息表",
      "className": "SysUser",
      "createTime": "2024-01-01 10:00:00"
    }
  ],
  "total": 1
}
```

**章节来源**
- [GenController.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/controller/GenController.java#L60-L70)

### 2. 查询数据表字段列表

**接口地址**: `/tool/gen/column/list`  
**请求方式**: POST  
**权限要求**: tool:gen:list  
**功能描述**: 获取指定表的所有字段信息

**请求参数**:
```json
{
  "tableId": 1,           // 表ID
  "columnName": "user_"   // 字段名称（可选）
}
```

**响应示例**:
```json
{
  "code": 200,
  "msg": "success",
  "rows": [
    {
      "columnId": 1,
      "columnName": "user_id",
      "columnComment": "用户ID",
      "columnType": "bigint",
      "javaType": "Long",
      "javaField": "userId",
      "isPk": "1",
      "isInsert": "1",
      "isEdit": "1",
      "isList": "1",
      "isQuery": "1",
      "queryType": "EQ",
      "htmlType": "input"
    }
  ],
  "total": 1
}
```

**章节来源**
- [GenController.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/controller/GenController.java#L72-L82)

### 3. 修改生成配置

**接口地址**: `/tool/gen/edit/{tableId}`  
**请求方式**: GET  
**权限要求**: tool:gen:edit  
**功能描述**: 获取指定表的生成配置信息，用于编辑修改

**路径参数**:
- `tableId`: 表的唯一标识符

**响应示例**: 返回HTML页面，包含完整的配置表单

**章节来源**
- [GenController.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/controller/GenController.java#L130-L150)

### 4. 保存配置修改

**接口地址**: `/tool/gen/edit`  
**请求方式**: POST  
**权限要求**: tool:gen:edit  
**功能描述**: 保存修改后的生成配置

**请求参数**:
```json
{
  "tableId": 1,
  "tableName": "sys_user",
  "tableComment": "用户信息表",
  "className": "SysUser",
  "packageName": "com.ruoyi.system",
  "moduleName": "system",
  "businessName": "user",
  "functionName": "用户管理",
  "functionAuthor": "ruoyi",
  "tplCategory": "crud",
  "columns": [
    {
      "columnId": 1,
      "columnName": "user_id",
      "javaField": "userId",
      "javaType": "Long",
      "isPk": "1",
      "isInsert": "1",
      "isEdit": "1",
      "isList": "1",
      "isQuery": "1"
    }
  ]
}
```

**响应示例**:
```json
{
  "code": 200,
  "msg": "success"
}
```

**章节来源**
- [GenController.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/controller/GenController.java#L152-L162)

### 5. 同步数据库结构

**接口地址**: `/tool/gen/synchDb/{tableName}`  
**请求方式**: GET  
**权限要求**: tool:gen:edit  
**功能描述**: 强制同步数据库表结构到代码生成配置

**路径参数**:
- `tableName`: 要同步的表名

**响应示例**:
```json
{
  "code": 200,
  "msg": "success"
}
```

**章节来源**
- [GenController.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/controller/GenController.java#L240-L250)

### 6. 生成代码

**接口地址**: `/tool/gen/download/{tableName}`  
**请求方式**: GET  
**权限要求**: tool:gen:code  
**功能描述**: 下载指定表的代码生成结果（ZIP格式）

**路径参数**:
- `tableName`: 要生成代码的表名

**响应**: 返回ZIP文件流，包含完整的代码文件

**章节来源**
- [GenController.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/controller/GenController.java#L210-L220)

### 7. 预览代码

**接口地址**: `/tool/gen/preview/{tableId}`  
**请求方式**: GET  
**权限要求**: tool:gen:preview  
**功能描述**: 预览指定表的代码生成结果

**路径参数**:
- `tableId`: 表的唯一标识符

**响应示例**:
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "domain.java": "public class SysUser {...}",
    "controller.java": "public class SysUserController {...}",
    "service.java": "public interface ISysUserService {...}"
  }
}
```

**章节来源**
- [GenController.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/controller/GenController.java#L200-L210)

## 配置文件说明

### generator.yml配置文件

代码生成的核心配置通过`generator.yml`文件进行管理：

```yaml
# 代码生成配置
gen:
  # 作者信息
  author: ruoyi
  # 默认生成包路径
  packageName: com.ruoyi.system
  # 是否自动去除表前缀
  autoRemovePre: false
  # 表前缀（多个用逗号分隔）
  tablePrefix: sys_
  # 是否允许生成文件覆盖到本地
  allowOverwrite: false
```

### 配置项说明

| 配置项 | 类型 | 默认值 | 说明 |
|--------|------|--------|------|
| author | String | ruoyi | 生成代码的作者信息 |
| packageName | String | com.ruoyi.system | 默认的包路径 |
| autoRemovePre | Boolean | false | 是否自动去除表前缀 |
| tablePrefix | String | sys_ | 表前缀，多个用逗号分隔 |
| allowOverwrite | Boolean | false | 是否允许覆盖本地文件 |

**章节来源**
- [generator.yml](file://ruoyi-generator/src/main/resources/generator.yml#L1-L13)
- [GenConfig.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/config/GenConfig.java#L1-L88)

## 数据类型映射

### 数据库类型到Java类型的映射规则

系统根据数据库字段类型自动映射为对应的Java类型：

```mermaid
flowchart TD
DBType[数据库字段类型] --> CheckStr{字符串类型?}
CheckStr --> |是| StringType[String类型]
CheckStr --> |否| CheckText{文本类型?}
CheckText --> |是| TextAreaType[textarea类型]
CheckText --> |否| CheckTime{时间类型?}
CheckTime --> |是| DateType[Date类型]
CheckTime --> |否| CheckNumber{数字类型?}
CheckNumber --> |是| NumberType[数字类型]
CheckNumber --> |否| DefaultType[String类型]
NumberType --> CheckFloat{浮点数?}
CheckFloat --> |是| BigDecimalType[BigDecimal类型]
CheckFloat --> |否| CheckInt{整数?}
CheckInt --> |是| IntegerType[Integer类型]
CheckInt --> |否| LongType[Long类型]
```

**图表来源**
- [GenUtils.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/util/GenUtils.java#L40-L120)

### 查询类型映射

| 数据库类型 | 查询方式 | HTML组件 |
|------------|----------|----------|
| 字符串类型 | EQ | input |
| 文本类型 | LIKE | textarea |
| 时间类型 | EQ | datetime |
| 数字类型 | EQ | input |
| 状态字段 | EQ | radio |
| 类型字段 | EQ | select |
| 性别字段 | EQ | select |
| 文件字段 | EQ | upload |
| 内容字段 | LIKE | summernote |

**章节来源**
- [GenUtils.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/util/GenUtils.java#L120-L180)
- [GenConstants.java](file://ruoyi-common/src/main/java/com/ruoyi/common/constant/GenConstants.java#L40-L115)

## 常见问题与解决方案

### 1. 字段类型映射异常

**问题描述**: 数据库字段类型无法正确映射为Java类型

**解决方案**:
- 检查数据库字段类型是否在支持的范围内
- 在`GenUtils.java`中扩展类型映射逻辑
- 确认字段长度和精度信息正确解析

**章节来源**
- [GenUtils.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/util/GenUtils.java#L40-L120)

### 2. 主键识别错误

**问题描述**: 系统未能正确识别主键字段

**解决方案**:
- 确保数据库表定义了主键约束
- 检查字段名称是否符合主键命名规范
- 验证数据库驱动程序正确识别主键信息

### 3. 包名或模块名配置错误

**问题描述**: 生成的代码包结构不符合项目规范

**解决方案**:
- 检查`generator.yml`中的`packageName`配置
- 确认模块名和业务名的命名规范
- 验证Java包路径的层级关系

### 4. 文件覆盖权限问题

**问题描述**: 无法生成代码到本地文件系统

**解决方案**:
- 在`generator.yml`中设置`allowOverwrite: true`
- 检查目标目录的写入权限
- 确认文件系统空间充足

**章节来源**
- [GenConfig.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/config/GenConfig.java#L70-L88)

## 最佳实践

### 1. 配置管理最佳实践

- **版本控制**: 将`generator.yml`纳入版本控制系统
- **环境隔离**: 为不同环境维护不同的配置文件
- **定期备份**: 定期备份重要的生成配置

### 2. 代码生成流程

```mermaid
sequenceDiagram
participant Dev as 开发者
participant API as API接口
participant DB as 数据库
participant Gen as 生成器
Dev->>API : 查询数据库表列表
API->>DB : 获取表结构
DB-->>API : 返回表信息
API-->>Dev : 显示表列表
Dev->>API : 选择表并导入
API->>DB : 查询表字段
DB-->>API : 返回字段信息
API->>Gen : 初始化生成配置
Gen-->>API : 配置完成
API-->>Dev : 显示配置界面
Dev->>API : 修改配置参数
API->>Gen : 更新配置
Gen-->>API : 配置保存成功
API-->>Dev : 保存成功提示
Dev->>API : 预览代码
API->>Gen : 生成代码预览
Gen-->>API : 返回代码内容
API-->>Dev : 显示预览结果
Dev->>API : 生成并下载代码
API->>Gen : 执行代码生成
Gen-->>API : 返回ZIP文件
API-->>Dev : 下载代码包
```

**图表来源**
- [GenController.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/controller/GenController.java#L60-L280)

### 3. 自动化集成建议

- **CI/CD集成**: 将代码生成集成到持续集成流程中
- **API监控**: 监控API调用频率和成功率
- **错误处理**: 实现完善的错误处理和日志记录
- **性能优化**: 对大量表的批量操作进行异步处理

### 4. 安全考虑

- **权限控制**: 确保只有授权用户可以访问代码生成功能
- **输入验证**: 对所有用户输入进行严格验证
- **资源限制**: 限制单次生成的文件数量和大小
- **审计日志**: 记录所有代码生成操作的审计日志

**章节来源**
- [GenController.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/controller/GenController.java#L1-L309)

## 总结

RuoYi框架的代码生成配置API提供了一个完整、灵活且易于使用的代码生成解决方案。通过RESTful API接口，开发者可以轻松实现以下功能：

1. **数据库表结构查询**: 支持按条件查询数据库中的表结构信息
2. **字段信息获取**: 提供详细的字段类型、约束和映射信息
3. **配置灵活修改**: 支持对生成配置的个性化定制
4. **代码自动生成**: 提供多种生成方式，满足不同需求
5. **实时预览**: 支持代码生成结果的实时预览功能

该系统的设计充分考虑了开发效率和用户体验，通过合理的配置管理和类型映射机制，大大减少了重复性工作，提高了开发质量。同时，完善的错误处理和安全机制确保了系统的稳定性和可靠性。

对于希望快速搭建管理系统或需要标准化代码生成流程的团队，这套代码生成配置API无疑是一个理想的选择。通过合理的配置和使用，可以显著提升开发效率，减少人为错误，确保代码风格的一致性。