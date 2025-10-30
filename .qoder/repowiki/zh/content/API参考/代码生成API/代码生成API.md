# 代码生成器API文档

<cite>
**本文档中引用的文件**
- [GenController.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/controller/GenController.java)
- [GenTable.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/domain/GenTable.java)
- [GenTableColumn.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/domain/GenTableColumn.java)
- [IGenTableService.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/service/IGenTableService.java)
- [IGenTableColumnService.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/service/IGenTableColumnService.java)
- [GenUtils.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/util/GenUtils.java)
- [GenConfig.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/config/GenConfig.java)
- [GenConstants.java](file://ruoyi-common/src/main/java/com/ruoyi/common/constant/GenConstants.java)
- [generator.yml](file://ruoyi-generator/src/main/resources/generator.yml)
- [gen.html](file://ruoyi-generator/src/main/resources/templates/tool/gen/gen.html)
- [importTable.html](file://ruoyi-generator/src/main/resources/templates/tool/gen/importTable.html)
- [edit.html](file://ruoyi-generator/src/main/resources/templates/tool/gen/edit.html)
- [domain.java.vm](file://ruoyi-generator/src/main/resources/vm/java/domain.java.vm)
- [controller.java.vm](file://ruoyi-generator/src/main/resources/vm/java/controller.java.vm)
- [sql.vm](file://ruoyi-generator/src/main/resources/vm/sql/sql.vm)
</cite>

## 目录
1. [简介](#简介)
2. [项目架构](#项目架构)
3. [核心实体模型](#核心实体模型)
4. [API端点详解](#api端点详解)
5. [代码生成流程](#代码生成流程)
6. [模板引擎机制](#模板引擎机制)
7. [配置管理](#配置管理)
8. [权限控制](#权限控制)
9. [实践指南](#实践指南)
10. [故障排除](#故障排除)

## 简介

RuoYi代码生成器是一个功能强大的自动化代码生成工具，支持从数据库表结构自动生成完整的Java Web应用代码。该系统提供了完整的CRUD操作、树形结构、主子表等多种业务场景的代码生成能力，同时支持自定义模板和配置选项。

### 主要特性

- **多模板支持**：支持单表、树形结构、主子表三种生成模板
- **智能字段识别**：自动识别主键、必填字段、查询字段等元数据
- **灵活配置**：支持包路径、模块名、业务名等自定义配置
- **权限控制**：基于角色和权限的细粒度访问控制
- **批量操作**：支持批量导入、生成和同步操作

## 项目架构

```mermaid
graph TB
subgraph "前端层"
A[代码生成页面] --> B[导入表结构页面]
A --> C[编辑配置页面]
A --> D[预览页面]
end
subgraph "控制器层"
E[GenController] --> F[权限验证]
E --> G[业务处理]
end
subgraph "服务层"
H[IGenTableService] --> I[IGenTableColumnService]
H --> J[GenUtils工具类]
H --> K[GenConfig配置]
end
subgraph "数据层"
L[GenTableMapper] --> M[GenTableColumnMapper]
end
subgraph "模板引擎"
N[Velocity引擎] --> O[Java模板]
N --> P[HTML模板]
N --> Q[SQL模板]
end
A --> E
E --> H
H --> L
H --> N
```

**图表来源**
- [GenController.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/controller/GenController.java#L1-L50)
- [IGenTableService.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/service/IGenTableService.java#L1-L30)

**章节来源**
- [GenController.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/controller/GenController.java#L1-L309)
- [IGenTableService.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/service/IGenTableService.java#L1-L130)

## 核心实体模型

### GenTable - 业务表实体

GenTable是代码生成的核心实体，包含了表的基本信息、生成配置和关联关系。

```mermaid
classDiagram
class GenTable {
+Long tableId
+String tableName
+String tableComment
+String className
+String tplCategory
+String packageName
+String moduleName
+String businessName
+String functionName
+String functionAuthor
+String genType
+String genPath
+String options
+GenTableColumn pkColumn
+GenTableColumn[] columns
+GenTable subTable
+isCrud() boolean
+isTree() boolean
+isSub() boolean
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
+isRequired() boolean
+isInsert() boolean
+isEdit() boolean
+isList() boolean
+isQuery() boolean
}
GenTable --> GenTableColumn : "包含"
```

**图表来源**
- [GenTable.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/domain/GenTable.java#L15-L100)
- [GenTableColumn.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/domain/GenTableColumn.java#L15-L80)

### 数据结构说明

| 字段名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| tableId | Long | 是 | 表编号，主键 |
| tableName | String | 是 | 表名称 |
| tableComment | String | 是 | 表描述 |
| className | String | 是 | 实体类名称 |
| tplCategory | String | 是 | 生成模板类别 |
| packageName | String | 是 | 生成包路径 |
| moduleName | String | 是 | 生成模块名 |
| businessName | String | 是 | 生成业务名 |
| functionName | String | 是 | 生成功能名 |
| functionAuthor | String | 是 | 作者 |
| genType | String | 是 | 生成代码方式 |
| options | String | 否 | 其它生成选项 |

**章节来源**
- [GenTable.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/domain/GenTable.java#L1-L385)
- [GenTableColumn.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/domain/GenTableColumn.java#L1-L373)

## API端点详解

### 1. 代码生成列表查询

**端点**: `POST /tool/gen/list`  
**权限**: `tool:gen:list`  
**功能**: 查询已配置的代码生成列表

**请求参数**:
```json
{
  "tableName": "sys_user",
  "tableComment": "用户信息",
  "params": {
    "beginTime": "2024-01-01 00:00:00",
    "endTime": "2024-12-31 23:59:59"
  }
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
      "createTime": "2024-01-15 10:30:00"
    }
  ],
  "total": 1
}
```

### 2. 数据库表列表查询

**端点**: `POST /tool/gen/db/list`  
**权限**: `tool:gen:list`  
**功能**: 查询数据库中的所有表结构

**请求参数**: 与列表查询相同

**响应字段**:
- `tableName`: 表名称
- `tableComment`: 表描述
- `createTime`: 创建时间
- `updateTime`: 更新时间

### 3. 表结构导入

**端点**: `GET /tool/gen/importTable`  
**权限**: `tool:gen:list`  
**功能**: 进入导入表结构页面

**端点**: `POST /tool/gen/importTable`  
**权限**: `tool:gen:list`  
**功能**: 导入选中的数据库表到代码生成配置

**请求参数**:
```json
{
  "tables": "sys_user,sys_role,sys_menu"
}
```

**响应**:
```json
{
  "code": 200,
  "msg": "导入成功"
}
```

### 4. 表字段列表查询

**端点**: `POST /tool/gen/column/list`  
**权限**: `tool:gen:list`  
**功能**: 查询指定表的字段信息

**请求参数**:
```json
{
  "tableId": 1
}
```

**响应字段**:
- `columnId`: 字段编号
- `columnName`: 字段名称
- `columnComment`: 字段描述
- `javaType`: Java类型
- `javaField`: Java属性名
- `isPk`: 是否主键
- `isRequired`: 是否必填
- `isInsert`: 是否插入字段
- `isEdit`: 是否编辑字段
- `isList`: 是否列表字段
- `isQuery`: 是否查询字段

### 5. 代码生成配置编辑

**端点**: `GET /tool/gen/edit/{tableId}`  
**权限**: `tool:gen:edit`  
**功能**: 获取表的编辑配置页面

**端点**: `POST /tool/gen/edit`  
**权限**: `tool:gen:edit`  
**功能**: 保存代码生成配置

**请求参数**: 完整的GenTable对象

**响应**:
```json
{
  "code": 200,
  "msg": "保存成功"
}
```

### 6. 代码预览

**端点**: `GET /tool/gen/preview/{tableId}`  
**权限**: `tool:gen:preview`  
**功能**: 预览生成的代码内容

**响应格式**:
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "domain.java": "public class SysUser {...}",
    "controller.java": "public class SysUserController {...}",
    "mapper.java": "public interface SysUserMapper {...}",
    "service.java": "public interface ISysUserService {...}",
    "serviceImpl.java": "public class SysUserServiceImpl {...}",
    "mapper.xml": "<mapper namespace=\"...\">...</mapper>",
    "sql.sql": "-- 菜单 SQL..."
  }
}
```

### 7. 代码生成与下载

**端点**: `GET /tool/gen/download/{tableName}`  
**权限**: `tool:gen:code`  
**功能**: 下载生成的代码压缩包

**端点**: `GET /tool/gen/genCode/{tableName}`  
**权限**: `tool:gen:code`  
**功能**: 生成代码到指定路径

**端点**: `GET /tool/gen/batchGenCode`  
**权限**: `tool:gen:code`  
**功能**: 批量生成代码

**请求参数**:
```json
{
  "tables": "sys_user,sys_role,sys_menu"
}
```

### 8. 数据库同步

**端点**: `GET /tool/gen/synchDb/{tableName}`  
**权限**: `tool:gen:edit`  
**功能**: 同步数据库表结构到代码生成配置

**响应**:
```json
{
  "code": 200,
  "msg": "同步成功"
}
```

**章节来源**
- [GenController.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/controller/GenController.java#L50-L309)

## 代码生成流程

### 完整生成流程图

```mermaid
flowchart TD
A[开始] --> B[选择数据库表]
B --> C[导入表结构]
C --> D[配置生成选项]
D --> E[编辑字段属性]
E --> F[预览代码]
F --> G{确认生成?}
G --> |是| H[生成代码]
G --> |否| F
H --> I[下载ZIP包]
H --> J[生成到本地]
I --> K[结束]
J --> K
subgraph "配置选项"
D1[模板类型]
D2[包路径]
D3[模块名]
D4[业务名]
D5[功能名]
D6[作者]
D7[生成方式]
end
D --> D1
D --> D2
D --> D3
D --> D4
D --> D5
D --> D6
D --> D7
```

**图表来源**
- [GenController.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/controller/GenController.java#L80-L150)

### 模板分类说明

| 模板类型 | 常量值 | 适用场景 | 生成特点 |
|----------|--------|----------|----------|
| CRUD | `crud` | 单表基本操作 | 增删改查完整功能 |
| 树形 | `tree` | 树形结构数据 | 支持层级关系 |
| 主子表 | `sub` | 主子表关联 | 支持一对多关系 |

### 字段属性配置

系统根据字段特征自动配置以下属性：

| 属性 | 自动配置规则 | 示例 |
|------|-------------|------|
| Java类型 | 根据数据库类型映射 | `VARCHAR -> String` |
| 显示类型 | 根据字段命名规则 | `status -> radio` |
| 查询方式 | 根据字段命名规则 | `name -> LIKE` |
| 必填字段 | 排除系统字段 | `id, create_time -> 不必填` |

**章节来源**
- [GenUtils.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/util/GenUtils.java#L1-L253)
- [GenConstants.java](file://ruoyi-common/src/main/java/com/ruoyi/common/constant/GenConstants.java#L1-L115)

## 模板引擎机制

### Velocity模板系统

代码生成器使用Apache Velocity作为模板引擎，支持动态代码生成。

```mermaid
graph LR
A[模板文件] --> B[Velocity引擎]
C[数据模型] --> B
B --> D[生成代码]
subgraph "模板类型"
E[java/domain.java.vm]
F[java/controller.java.vm]
G[html/list.html.vm]
H[sql/sql.vm]
end
subgraph "数据模型"
I[GenTable对象]
J[GenTableColumn列表]
K[系统常量]
end
E --> B
F --> B
G --> B
H --> B
I --> C
J --> C
K --> C
```

**图表来源**
- [domain.java.vm](file://ruoyi-generator/src/main/resources/vm/java/domain.java.vm#L1-L50)
- [controller.java.vm](file://ruoyi-generator/src/main/resources/vm/java/controller.java.vm#L1-L50)

### 变量映射机制

模板中的变量通过数据模型动态注入：

| 变量名 | 来源 | 示例值 |
|--------|------|--------|
| `${packageName}` | GenTable.packageName | `com.ruoyi.system` |
| `${ClassName}` | GenTable.className | `SysUser` |
| `${functionName}` | GenTable.functionName | `用户信息` |
| `${author}` | GenConfig.author | `ruoyi` |
| `${datetime}` | 当前时间 | `2024-01-15 10:30:00` |
| `${columns}` | GenTable.columns | 字段列表 |

### 模板文件结构

```
ruoyi-generator/src/main/resources/vm/
├── java/
│   ├── domain.java.vm          # 实体类模板
│   ├── controller.java.vm      # 控制器模板
│   ├── service.java.vm         # 服务接口模板
│   ├── serviceImpl.java.vm     # 服务实现模板
│   ├── mapper.java.vm          # Mapper接口模板
│   └── sub-domain.java.vm      # 子表实体模板
├── html/
│   ├── add.html.vm             # 添加页面模板
│   ├── edit.html.vm            # 编辑页面模板
│   ├── list.html.vm            # 列表页面模板
│   └── list-tree.html.vm       # 树形列表模板
├── xml/
│   └── mapper.xml.vm           # Mapper XML模板
└── sql/
    └── sql.vm                  # SQL脚本模板
```

**章节来源**
- [domain.java.vm](file://ruoyi-generator/src/main/resources/vm/java/domain.java.vm#L1-L106)
- [controller.java.vm](file://ruoyi-generator/src/main/resources/vm/java/controller.java.vm#L1-L204)
- [sql.vm](file://ruoyi-generator/src/main/resources/vm/sql/sql.vm#L1-L23)

## 配置管理

### 系统配置

代码生成器的配置通过`generator.yml`文件管理：

```yaml
# 代码生成配置
gen:
  # 作者
  author: ruoyi
  # 默认生成包路径
  packageName: com.ruoyi.system
  # 自动去除表前缀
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
| packageName | String | com.ruoyi.system | 默认生成包路径 |
| autoRemovePre | Boolean | false | 是否自动去除表前缀 |
| tablePrefix | String | sys_ | 表前缀，多个用逗号分隔 |
| allowOverwrite | Boolean | false | 是否允许覆盖本地文件 |

### 动态配置

系统还支持运行时动态配置：

```mermaid
classDiagram
class GenConfig {
+String author
+String packageName
+boolean autoRemovePre
+String tablePrefix
+boolean allowOverwrite
+getAuthor() String
+getPackageName() String
+isAllowOverwrite() boolean
}
class GenUtils {
+initTable(GenTable, String) void
+initColumnField(GenTableColumn, GenTable) void
+convertClassName(String) String
+getModuleName(String) String
+getBusinessName(String) String
}
GenConfig --> GenUtils : "提供配置"
```

**图表来源**
- [GenConfig.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/config/GenConfig.java#L15-L50)
- [GenUtils.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/util/GenUtils.java#L20-L60)

**章节来源**
- [generator.yml](file://ruoyi-generator/src/main/resources/generator.yml#L1-L13)
- [GenConfig.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/config/GenConfig.java#L1-L88)

## 权限控制

### 角色权限矩阵

| 功能模块 | 视图权限 | 列表权限 | 编辑权限 | 删除权限 | 预览权限 | 代码生成权限 |
|----------|----------|----------|----------|----------|----------|--------------|
| 代码生成 | tool:gen:view | tool:gen:list | tool:gen:edit | tool:gen:remove | tool:gen:preview | tool:gen:code |

### 权限注解

系统使用Shiro进行权限控制：

```java
// 查看权限
@RequiresPermissions("tool:gen:view")

// 列表权限
@RequiresPermissions("tool:gen:list")

// 编辑权限
@RequiresPermissions("tool:gen:edit")

// 删除权限
@RequiresPermissions("tool:gen:remove")

// 预览权限
@RequiresPermissions("tool:gen:preview")

// 代码生成权限
@RequiresPermissions("tool:gen:code")
```

### 角色要求

- **创建表结构**: 需要`admin`角色
- **批量生成代码**: 需要`tool:gen:code`权限
- **导入表结构**: 需要`tool:gen:list`权限

**章节来源**
- [GenController.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/controller/GenController.java#L40-L80)

## 实践指南

### 集成开发实践

#### 1. 基础集成步骤

```java
// 1. 导入表结构
@PostMapping("/importTables")
public AjaxResult importTables(@RequestParam String tables) {
    String[] tableNames = tables.split(",");
    List<GenTable> tableList = genTableService.selectDbTableListByNames(tableNames);
    String operName = getCurrentUser().getUserName();
    genTableService.importGenTable(tableList, operName);
    return AjaxResult.success();
}

// 2. 配置生成选项
@PostMapping("/generateConfig")
public AjaxResult generateConfig(@RequestBody GenTable genTable) {
    genTableService.validateEdit(genTable);
    genTableService.updateGenTable(genTable);
    return AjaxResult.success();
}

// 3. 预览代码
@GetMapping("/preview/{tableId}")
public AjaxResult previewCode(@PathVariable Long tableId) {
    Map<String, String> previewData = genTableService.previewCode(tableId);
    return AjaxResult.success(previewData);
}

// 4. 生成代码
@GetMapping("/generate/{tableName}")
public AjaxResult generateCode(@PathVariable String tableName) {
    genTableService.generatorCode(tableName);
    return AjaxResult.success();
}
```

#### 2. 批量处理示例

```java
@RestController
@RequestMapping("/api/codegen")
public class CodeGenApiController {
    
    @PostMapping("/batch")
    public AjaxResult batchGenerate(@RequestBody BatchGenerateRequest request) {
        try {
            // 验证权限
            validateBatchPermission(request.getTables());
            
            // 批量生成
            byte[] zipData = genTableService.downloadCode(request.getTables().toArray(new String[0]));
            
            // 返回下载链接或直接返回文件流
            return AjaxResult.success().put("file", Base64.getEncoder().encodeToString(zipData));
            
        } catch (Exception e) {
            return AjaxResult.error("批量生成失败: " + e.getMessage());
        }
    }
    
    private void validateBatchPermission(List<String> tables) {
        // 验证批量操作权限
        if (tables.size() > 10) {
            throw new BusinessException("批量操作最多支持10个表");
        }
    }
}
```

#### 3. 自定义模板开发

```java
// 开发自定义模板需要：
// 1. 在vm目录下创建新的模板文件
// 2. 在GenTable中添加模板标识
// 3. 在GenUtils中添加对应的处理逻辑

// 示例：添加Vue组件模板
// 文件位置: ruoyi-generator/src/main/resources/vm/vue/
// 文件名: component.vue.vm

// 模板内容示例：
/*
<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>{{ functionName }}</span>
          <el-button-group>
            <el-button @click="handleAdd" type="primary" icon="Plus">新增</el-button>
            <el-button @click="handleRefresh" icon="Refresh">刷新</el-button>
          </el-button-group>
        </div>
      </template>
      
      <el-table :data="tableData" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="名称" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button @click="handleEdit(row)" type="text" size="small">编辑</el-button>
            <el-button @click="handleDelete(row)" type="text" size="small" style="color: #f56c6c;">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

const tableData = ref([])
const functionName = ref('${functionName}')

// 加载数据
const loadData = async () => {
  try {
    const response = await axios.post('/${moduleName}/${businessName}/list')
    tableData.value = response.data.rows
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

// 新增操作
const handleAdd = () => {
  // 实现新增逻辑
}

// 编辑操作
const handleEdit = (row) => {
  // 实现编辑逻辑
}

// 删除操作
const handleDelete = (row) => {
  // 实现删除逻辑
}

onMounted(() => {
  loadData()
})
</script>
*/
```

### 最佳实践建议

#### 1. 性能优化

- **批量操作限制**: 单次批量操作不超过10个表
- **内存管理**: 大表生成时注意内存使用
- **异步处理**: 对于复杂表结构采用异步生成

#### 2. 错误处理

```java
@Service
public class CodeGenerationService {
    
    public void safeGenerate(String tableName) {
        try {
            // 验证表是否存在
            if (!tableExists(tableName)) {
                throw new BusinessException("表不存在: " + tableName);
            }
            
            // 验证权限
            validatePermission(tableName);
            
            // 生成代码
            genTableService.generatorCode(tableName);
            
        } catch (BusinessException e) {
            log.warn("代码生成失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("代码生成异常", e);
            throw new BusinessException("代码生成失败，请联系管理员");
        }
    }
}
```

#### 3. 日志记录

```java
@Log(title = "代码生成", businessType = BusinessType.GENCODE)
@PostMapping("/generate")
public AjaxResult generate(@RequestParam String tableName) {
    log.info("开始生成代码: {}", tableName);
    
    try {
        genTableService.generatorCode(tableName);
        log.info("代码生成完成: {}", tableName);
        return AjaxResult.success("代码生成成功");
        
    } catch (Exception e) {
        log.error("代码生成失败: {}", tableName, e);
        return AjaxResult.error("代码生成失败: " + e.getMessage());
    }
}
```

## 故障排除

### 常见问题及解决方案

#### 1. 表结构导入失败

**问题现象**: 导入表结构时提示"表不存在"或"权限不足"

**解决方案**:
```java
// 检查数据库连接
@Autowired
private DataSource dataSource;

public void checkDatabaseConnection() {
    try (Connection connection = dataSource.getConnection()) {
        DatabaseMetaData metaData = connection.getMetaData();
        log.info("数据库连接正常: {}, 版本: {}", 
                 metaData.getDatabaseProductName(), 
                 metaData.getDatabaseProductVersion());
    } catch (SQLException e) {
        log.error("数据库连接失败", e);
        throw new BusinessException("数据库连接失败，请检查配置");
    }
}

// 检查表权限
public void checkTablePermission(String tableName) {
    try (Connection connection = dataSource.getConnection()) {
        DatabaseMetaData metaData = connection.getMetaData();
        ResultSet resultSet = metaData.getTables(null, null, tableName, null);
        
        if (!resultSet.next()) {
            throw new BusinessException("表不存在: " + tableName);
        }
    } catch (SQLException e) {
        throw new BusinessException("检查表权限失败: " + e.getMessage());
    }
}
```

#### 2. 代码生成失败

**问题现象**: 生成代码时出现编译错误或文件写入失败

**解决方案**:
```java
// 验证生成路径
public void validateGenerationPath(String genPath) {
    File path = new File(genPath);
    
    if (!path.exists()) {
        if (!path.mkdirs()) {
            throw new BusinessException("无法创建生成路径: " + genPath);
        }
    }
    
    if (!path.canWrite()) {
        throw new BusinessException("生成路径不可写: " + genPath);
    }
}

// 验证包名格式
public void validatePackageName(String packageName) {
    if (!packageName.matches("^[a-zA-Z][a-zA-Z0-9\\.]*$")) {
        throw new BusinessException("包名格式不正确，必须以字母开头，只能包含字母、数字和点号");
    }
}
```

#### 3. 模板渲染错误

**问题现象**: 生成的代码中包含未解析的模板变量

**解决方案**:
```java
// 模板验证
public void validateTemplate(String templateContent, Map<String, Object> model) {
    try {
        // 解析模板语法
        Template template = new Template("test", new StringReader(templateContent), new Properties());
        
        // 渲染测试
        StringWriter writer = new StringWriter();
        template.merge(model, writer);
        
        log.info("模板验证通过");
        
    } catch (Exception e) {
        log.error("模板验证失败", e);
        throw new BusinessException("模板语法错误: " + e.getMessage());
    }
}
```

### 调试技巧

#### 1. 启用详细日志

```yaml
logging:
  level:
    com.ruoyi.generator: DEBUG
    org.apache.velocity: DEBUG
```

#### 2. 模板调试

```java
// 在GenUtils中添加调试输出
public static void debugTemplate(String templateName, Map<String, Object> context) {
    log.debug("模板名称: {}", templateName);
    log.debug("上下文字数: {}", context.size());
    
    for (Map.Entry<String, Object> entry : context.entrySet()) {
        log.debug("变量: {} = {}", entry.getKey(), entry.getValue());
    }
}
```

#### 3. 性能监控

```java
@Around("@annotation(Log)")
public Object performanceMonitor(ProceedingJoinPoint joinPoint) throws Throwable {
    long startTime = System.currentTimeMillis();
    
    try {
        Object result = joinPoint.proceed();
        long duration = System.currentTimeMillis() - startTime;
        
        log.info("{} 执行耗时: {}ms", joinPoint.getSignature().getName(), duration);
        
        return result;
        
    } catch (Exception e) {
        log.error("{} 执行异常", joinPoint.getSignature().getName(), e);
        throw e;
    }
}
```

**章节来源**
- [GenController.java](file://ruoyi-generator/src/main/java/com/ruoyi/generator/controller/GenController.java#L200-L309)

## 总结

RuoYi代码生成器是一个功能完整、设计精良的自动化代码生成工具。通过本文档的详细介绍，开发者可以：

1. **全面掌握API接口**: 了解所有HTTP端点的功能和使用方法
2. **深入理解架构设计**: 掌握核心实体模型和业务流程
3. **熟练运用模板机制**: 学会开发和定制代码生成模板
4. **有效集成到项目**: 将代码生成功能无缝集成到自定义工具中
5. **解决常见问题**: 快速定位和解决开发过程中的各种问题

该系统的设计理念体现了"约定优于配置"的原则，通过智能化的字段识别和模板机制，大大提高了开发效率，减少了重复性工作。同时，完善的权限控制和配置管理确保了系统的安全性和灵活性。

随着项目的不断发展，代码生成器将继续演进，为开发者提供更加强大和便捷的代码生成能力。