# 部门管理API文档

<cite>
**本文档中引用的文件**
- [SysDeptController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDeptController.java)
- [SysDept.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/entity/SysDept.java)
- [ISysDeptService.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/ISysDeptService.java)
- [SysDeptServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysDeptServiceImpl.java)
- [SysDeptMapper.xml](file://ruoyi-system/src/main/resources/mapper/system/SysDeptMapper.xml)
- [Ztree.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/Ztree.java)
- [DataScope.java](file://ruoyi-common/src/main/java/com/ruoyi/common/annotation/DataScope.java)
- [DataScopeAspect.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/aspectj/DataScopeAspect.java)
- [UserConstants.java](file://ruoyi-common/src/main/java/com/ruoyi/common/constant/UserConstants.java)
</cite>

## 目录
1. [简介](#简介)
2. [项目架构](#项目架构)
3. [核心组件](#核心组件)
4. [API端点详解](#api端点详解)
5. [部门树形结构接口](#部门树形结构接口)
6. [数据权限控制](#数据权限控制)
7. [部门操作流程](#部门操作流程)
8. [错误处理机制](#错误处理机制)
9. [最佳实践](#最佳实践)
10. [总结](#总结)

## 简介

RuoYi框架的部门管理模块提供了完整的部门CRUD功能，支持树形结构展示、数据权限控制、部门层级管理等功能。该模块采用分层架构设计，通过控制器、服务层、数据访问层的分离实现了良好的代码组织和可维护性。

## 项目架构

部门管理模块采用经典的三层架构模式：

```mermaid
graph TB
subgraph "表现层 (Presentation Layer)"
Controller["SysDeptController<br/>部门控制器"]
end
subgraph "业务逻辑层 (Business Logic Layer)"
Service["ISysDeptService<br/>部门服务接口"]
ServiceImpl["SysDeptServiceImpl<br/>部门服务实现"]
end
subgraph "数据访问层 (Data Access Layer)"
Mapper["SysDeptMapper<br/>部门数据访问接口"]
MapperXML["SysDeptMapper.xml<br/>MyBatis映射配置"]
end
subgraph "数据模型层"
Entity["SysDept<br/>部门实体"]
Ztree["Ztree<br/>树形结构实体"]
end
Controller --> Service
Service --> ServiceImpl
ServiceImpl --> Mapper
Mapper --> MapperXML
ServiceImpl --> Entity
ServiceImpl --> Ztree
```

**图表来源**
- [SysDeptController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDeptController.java#L1-L190)
- [SysDeptServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysDeptServiceImpl.java#L1-L329)
- [SysDeptMapper.xml](file://ruoyi-system/src/main/resources/mapper/system/SysDeptMapper.xml#L1-L158)

## 核心组件

### 部门实体类 (SysDept)

部门实体类包含了部门管理所需的所有字段，支持树形结构的层次化管理：

| 字段名 | 类型 | 描述 | 约束 |
|--------|------|------|------|
| deptId | Long | 部门ID | 主键，自增 |
| parentId | Long | 父部门ID | 外键，指向同一表 |
| ancestors | String | 祖级列表 | 存储祖先部门ID路径 |
| deptName | String | 部门名称 | 必填，最大30字符 |
| orderNum | Integer | 显示顺序 | 必填，用于排序 |
| leader | String | 负责人 | 最大20字符 |
| phone | String | 联系电话 | 最大11字符 |
| email | String | 邮箱 | 最大50字符，需验证格式 |
| status | String | 部门状态 | 0正常，1停用 |
| delFlag | String | 删除标志 | 0存在，2删除 |

**节来源**
- [SysDept.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/entity/SysDept.java#L1-L204)

### 树形结构实体类 (Ztree)

树形结构实体类用于前端树形控件的数据传输：

| 字段名 | 类型 | 描述 |
|--------|------|------|
| id | Long | 节点ID |
| pId | Long | 父节点ID |
| name | String | 节点名称 |
| title | String | 节点标题 |
| checked | Boolean | 是否勾选 |
| open | Boolean | 是否展开 |
| nocheck | Boolean | 是否可勾选 |

**节来源**
- [Ztree.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/Ztree.java#L1-L105)

## API端点详解

### 1. 部门列表查询

**端点**: `POST /system/dept/list`  
**权限**: `system:dept:list`  
**描述**: 查询部门列表，支持条件过滤和数据权限控制

**请求参数**:
```json
{
  "deptId": "部门ID",
  "parentId": "父部门ID", 
  "deptName": "部门名称",
  "status": "部门状态(0正常,1停用)"
}
```

**响应示例**:
```json
[
  {
    "deptId": 100,
    "parentId": 0,
    "ancestors": "0",
    "deptName": "总公司",
    "orderNum": 0,
    "leader": "张三",
    "phone": "13800138000",
    "email": "admin@example.com",
    "status": "0",
    "delFlag": "0"
  }
]
```

**节来源**
- [SysDeptController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDeptController.java#L40-L45)
- [SysDeptServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysDeptServiceImpl.java#L35-L42)

### 2. 部门新增

**端点**: `POST /system/dept/add`  
**权限**: `system:dept:add`  
**描述**: 新增部门，自动计算祖级路径

**请求体**:
```json
{
  "parentId": 100,
  "deptName": "研发部",
  "orderNum": 1,
  "leader": "李四",
  "phone": "13900139000",
  "email": "dev@example.com",
  "status": "0"
}
```

**响应**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": 1
}
```

**节来源**
- [SysDeptController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDeptController.java#L58-L70)
- [SysDeptServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysDeptServiceImpl.java#L165-L178)

### 3. 部门编辑

**端点**: `POST /system/dept/edit`  
**权限**: `system:dept:edit`  
**描述**: 编辑部门信息，支持树形结构调整

**请求体**:
```json
{
  "deptId": 101,
  "parentId": 100,
  "deptName": "技术部",
  "orderNum": 2,
  "leader": "王五",
  "phone": "13700137000",
  "email": "tech@example.com",
  "status": "0"
}
```

**响应**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": 1
}
```

**节来源**
- [SysDeptController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDeptController.java#L103-L125)
- [SysDeptServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysDeptServiceImpl.java#L180-L210)

### 4. 部门删除

**端点**: `GET /system/dept/remove/{deptId}`  
**权限**: `system:dept:remove`  
**描述**: 删除部门前进行依赖检查

**删除规则**:
1. 不能删除存在下级部门的部门
2. 不能删除关联用户的部门
3. 需要具备数据权限

**响应示例**:
```json
{
  "code": 500,
  "msg": "存在下级部门,不允许删除"
}
```

**节来源**
- [SysDeptController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDeptController.java#L134-L147)
- [SysDeptServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysDeptServiceImpl.java#L154-L163)

### 5. 部门状态变更

**端点**: `POST /system/dept/status/{deptId}`  
**权限**: `system:dept:edit`  
**描述**: 变更部门状态，同时更新相关权限

**请求体**:
```json
{
  "deptId": 101,
  "status": "1"
}
```

**节来源**
- [SysDeptServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysDeptServiceImpl.java#L211-L242)

## 部门树形结构接口

### selectDeptTree - 部门树选择

**端点**: `GET /system/dept/selectDeptTree/{deptId}`  
**权限**: `system:dept:list`  
**描述**: 选择部门树，用于部门选择器

**路径参数**:
- `deptId`: 当前选中部门ID

**返回页面**: `system/dept/tree`

**节来源**
- [SysDeptController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDeptController.java#L158-L167)

### treeDataExcludeChild - 排除下级的部门树

**端点**: `GET /system/dept/treeData/{excludeId}`  
**权限**: `system:dept:list`  
**描述**: 加载部门列表树，排除指定部门及其下级

**路径参数**:
- `excludeId`: 排除的部门ID

**返回数据格式**:
```json
[
  {
    "id": 100,
    "pId": 0,
    "name": "总公司",
    "title": "总公司",
    "checked": false,
    "open": true
  }
]
```

**使用场景**:
1. 部门迁移时，排除目标部门及其子部门
2. 创建新部门时，排除现有部门树
3. 部门合并操作

**节来源**
- [SysDeptController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDeptController.java#L179-L188)
- [SysDeptServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysDeptServiceImpl.java#L57-L72)

### 树形结构数据流程

```mermaid
sequenceDiagram
participant Client as 客户端
participant Controller as 控制器
participant Service as 服务层
participant Mapper as 数据访问层
participant DB as 数据库
Client->>Controller : GET /system/dept/treeData/101
Controller->>Service : selectDeptTreeExcludeChild(dept)
Service->>Service : 设置excludeId参数
Service->>Mapper : selectDeptList(dept)
Mapper->>DB : 查询部门数据
DB-->>Mapper : 返回部门列表
Mapper-->>Service : 返回部门数据
Service->>Service : 过滤排除的部门
Service->>Service : 构建Ztree结构
Service-->>Controller : 返回Ztree列表
Controller-->>Client : 返回树形数据
```

**图表来源**
- [SysDeptServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysDeptServiceImpl.java#L57-L72)

## 数据权限控制

### @DataScope 注解

部门管理模块使用`@DataScope`注解实现数据权限控制：

```java
@DataScope(deptAlias = "d")
public List<SysDept> selectDeptList(SysDept dept)
```

**注解属性**:
- `deptAlias`: 部门表别名，默认"d"
- `userAlias`: 用户表别名，默认""
- `permission`: 权限字符，默认从权限注解获取

**节来源**
- [DataScope.java](file://ruoyi-common/src/main/java/com/ruoyi/common/annotation/DataScope.java#L1-L34)
- [SysDeptServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysDeptServiceImpl.java#L35-L42)

### 数据权限过滤机制

```mermaid
flowchart TD
Start([开始查询]) --> CheckAdmin{"是否超级管理员?"}
CheckAdmin --> |是| NoFilter[无需过滤]
CheckAdmin --> |否| GetRoles[获取用户角色]
GetRoles --> CheckScope[检查数据权限范围]
CheckScope --> ScopeAll{"全部数据?"}
ScopeAll --> |是| NoFilter
ScopeAll --> |否| ScopeCustom{"自定义数据?"}
ScopeCustom --> |是| CustomFilter[自定义权限过滤]
ScopeCustom --> |否| DeptFilter[部门权限过滤]
DeptFilter --> DeptChild{"部门及以下?"}
DeptChild --> |是| ChildFilter[过滤子部门]
DeptChild --> |否| DeptOnly[仅本部门]
CustomFilter --> ApplySQL[应用SQL过滤]
ChildFilter --> ApplySQL
DeptOnly --> ApplySQL
ApplySQL --> ExecuteQuery[执行查询]
NoFilter --> ExecuteQuery
ExecuteQuery --> End([返回结果])
```

**图表来源**
- [DataScopeAspect.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/aspectj/DataScopeAspect.java#L57-L181)

### 数据权限范围类型

| 权限范围 | 值 | 描述 |
|----------|-----|------|
| 全部数据权限 | 1 | 可查看所有数据 |
| 自定义数据权限 | 2 | 仅可查看指定部门数据 |
| 部门数据权限 | 3 | 仅可查看本部门数据 |
| 部门及以下数据权限 | 4 | 可查看本部门及子部门数据 |
| 仅本人数据权限 | 5 | 仅可查看本人创建的数据 |

**节来源**
- [DataScopeAspect.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/aspectj/DataScopeAspect.java#L25-L55)

### 部门数据权限检查

```java
@Override
public void checkDeptDataScope(Long deptId)
{
    if (!SysUser.isAdmin(ShiroUtils.getUserId()) && StringUtils.isNotNull(deptId))
    {
        SysDept dept = new SysDept();
        dept.setDeptId(deptId);
        List<SysDept> depts = SpringUtils.getAopProxy(this).selectDeptList(dept);
        if (StringUtils.isEmpty(depts))
        {
            throw new ServiceException("没有权限访问部门数据！");
        }
    }
}
```

**节来源**
- [SysDeptServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysDeptServiceImpl.java#L307-L327)

## 部门操作流程

### 部门新增流程

```mermaid
flowchart TD
Start([开始新增]) --> ValidateParent[验证父部门状态]
ValidateParent --> ParentNormal{"父部门正常?"}
ParentNormal --> |否| ErrorParent[抛出异常：部门停用]
ParentNormal --> |是| CalcAncestors[计算祖级路径]
CalcAncestors --> InsertDept[插入部门记录]
InsertDept --> Success([新增成功])
ErrorParent --> End([结束])
Success --> End
```

**图表来源**
- [SysDeptServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysDeptServiceImpl.java#L165-L178)

### 部门编辑流程

```mermaid
flowchart TD
Start([开始编辑]) --> CheckScope[检查数据权限]
CheckScope --> ValidateName[验证部门名称唯一]
ValidateName --> NameUnique{"名称唯一?"}
NameUnique --> |否| ErrorName[返回错误：名称重复]
NameUnique --> |是| ValidateSelfRef[验证自引用]
ValidateSelfRef --> SelfRef{"自引用?"}
SelfRef --> |是| ErrorSelf[返回错误：不能设为自己的上级]
SelfRef --> |否| ValidateStop[验证停用状态]
ValidateStop --> StopWithChild{"停用且有子部门?"}
StopWithChild --> |是| ErrorChild[返回错误：包含未停用子部门]
StopWithChild --> |否| UpdateDept[更新部门信息]
UpdateDept --> UpdateChildren[更新子部门路径]
UpdateChildren --> Success([编辑成功])
ErrorName --> End([结束])
ErrorSelf --> End
ErrorChild --> End
Success --> End
```

**图表来源**
- [SysDeptServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysDeptServiceImpl.java#L180-L210)

### 部门删除流程

```mermaid
flowchart TD
Start([开始删除]) --> CheckChildren[检查子部门数量]
CheckChildren --> HasChildren{"存在子部门?"}
HasChildren --> |是| ErrorChildren[返回错误：存在下级部门]
HasChildren --> |否| CheckUsers[检查关联用户]
CheckUsers --> HasUsers{"存在关联用户?"}
HasUsers --> |是| ErrorUsers[返回错误：部门存在用户]
HasUsers --> |否| CheckPermission[检查删除权限]
CheckPermission --> DeleteDept[标记删除部门]
DeleteDept --> Success([删除成功])
ErrorChildren --> End([结束])
ErrorUsers --> End
Success --> End
```

**图表来源**
- [SysDeptServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysDeptServiceImpl.java#L154-L163)

## 错误处理机制

### 部门操作错误类型

| 错误类型 | HTTP状态码 | 错误消息 | 处理方式 |
|----------|------------|----------|----------|
| 名称重复 | 500 | "新增/修改部门'{deptName}'失败，部门名称已存在" | 提示用户修改名称 |
| 自引用 | 500 | "修改部门'{deptName}'失败，上级部门不能是自己" | 重新选择上级部门 |
| 停用含子部门 | 500 | "该部门包含未停用的子部门！" | 先停用子部门 |
| 存在下级部门 | 500 | "存在下级部门,不允许删除" | 先删除子部门 |
| 存在关联用户 | 500 | "部门存在用户,不允许删除" | 先移除关联用户 |
| 权限不足 | 500 | "没有权限访问部门数据！" | 联系管理员授权 |

**节来源**
- [SysDeptController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDeptController.java#L65-L70)
- [SysDeptController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDeptController.java#L108-L115)
- [SysDeptServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysDeptServiceImpl.java#L307-L327)

### 数据库约束检查

```mermaid
sequenceDiagram
participant Controller as 控制器
participant Service as 服务层
participant Mapper as 数据访问层
participant DB as 数据库
Controller->>Service : 删除部门请求
Service->>Mapper : selectDeptCount(deptId)
Mapper->>DB : 查询子部门数量
DB-->>Mapper : 返回数量
Mapper-->>Service : 返回结果
alt 存在子部门
Service-->>Controller : 返回错误：存在下级部门
else 不存在子部门
Service->>Mapper : checkDeptExistUser(deptId)
Mapper->>DB : 查询关联用户
DB-->>Mapper : 返回结果
Mapper-->>Service : 返回用户数量
alt 存在关联用户
Service-->>Controller : 返回错误：部门存在用户
else 无关联用户
Service->>Service : 检查数据权限
Service-->>Controller : 执行删除操作
end
end
```

**图表来源**
- [SysDeptServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysDeptServiceImpl.java#L144-L163)

## 最佳实践

### 1. 部门命名规范

- 使用清晰、简洁的部门名称
- 避免使用特殊字符和过长的名称
- 遵循统一的命名约定

### 2. 树形结构设计原则

- 合理控制部门层级深度
- 避免过深的树形结构
- 保持适当的部门数量分布

### 3. 数据权限配置

- 根据实际业务需求配置数据权限范围
- 定期审查和调整权限设置
- 确保权限配置的一致性和准确性

### 4. 性能优化建议

- 合理使用缓存机制
- 优化数据库索引
- 避免频繁的树形结构查询

### 5. 安全考虑

- 实施严格的权限控制
- 记录关键操作日志
- 定期进行安全审计

## 总结

RuoYi框架的部门管理模块提供了完整的企业级部门管理功能，具有以下特点：

1. **完整的CRUD功能**: 支持部门的创建、读取、更新、删除操作
2. **树形结构管理**: 通过祖级路径实现灵活的层级管理
3. **强大的数据权限控制**: 基于角色的数据权限过滤机制
4. **完善的依赖检查**: 删除前的完整性检查确保数据一致性
5. **RESTful API设计**: 符合REST架构风格的API接口
6. **事务安全保障**: 关键操作的事务处理保证数据一致性

该模块为企业管理系统提供了坚实的组织架构基础，支持复杂的部门管理和权限控制需求。通过合理的架构设计和完善的错误处理机制，确保了系统的稳定性和可靠性。