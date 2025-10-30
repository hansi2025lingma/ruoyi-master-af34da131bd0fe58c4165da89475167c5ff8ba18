# 角色权限API文档

<cite>
**本文档中引用的文件**
- [SysRoleController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysRoleController.java)
- [SysRole.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/entity/SysRole.java)
- [ISysRoleService.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/ISysRoleService.java)
- [SysRoleServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysRoleServiceImpl.java)
- [SysRoleMenu.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysRoleMenu.java)
- [SysUserRole.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysUserRole.java)
- [SysRoleDept.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysRoleDept.java)
- [AuthorizationUtils.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/util/AuthorizationUtils.java)
- [DataScopeAspect.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/aspectj/DataScopeAspect.java)
</cite>

## 目录
1. [简介](#简介)
2. [项目架构](#项目架构)
3. [核心组件](#核心组件)
4. [API端点详解](#api端点详解)
5. [权限控制机制](#权限控制机制)
6. [数据权限配置](#数据权限配置)
7. [用户授权管理](#用户授权管理)
8. [依赖检查机制](#依赖检查机制)
9. [缓存管理](#缓存管理)
10. [请求示例](#请求示例)
11. [故障排除](#故障排除)

## 简介

RuoYi框架的角色权限管理系统提供了完整的RBAC（基于角色的访问控制）功能，支持角色的增删改查、权限分配、数据权限配置和用户授权等核心功能。系统采用Apache Shiro作为安全框架，实现了细粒度的权限控制和高效的数据权限管理。

## 项目架构

```mermaid
graph TB
subgraph "表现层"
Controller[SysRoleController<br/>角色控制器]
end
subgraph "业务层"
IService[ISysRoleService<br/>角色服务接口]
Service[SysRoleServiceImpl<br/>角色服务实现]
end
subgraph "数据层"
Mapper[SysRoleMapper<br/>角色映射器]
MenuMapper[SysRoleMenuMapper<br/>角色菜单映射器]
UserMapper[SysUserRoleMapper<br/>用户角色映射器]
DeptMapper[SysRoleDeptMapper<br/>角色部门映射器]
end
subgraph "实体层"
Entity[SysRole<br/>角色实体]
MenuRel[SysRoleMenu<br/>角色菜单关系]
UserRel[SysUserRole<br/>用户角色关系]
DeptRel[SysRoleDept<br/>角色部门关系]
end
Controller --> IService
IService --> Service
Service --> Mapper
Service --> MenuMapper
Service --> UserMapper
Service --> DeptMapper
Mapper --> Entity
MenuMapper --> MenuRel
UserMapper --> UserRel
DeptMapper --> DeptRel
```

**图表来源**
- [SysRoleController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysRoleController.java#L1-L50)
- [ISysRoleService.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/ISysRoleService.java#L1-L30)
- [SysRoleServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysRoleServiceImpl.java#L1-L50)

## 核心组件

### 角色实体类（SysRole）

角色实体类包含了角色的基本属性和扩展字段：

| 属性 | 类型 | 描述 | 必填 |
|------|------|------|------|
| roleId | Long | 角色ID | 是 |
| roleName | String | 角色名称 | 是 |
| roleKey | String | 角色权限字符 | 是 |
| roleSort | String | 角色排序 | 是 |
| dataScope | String | 数据范围（1-5） | 否 |
| status | String | 角色状态（0正常 1停用） | 是 |
| delFlag | String | 删除标志 | 是 |
| menuIds | Long[] | 菜单组 | 否 |
| deptIds | Long[] | 部门组 | 否 |
| permissions | Set<String> | 角色菜单权限 | 否 |

### 关联关系模型

```mermaid
erDiagram
SYS_ROLE {
bigint role_id PK
varchar role_name
varchar role_key
varchar role_sort
varchar data_scope
varchar status
varchar del_flag
datetime create_time
varchar create_by
datetime update_time
varchar update_by
text remark
}
SYS_ROLE_MENU {
bigint role_id FK
bigint menu_id FK
}
SYS_USER_ROLE {
bigint user_id FK
bigint role_id FK
}
SYS_ROLE_DEPT {
bigint role_id FK
bigint dept_id FK
}
SYS_MENU {
bigint menu_id PK
varchar menu_name
bigint parent_id
int order_num
varchar path
varchar component
varchar perms
char is_frame
char is_cache
char menu_type
char visible
char status
}
SYS_USER {
bigint user_id PK
varchar user_name
varchar nick_name
varchar email
varchar phonenumber
char sex
varchar avatar
varchar password
varchar status
datetime create_time
}
SYS_DEPT {
bigint dept_id PK
bigint parent_id
varchar dept_name
int order_num
varchar leader
varchar phone
varchar email
char status
}
SYS_ROLE ||--o{ SYS_ROLE_MENU : "角色菜单关联"
SYS_ROLE ||--o{ SYS_USER_ROLE : "角色用户关联"
SYS_ROLE ||--o{ SYS_ROLE_DEPT : "角色部门关联"
SYS_MENU ||--o{ SYS_ROLE_MENU : "菜单角色关联"
SYS_USER ||--o{ SYS_USER_ROLE : "用户角色关联"
SYS_DEPT ||--o{ SYS_ROLE_DEPT : "部门角色关联"
```

**图表来源**
- [SysRole.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/entity/SysRole.java#L15-L80)
- [SysRoleMenu.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysRoleMenu.java#L10-L25)
- [SysUserRole.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysUserRole.java#L10-L25)
- [SysRoleDept.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysRoleDept.java#L10-L25)

**章节来源**
- [SysRole.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/entity/SysRole.java#L1-L212)
- [SysRoleMenu.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysRoleMenu.java#L1-L47)
- [SysUserRole.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysUserRole.java#L1-L47)
- [SysRoleDept.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysRoleDept.java#L1-L47)

## API端点详解

### 角色管理API

#### 1. 角色列表查询

**端点**: `GET /system/role/list`  
**权限**: `system:role:list`  
**描述**: 分页查询角色列表

**请求参数**:
```json
{
  "roleName": "字符串",      // 角色名称（可选）
  "roleKey": "字符串",       // 角色权限字符（可选）
  "status": "字符串",        // 角色状态（可选）
  "beginTime": "日期",       // 创建时间起始（可选）
  "endTime": "日期"          // 创建时间结束（可选）
}
```

**响应体**:
```json
{
  "code": 200,
  "msg": "成功",
  "rows": [
    {
      "roleId": 1,
      "roleName": "超级管理员",
      "roleKey": "admin",
      "roleSort": "0",
      "dataScope": "1",
      "status": "0",
      "createBy": "admin",
      "createTime": "2023-01-01 00:00:00",
      "updateBy": "admin",
      "updateTime": "2023-01-01 00:00:00",
      "remark": "超级管理员"
    }
  ],
  "total": 1
}
```

#### 2. 角色新增

**端点**: `POST /system/role/add`  
**权限**: `system:role:add`  
**描述**: 新增角色信息

**请求体**:
```json
{
  "roleName": "测试角色",
  "roleKey": "test:role",
  "roleSort": "1",
  "dataScope": "1",
  "status": "0",
  "remark": "测试角色描述",
  "menuIds": [1, 2, 3],
  "deptIds": [100, 101]
}
```

**响应体**:
```json
{
  "code": 200,
  "msg": "操作成功"
}
```

#### 3. 角色修改

**端点**: `POST /system/role/edit`  
**权限**: `system:role:edit`  
**描述**: 修改角色信息

**请求体**:
```json
{
  "roleId": 1,
  "roleName": "修改后的角色",
  "roleKey": "test:role:edit",
  "roleSort": "1",
  "dataScope": "1",
  "status": "0",
  "remark": "修改后的描述",
  "menuIds": [1, 2, 3],
  "deptIds": [100, 101]
}
```

#### 4. 角色删除

**端点**: `POST /system/role/remove`  
**权限**: `system:role:remove`  
**描述**: 删除角色（支持批量）

**请求参数**:
```
ids: "1,2,3"  // 角色ID逗号分隔
```

**响应体**:
```json
{
  "code": 200,
  "msg": "删除成功"
}
```

#### 5. 角色状态修改

**端点**: `POST /system/role/changeStatus`  
**权限**: `system:role:edit`  
**描述**: 修改角色状态

**请求体**:
```json
{
  "roleId": 1,
  "status": "1"  // 0正常 1停用
}
```

### 角色权限配置API

#### 6. 角色分配数据权限

**端点**: `GET /system/role/authDataScope/{roleId}`  
**权限**: `system:role:edit`  
**描述**: 进入数据权限配置页面

**路径参数**:
```
roleId: 1  // 角色ID
```

#### 7. 保存数据权限配置

**端点**: `POST /system/role/authDataScope`  
**权限**: `system:role:edit`  
**描述**: 保存角色数据权限配置

**请求体**:
```json
{
  "roleId": 1,
  "roleName": "测试角色",
  "roleKey": "test:role",
  "dataScope": "2",  // 数据范围：2自定义
  "deptIds": [100, 101, 102]  // 部门ID数组
}
```

### 用户授权管理API

#### 8. 分配用户页面

**端点**: `GET /system/role/authUser/{roleId}`  
**权限**: `system:role:edit`  
**描述**: 进入用户授权页面

**路径参数**:
```
roleId: 1  // 角色ID
```

#### 9. 已分配用户列表

**端点**: `POST /system/role/authUser/allocatedList`  
**权限**: `system:role:list`  
**描述**: 查询已分配用户列表

**请求参数**:
```json
{
  "userName": "字符串",      // 用户名（可选）
  "phonenumber": "字符串",   // 手机号（可选）
  "status": "字符串",        // 用户状态（可选）
  "beginTime": "日期",       // 创建时间起始（可选）
  "endTime": "日期"          // 创建时间结束（可选）
}
```

#### 10. 取消用户授权

**端点**: `POST /system/role/authUser/cancel`  
**权限**: `system:role:edit`  
**描述**: 取消单个用户的角色授权

**请求体**:
```json
{
  "userId": 1,
  "roleId": 1
}
```

#### 11. 批量取消授权

**端点**: `POST /system/role/authUser/cancelAll`  
**权限**: `system:role:edit`  
**描述**: 批量取消用户角色授权

**请求参数**:
```
roleId: 1
userIds: "2,3,4"  // 用户ID逗号分隔
```

#### 12. 选择用户授权

**端点**: `POST /system/role/authUser/selectAll`  
**权限**: `system:role:edit`  
**描述**: 批量选择用户进行角色授权

**请求参数**:
```
roleId: 1
userIds: "2,3,4"  // 用户ID逗号分隔
```

### 数据权限配置API

#### 13. 加载部门树数据

**端点**: `GET /system/role/deptTreeData`  
**权限**: `system:role:edit`  
**描述**: 加载角色部门权限树

**请求参数**:
```json
{
  "roleId": 1  // 角色ID
}
```

**响应体**:
```json
[
  {
    "id": 100,
    "pId": 0,
    "name": "总公司",
    "checked": true
  }
]
```

**章节来源**
- [SysRoleController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysRoleController.java#L50-L325)

## 权限控制机制

### Shiro权限标识

系统使用以下权限标识进行细粒度控制：

| 权限标识 | 描述 | 对应操作 |
|----------|------|----------|
| `system:role:view` | 角色管理查看权限 | 访问角色管理页面 |
| `system:role:list` | 角色列表查询权限 | 查询角色列表 |
| `system:role:add` | 角色新增权限 | 创建新角色 |
| `system:role:edit` | 角色修改权限 | 编辑角色信息 |
| `system:role:remove` | 角色删除权限 | 删除角色 |
| `system:role:export` | 角色导出权限 | 导出角色数据 |

### 权限验证流程

```mermaid
sequenceDiagram
participant Client as 客户端
participant Controller as 控制器
participant Shiro as Shiro框架
participant Service as 业务服务
participant Cache as 权限缓存
Client->>Controller : 发送API请求
Controller->>Shiro : 权限校验
Shiro->>Shiro : 检查用户权限
alt 权限验证通过
Shiro->>Service : 调用业务方法
Service->>Service : 执行业务逻辑
Service->>Cache : 更新权限缓存
Cache-->>Service : 缓存更新完成
Service-->>Controller : 返回执行结果
Controller-->>Client : 返回响应
else 权限验证失败
Shiro-->>Controller : 抛出权限异常
Controller-->>Client : 返回403错误
end
```

**图表来源**
- [SysRoleController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysRoleController.java#L40-L50)
- [AuthorizationUtils.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/util/AuthorizationUtils.java#L15-L25)

### 权限检查机制

系统在多个层面实施权限检查：

1. **控制器级别**: 使用`@RequiresPermissions`注解
2. **服务级别**: 在业务方法中进行权限验证
3. **数据级别**: 通过数据权限过滤器限制数据访问

**章节来源**
- [SysRoleController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysRoleController.java#L40-L325)
- [AuthorizationUtils.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/util/AuthorizationUtils.java#L1-L31)

## 数据权限配置

### 数据范围类型

系统支持五种数据范围配置：

| 数据范围值 | 名称 | 描述 |
|------------|------|------|
| 1 | 全部数据权限 | 可以查看所有数据 |
| 2 | 自定义数据权限 | 可以查看指定部门的数据 |
| 3 | 本部门数据权限 | 只能查看本部门及其子部门数据 |
| 4 | 本部门及以下数据权限 | 只能查看本部门及下级部门数据 |
| 5 | 仅本人数据权限 | 只能查看自己创建的数据 |

### 数据权限过滤机制

```mermaid
flowchart TD
Start([开始查询]) --> CheckAdmin{是否超级管理员?}
CheckAdmin --> |是| ReturnAll[返回全部数据]
CheckAdmin --> |否| GetUserData[获取用户数据]
GetUserData --> GetDataScope[获取数据范围]
GetDataScope --> CheckScope{检查数据范围类型}
CheckScope --> |1| ReturnAll
CheckScope --> |2| CustomDept[自定义部门权限]
CheckScope --> |3| SelfDept[本部门权限]
CheckScope --> |4| ChildDept[本部门及以下权限]
CheckScope --> |5| SelfOnly[仅本人数据]
CustomDept --> BuildSQL[构建SQL条件]
SelfDept --> BuildSQL
ChildDept --> BuildSQL
SelfOnly --> BuildSQL
BuildSQL --> AddToQuery[添加到查询条件]
AddToQuery --> ExecuteQuery[执行查询]
ExecuteQuery --> ReturnResult[返回结果]
ReturnAll --> ReturnResult
ReturnResult --> End([结束])
```

**图表来源**
- [DataScopeAspect.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/aspectj/DataScopeAspect.java#L57-L181)

### 数据权限配置流程

1. **配置入口**: 通过`/system/role/authDataScope/{roleId}`进入配置页面
2. **选择范围**: 在界面上选择数据范围类型
3. **配置部门**: 当选择"自定义数据权限"时，可以勾选具体的部门
4. **保存配置**: 提交后更新角色的部门权限配置

**章节来源**
- [SysRoleController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysRoleController.java#L145-L179)
- [DataScopeAspect.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/aspectj/DataScopeAspect.java#L1-L181)

## 用户授权管理

### 用户授权流程

```mermaid
sequenceDiagram
participant Admin as 管理员
participant UI as 授权界面
participant Controller as 控制器
participant Service as 服务层
participant DB as 数据库
Admin->>UI : 进入角色授权页面
UI->>Controller : 加载角色信息
Controller->>Service : 查询角色详情
Service->>DB : 查询角色数据
DB-->>Service : 返回角色信息
Service-->>Controller : 返回角色对象
Controller-->>UI : 返回角色数据
UI-->>Admin : 显示角色信息
Admin->>UI : 选择用户进行授权
UI->>Controller : 提交授权请求
Controller->>Service : 执行授权操作
Service->>DB : 插入用户角色关联
DB-->>Service : 返回操作结果
Service-->>Controller : 返回授权结果
Controller-->>UI : 返回操作状态
UI-->>Admin : 显示授权结果
```

**图表来源**
- [SysRoleController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysRoleController.java#L200-L325)
- [SysRoleServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysRoleServiceImpl.java#L370-L418)

### 授权操作类型

1. **单个授权**: 为单个用户分配角色
2. **批量授权**: 为多个用户同时分配角色
3. **单个取消**: 取消单个用户的角色授权
4. **批量取消**: 取消多个用户的角色授权

### 授权数据结构

用户角色关联表包含以下字段：
- `userId`: 用户ID
- `roleId`: 角色ID

**章节来源**
- [SysRoleController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysRoleController.java#L200-L325)
- [SysUserRole.java](file://ruoyi-system/src/main/java/com/ruoyi/system/domain/SysUserRole.java#L1-L47)

## 依赖检查机制

### 角色删除前检查

系统在删除角色前会进行严格的依赖检查，确保不会破坏系统的完整性。

```mermaid
flowchart TD
Start([开始删除角色]) --> ValidateRole[验证角色权限]
ValidateRole --> CheckSuperAdmin{是否超级管理员角色?}
CheckSuperAdmin --> |是| ThrowException[抛出异常：不允许操作超级管理员角色]
CheckSuperAdmin --> |否| CheckDataScope[检查数据权限]
CheckDataScope --> CountUsers[统计角色使用数量]
CountUsers --> HasUsers{是否有用户使用该角色?}
HasUsers --> |是| ThrowException
HasUsers --> |否| DeleteRelations[删除角色关联关系]
DeleteRelations --> DeleteRole[删除角色记录]
DeleteRole --> Success[删除成功]
ThrowException --> End([结束])
Success --> End
```

**图表来源**
- [SysRoleServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysRoleServiceImpl.java#L150-L170)

### 检查机制说明

1. **超级管理员保护**: 不允许删除或修改超级管理员角色
2. **用户依赖检查**: 检查角色是否已被任何用户使用
3. **权限范围验证**: 确保当前用户有权限操作目标角色

### 检查方法实现

系统提供了以下检查方法：

| 方法 | 功能 | 参数 |
|------|------|------|
| `checkRoleAllowed` | 检查角色是否允许操作 | SysRole对象 |
| `checkRoleDataScope` | 检查角色数据权限 | 角色ID数组 |
| `countUserRoleByRoleId` | 统计角色使用数量 | 角色ID |

**章节来源**
- [SysRoleServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysRoleServiceImpl.java#L310-L330)
- [SysRoleServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysRoleServiceImpl.java#L340-L350)

## 缓存管理

### 权限缓存清除机制

系统在角色信息发生变化时会自动清除相关的权限缓存，确保权限信息的一致性。

```mermaid
sequenceDiagram
participant User as 用户
participant Controller as 控制器
participant Service as 服务层
participant Cache as 权限缓存
participant Shiro as Shiro框架
User->>Controller : 修改角色信息
Controller->>Service : 调用更新方法
Service->>Service : 执行业务逻辑
Service->>Cache : clearAllCachedAuthorizationInfo()
Cache->>Shiro : 清除所有授权信息缓存
Shiro-->>Cache : 缓存清除完成
Cache-->>Service : 缓存清理确认
Service-->>Controller : 返回操作结果
Controller-->>User : 返回成功响应
Note over User,Shiro : 下次权限检查时重新加载最新权限信息
```

**图表来源**
- [SysRoleController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysRoleController.java#L100-L110)
- [AuthorizationUtils.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/util/AuthorizationUtils.java#L15-L25)

### 触发时机

权限缓存清除会在以下场景触发：

1. **角色新增**: 添加新角色后清除缓存
2. **角色修改**: 修改角色信息后清除缓存
3. **角色删除**: 删除角色后清除缓存
4. **权限变更**: 修改角色权限后清除缓存

### 缓存清除方法

系统提供了统一的缓存清除工具类：

```java
// 清除所有用户授权信息缓存
AuthorizationUtils.clearAllCachedAuthorizationInfo();

// 获取自定义Realm
UserRealm userRealm = AuthorizationUtils.getUserRealm();
```

**章节来源**
- [SysRoleController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysRoleController.java#L100-L110)
- [AuthorizationUtils.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/util/AuthorizationUtils.java#L1-L31)

## 请求示例

### 创建角色示例

**请求**:
```
POST /system/role/add
Content-Type: application/json
Authorization: Bearer {token}

{
  "roleName": "测试角色",
  "roleKey": "test:role",
  "roleSort": "1",
  "dataScope": "1",
  "status": "0",
  "remark": "这是一个测试角色",
  "menuIds": [1, 2, 3, 4, 5],
  "deptIds": [100, 101]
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

### 修改角色权限配置示例

**请求**:
```
POST /system/role/authDataScope
Content-Type: application/json
Authorization: Bearer {token}

{
  "roleId": 2,
  "roleName": "普通用户",
  "roleKey": "common:user",
  "dataScope": "2",
  "deptIds": [100, 101, 102, 103]
}
```

### 批量用户授权示例

**请求**:
```
POST /system/role/authUser/selectAll
Content-Type: application/x-www-form-urlencoded
Authorization: Bearer {token}

roleId=2&userIds=10,11,12,13
```

### 删除角色示例

**请求**:
```
POST /system/role/remove
Content-Type: application/x-www-form-urlencoded
Authorization: Bearer {token}

ids=3,4,5
```

## 故障排除

### 常见问题及解决方案

#### 1. 角色删除失败

**问题**: 删除角色时报错"已分配,不能删除"

**原因**: 角色已被用户使用

**解决方案**: 
- 先取消用户对该角色的授权
- 或者为用户分配其他角色后再删除

#### 2. 权限验证失败

**问题**: 访问角色管理页面提示无权限

**原因**: 用户缺少相应的角色管理权限

**解决方案**:
- 检查用户角色权限配置
- 确保角色具有`system:role:*`权限

#### 3. 数据权限不生效

**问题**: 设置了数据权限但查询结果不符合预期

**原因**: 数据权限过滤器未正确配置或缓存未清除

**解决方案**:
- 清除权限缓存
- 检查数据权限配置是否正确
- 验证用户所属部门是否在权限范围内

#### 4. 权限缓存不一致

**问题**: 修改角色权限后权限仍然无效

**原因**: 权限缓存未及时更新

**解决方案**:
- 手动清除权限缓存
- 等待缓存自动过期
- 重新登录系统

### 调试建议

1. **启用日志**: 开启Shiro和数据权限相关日志
2. **检查缓存**: 使用Redis监控工具检查权限缓存状态
3. **验证权限**: 使用权限检查工具验证用户权限
4. **测试数据**: 在测试环境中验证权限配置

**章节来源**
- [SysRoleServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysRoleServiceImpl.java#L150-L170)
- [AuthorizationUtils.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/util/AuthorizationUtils.java#L15-L25)