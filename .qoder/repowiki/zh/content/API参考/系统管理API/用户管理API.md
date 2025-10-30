# 用户管理API文档

<cite>
**本文档中引用的文件**
- [SysUserController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysUserController.java)
- [AjaxResult.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/AjaxResult.java)
- [TableDataInfo.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/page/TableDataInfo.java)
- [PageDomain.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/page/PageDomain.java)
- [SysUser.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/entity/SysUser.java)
- [BaseController.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/controller/BaseController.java)
- [DataScope.java](file://ruoyi-common/src/main/java/com/ruoyi/common/annotation/DataScope.java)
- [UserConstants.java](file://ruoyi-common/src/main/java/com/ruoyi/common/constant/UserConstants.java)
- [PermissionConstants.java](file://ruoyi-common/src/main/java/com/ruoyi/common/constant/PermissionConstants.java)
- [SysPasswordService.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/service/SysPasswordService.java)
- [ExcelUtil.java](file://ruoyi-common/src/main/java/com/ruoyi/common/utils/poi/ExcelUtil.java)
</cite>

## 目录
1. [简介](#简介)
2. [系统架构概览](#系统架构概览)
3. [核心数据结构](#核心数据结构)
4. [RESTful API端点](#restful-api端点)
5. [分页查询机制](#分页查询机制)
6. [权限控制机制](#权限控制机制)
7. [数据安全验证](#数据安全验证)
8. [API调用示例](#api调用示例)
9. [错误处理机制](#错误处理机制)
10. [前端集成指南](#前端集成指南)

## 简介

RuoYi框架的用户管理模块提供了完整的用户生命周期管理功能，包括用户增删改查、导入导出、密码重置、角色分配等核心业务功能。该模块采用Spring Boot + Apache Shiro的安全架构，通过RESTful API设计模式提供标准化的接口服务。

### 主要特性

- **完整的CRUD操作**：支持用户的创建、读取、更新、删除操作
- **批量数据处理**：提供Excel导入导出功能，支持批量用户管理
- **细粒度权限控制**：基于Apache Shiro的权限管理系统
- **数据权限隔离**：通过@DataScope注解实现数据访问范围控制
- **安全验证机制**：密码加密、重复提交防护、敏感操作验证
- **分页查询支持**：内置分页查询机制，支持复杂查询条件

## 系统架构概览

```mermaid
graph TB
subgraph "前端层"
A[用户界面] --> B[Bootstrap Table]
B --> C[AJAX请求]
end
subgraph "控制器层"
C --> D[SysUserController]
D --> E[权限验证]
D --> F[数据校验]
end
subgraph "服务层"
E --> G[ISysUserService]
F --> H[业务逻辑处理]
G --> I[数据访问层]
H --> I
end
subgraph "数据层"
I --> J[(MySQL数据库)]
I --> K[Redis缓存]
end
subgraph "安全层"
L[Apache Shiro] --> M[权限验证]
L --> N[密码加密]
L --> O[会话管理]
end
D --> L
G --> L
```

**图表来源**
- [SysUserController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysUserController.java#L1-L357)
- [BaseController.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/controller/BaseController.java#L1-L230)

## 核心数据结构

### 用户实体模型

用户实体包含完整的用户信息字段，支持多种数据类型和验证规则：

```mermaid
classDiagram
class SysUser {
+Long userId
+Long deptId
+String loginName
+String userName
+String email
+String phonenumber
+String sex
+String avatar
+String password
+String salt
+String status
+String delFlag
+String loginIp
+Date loginDate
+Date pwdUpdateDate
+SysDept dept
+SysRole[] roles
+Long[] roleIds
+Long[] postIds
+checkLoginNameUnique() boolean
+checkPhoneUnique() boolean
+checkEmailUnique() boolean
}
class BaseEntity {
+String createBy
+Date createTime
+String updateBy
+Date updateTime
+String remark
}
class SysDept {
+Long deptId
+Long parentId
+String deptName
+String leader
+String status
}
class SysRole {
+Long roleId
+String roleName
+String roleKey
+String status
}
SysUser --|> BaseEntity
SysUser --> SysDept : "belongs to"
SysUser --> SysRole : "has many"
```

**图表来源**
- [SysUser.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/entity/SysUser.java#L1-L353)

### 响应数据结构

系统采用统一的响应格式，支持多种状态类型：

```mermaid
classDiagram
class AjaxResult {
+Type SUCCESS
+Type WARN
+Type ERROR
+success() AjaxResult
+error() AjaxResult
+warn() AjaxResult
+put(key, value) AjaxResult
+isSuccess() boolean
+isError() boolean
+isWarn() boolean
}
class TableDataInfo {
+long total
+?[] rows
+int code
+String msg
}
class R {
+int SUCCESS
+int FAIL
+T data
+int code
+String msg
+ok() R~T~
+fail() R~T~
}
AjaxResult --|> HashMap
TableDataInfo --> List
R --> T : "generic type"
```

**图表来源**
- [AjaxResult.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/AjaxResult.java#L1-L228)
- [TableDataInfo.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/page/TableDataInfo.java#L1-L85)

**章节来源**
- [SysUser.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/entity/SysUser.java#L1-L353)
- [AjaxResult.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/AjaxResult.java#L1-L228)
- [TableDataInfo.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/page/TableDataInfo.java#L1-L85)

## RESTful API端点

### 用户查询接口

#### 1. 用户列表查询

**端点**: `POST /system/user/list`  
**权限**: `system:user:list`  
**描述**: 分页查询用户列表，支持多条件筛选

| 参数类型 | 参数名 | 类型 | 必填 | 描述 |
|---------|--------|------|------|------|
| Body | userId | Long | 否 | 用户ID |
| Body | deptId | Long | 否 | 部门ID |
| Body | loginName | String | 否 | 登录名称 |
| Body | userName | String | 否 | 用户名称 |
| Body | phonenumber | String | 否 | 手机号码 |
| Body | status | String | 否 | 账号状态 |
| Body | beginTime | String | 否 | 开始时间 |
| Body | endTime | String | 否 | 结束时间 |

**响应格式**:
```json
{
  "code": 0,
  "msg": "操作成功",
  "rows": [
    {
      "userId": 1,
      "deptId": 100,
      "loginName": "admin",
      "userName": "超级管理员",
      "email": "admin@example.com",
      "phonenumber": "13800000000",
      "sex": "0",
      "avatar": "",
      "status": "0",
      "loginIp": "127.0.0.1",
      "loginDate": "2024-01-01 10:00:00",
      "pwdUpdateDate": "2024-01-01 10:00:00",
      "createBy": "admin",
      "createTime": "2024-01-01 10:00:00",
      "remark": "系统管理员"
    }
  ],
  "total": 1
}
```

#### 2. 用户详情查询

**端点**: `GET /system/user/view/{userId}`  
**权限**: `system:user:list`  
**描述**: 查询指定用户的详细信息

**路径参数**:
- `userId`: 用户ID，必填

**响应格式**:
```json
{
  "code": 0,
  "msg": "操作成功",
  "data": {
    "user": {
      "userId": 1,
      "deptId": 100,
      "loginName": "admin",
      "userName": "超级管理员",
      "email": "admin@example.com",
      "phonenumber": "13800000000",
      "sex": "0",
      "avatar": "",
      "status": "0",
      "dept": {
        "deptId": 100,
        "deptName": "研发部"
      }
    },
    "roleGroup": "超级管理员,系统管理员",
    "postGroup": "管理员,技术员"
  }
}
```

### 用户管理接口

#### 3. 用户新增

**端点**: `POST /system/user/add`  
**权限**: `system:user:add`  
**描述**: 创建新用户，支持角色和岗位分配

**请求体**:
```json
{
  "deptId": 100,
  "loginName": "testuser",
  "userName": "测试用户",
  "email": "test@example.com",
  "phonenumber": "13900000000",
  "sex": "0",
  "password": "123456",
  "roleIds": [10],
  "postIds": [1]
}
```

**响应格式**:
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

#### 4. 用户编辑

**端点**: `POST /system/user/edit`  
**权限**: `system:user:edit`  
**描述**: 更新用户信息

**请求体**:
```json
{
  "userId": 1001,
  "deptId": 101,
  "loginName": "testuser",
  "userName": "测试用户",
  "email": "test@example.com",
  "phonenumber": "13900000000",
  "sex": "0",
  "roleIds": [10],
  "postIds": [1]
}
```

#### 5. 用户删除

**端点**: `POST /system/user/remove`  
**权限**: `system:user:remove`  
**描述**: 删除用户，支持批量删除

**请求参数**:
- `ids`: 用户ID列表，逗号分隔

**响应格式**:
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

#### 6. 用户状态变更

**端点**: `POST /system/user/changeStatus`  
**权限**: `system:user:edit`  
**描述**: 修改用户启用/禁用状态

**请求体**:
```json
{
  "userId": 1001,
  "status": "0"
}
```

### 密码管理接口

#### 7. 密码重置

**端点**: `POST /system/user/resetPwd`  
**权限**: `system:user:resetPwd`  
**描述**: 重置用户密码

**请求体**:
```json
{
  "userId": 1001,
  "password": "newpassword123"
}
```

**响应格式**:
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

### 角色授权接口

#### 8. 授权角色页面

**端点**: `GET /system/user/authRole/{userId}`  
**权限**: `system:user:edit`  
**描述**: 获取用户可授权的角色列表

**路径参数**:
- `userId`: 用户ID

#### 9. 授权角色保存

**端点**: `POST /system/user/authRole/insertAuthRole`  
**权限**: `system:user:edit`  
**描述**: 保存用户角色授权

**请求参数**:
- `userId`: 用户ID
- `roleIds`: 角色ID数组

**响应格式**:
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

### 数据导入导出接口

#### 10. 数据导出

**端点**: `POST /system/user/export`  
**权限**: `system:user:export`  
**描述**: 导出用户数据为Excel文件

**请求体**: 支持与列表查询相同的筛选条件

**响应格式**:
```json
{
  "code": 0,
  "msg": "用户数据.xlsx",
  "data": "用户数据.xlsx"
}
```

#### 11. 数据导入

**端点**: `POST /system/user/importData`  
**权限**: `system:user:import`  
**描述**: 从Excel文件导入用户数据

**请求参数**:
- `file`: Excel文件
- `updateSupport`: 是否支持更新现有用户

**响应格式**:
```json
{
  "code": 0,
  "msg": "导入完成，共导入10条记录"
}
```

#### 12. 导入模板下载

**端点**: `GET /system/user/importTemplate`  
**权限**: `system:user:view`  
**描述**: 下载用户导入模板

**响应格式**:
```json
{
  "code": 0,
  "msg": "用户数据.xlsx",
  "data": "用户数据.xlsx"
}
```

**章节来源**
- [SysUserController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysUserController.java#L1-L357)

## 分页查询机制

### 分页参数格式

系统使用`PageDomain`类来封装分页查询参数：

```mermaid
classDiagram
class PageDomain {
+Integer pageNum
+Integer pageSize
+String orderByColumn
+String isAsc
+Boolean reasonable
+getOrderBy() String
}
class TableSupport {
+buildPageRequest() PageDomain
}
class BaseController {
+startPage() void
+startOrderBy() void
+clearPage() void
+getDataTable(list) TableDataInfo
}
TableSupport --> PageDomain
BaseController --> PageDomain
```

**图表来源**
- [PageDomain.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/page/PageDomain.java#L1-L90)
- [BaseController.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/controller/BaseController.java#L1-L230)

### 分页查询流程

```mermaid
sequenceDiagram
participant Client as 客户端
participant Controller as 控制器
participant BaseService as 服务层
participant Mapper as 数据访问层
participant DB as 数据库
Client->>Controller : POST /system/user/list
Controller->>Controller : startPage()
Controller->>Controller : startOrderBy()
Controller->>BaseService : selectUserList(user)
BaseService->>Mapper : selectUserList(user)
Mapper->>DB : SELECT SQL with LIMIT
DB-->>Mapper : 分页数据
Mapper-->>BaseService : List<SysUser>
BaseService-->>Controller : List<SysUser>
Controller->>Controller : getDataTable(list)
Controller-->>Client : TableDataInfo
```

**图表来源**
- [BaseController.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/controller/BaseController.java#L50-L80)

### TableDataInfo响应格式

分页查询返回的标准响应格式：

| 字段名 | 类型 | 描述 |
|--------|------|------|
| code | Integer | 响应状态码，0表示成功 |
| msg | String | 响应消息 |
| rows | List<?> | 分页数据列表 |
| total | Long | 总记录数 |

**章节来源**
- [PageDomain.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/page/PageDomain.java#L1-L90)
- [TableDataInfo.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/page/TableDataInfo.java#L1-L85)
- [BaseController.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/controller/BaseController.java#L80-L100)

## 权限控制机制

### Shiro权限注解

系统使用Apache Shiro进行权限控制，主要注解包括：

```mermaid
classDiagram
class RequiresPermissions {
<<annotation>>
+String[] value
+Logical logical
}
class DataScope {
<<annotation>>
+String deptAlias
+String userAlias
+String permission
}
class SysUserController {
+@RequiresPermissions("system : user : view") user()
+@RequiresPermissions("system : user : list") list()
+@RequiresPermissions("system : user : add") addSave()
+@RequiresPermissions("system : user : edit") editSave()
+@RequiresPermissions("system : user : remove") remove()
+@RequiresPermissions("system : user : resetPwd") resetPwdSave()
}
SysUserController --> RequiresPermissions
SysUserController --> DataScope
```

**图表来源**
- [SysUserController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysUserController.java#L1-L357)

### 权限常量定义

系统定义了标准的权限常量：

| 权限类型 | 常量值 | 描述 |
|----------|--------|------|
| 新增权限 | `system:user:add` | 用户新增权限 |
| 编辑权限 | `system:user:edit` | 用户编辑权限 |
| 删除权限 | `system:user:remove` | 用户删除权限 |
| 查询权限 | `system:user:list` | 用户列表查询权限 |
| 查看权限 | `system:user:view` | 用户查看权限 |
| 导出权限 | `system:user:export` | 用户数据导出权限 |
| 导入权限 | `system:user:import` | 用户数据导入权限 |
| 重置密码权限 | `system:user:resetPwd` | 用户密码重置权限 |

### 数据权限控制

通过`@DataScope`注解实现数据访问范围控制：

```java
@DataScope(deptAlias = "d", userAlias = "u")
public List<SysUser> selectUserList(SysUser user) {
    // 自动生成数据权限SQL条件
}
```

**章节来源**
- [SysUserController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysUserController.java#L50-L357)
- [PermissionConstants.java](file://ruoyi-common/src/main/java/com/ruoyi/common/constant/PermissionConstants.java#L1-L28)
- [DataScope.java](file://ruoyi-common/src/main/java/com/ruoyi/common/annotation/DataScope.java#L1-L34)

## 数据安全验证

### 密码安全机制

系统采用MD5加盐加密方式保护用户密码：

```mermaid
flowchart TD
A[用户输入密码] --> B[生成随机盐值]
B --> C[MD5(用户名 + 密码 + 盐值)]
C --> D[存储加密后的密码]
E[用户登录] --> F[获取用户盐值]
F --> G[MD5(用户名 + 输入密码 + 盐值)]
G --> H{与数据库密码匹配?}
H --> |是| I[登录成功]
H --> |否| J[登录失败]
K[密码重置] --> L[生成新盐值]
L --> M[重新加密密码]
M --> N[更新数据库]
```

**图表来源**
- [SysPasswordService.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/service/SysPasswordService.java#L1-L84)

### 重复数据验证

系统提供多维度的重复数据验证：

| 验证类型 | 方法 | 验证内容 |
|----------|------|----------|
| 登录名验证 | `checkLoginNameUnique()` | 检查登录名是否唯一 |
| 手机号验证 | `checkPhoneUnique()` | 检查手机号是否唯一 |
| 邮箱验证 | `checkEmailUnique()` | 检查邮箱是否唯一 |

### 敏感操作验证

对于敏感操作，系统实施多重验证机制：

1. **当前用户验证**: 防止删除自己的账户
2. **权限验证**: 确保操作者具有相应权限
3. **数据范围验证**: 确保操作在允许的数据范围内
4. **重复提交防护**: 防止恶意重复操作

**章节来源**
- [SysPasswordService.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/service/SysPasswordService.java#L1-L84)
- [SysUserController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysUserController.java#L100-L150)

## API调用示例

### 用户新增示例

```javascript
// AJAX请求示例
$.ajax({
    url: '/system/user/add',
    type: 'POST',
    contentType: 'application/json',
    data: JSON.stringify({
        deptId: 100,
        loginName: 'newuser',
        userName: '新用户',
        email: 'newuser@example.com',
        phonenumber: '13800000000',
        sex: '0',
        password: '123456',
        roleIds: [10],
        postIds: [1]
    }),
    success: function(response) {
        if (response.code === 0) {
            alert('用户创建成功');
            // 刷新表格
            $('#userTable').bootstrapTable('refresh');
        } else {
            alert('创建失败: ' + response.msg);
        }
    }
});
```

### 用户列表查询示例

```javascript
// 分页查询示例
$('#userTable').bootstrapTable({
    url: '/system/user/list',
    method: 'post',
    queryParams: function(params) {
        return {
            pageNum: params.pageNumber,
            pageSize: params.pageSize,
            loginName: $('#searchLoginName').val(),
            status: $('#searchStatus').val()
        };
    },
    columns: [
        {checkbox: true},
        {field: 'userId', title: '用户ID'},
        {field: 'loginName', title: '登录名称'},
        {field: 'userName', title: '用户名称'},
        {field: 'dept.deptName', title: '部门'},
        {field: 'status', title: '状态', formatter: formatStatus},
        {field: 'createTime', title: '创建时间'}
    ]
});
```

### 数据导入示例

```javascript
// 文件上传导入
$('#importForm').submit(function(e) {
    e.preventDefault();
    
    var formData = new FormData();
    formData.append('file', $('#importFile')[0].files[0]);
    formData.append('updateSupport', $('#updateSupport').is(':checked'));
    
    $.ajax({
        url: '/system/user/importData',
        type: 'POST',
        data: formData,
        processData: false,
        contentType: false,
        success: function(response) {
            if (response.code === 0) {
                $.modal.alertSuccess(response.msg);
                $('#userTable').bootstrapTable('refresh');
            } else {
                $.modal.alertError(response.msg);
            }
        }
    });
});
```

### 密码重置示例

```javascript
// 密码重置对话框
function resetPassword(userId) {
    $.modal.confirm("确认要重置该用户密码吗？", function() {
        $.ajax({
            url: '/system/user/resetPwd',
            type: 'POST',
            data: {
                userId: userId,
                password: '123456' // 默认密码
            },
            success: function(response) {
                if (response.code === 0) {
                    $.modal.alertSuccess("密码重置成功");
                } else {
                    $.modal.alertError(response.msg);
                }
            }
        });
    });
}
```

## 错误处理机制

### 统一错误响应格式

系统采用统一的错误响应格式：

```json
{
  "code": 500,
  "msg": "操作失败: 用户不存在",
  "data": null
}
```

### 常见错误类型

| 错误代码 | 错误类型 | 描述 | 解决方案 |
|----------|----------|------|----------|
| 500 | 系统错误 | 服务器内部错误 | 检查日志，联系管理员 |
| 401 | 权限不足 | 用户没有操作权限 | 检查用户权限配置 |
| 403 | 访问禁止 | 请求被服务器拒绝 | 检查数据权限范围 |
| 404 | 资源不存在 | 请求的资源不存在 | 检查请求参数 |
| 1001 | 参数验证失败 | 请求参数不符合要求 | 检查参数格式和必填项 |

### 错误处理流程

```mermaid
flowchart TD
A[API请求] --> B{参数验证}
B --> |失败| C[返回参数错误]
B --> |成功| D{权限检查}
D --> |失败| E[返回权限错误]
D --> |成功| F{业务逻辑处理}
F --> |失败| G[返回业务错误]
F --> |成功| H[返回成功响应]
C --> I[记录错误日志]
E --> I
G --> I
I --> J[前端提示错误]
```

**章节来源**
- [AjaxResult.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/AjaxResult.java#L150-L228)

## 前端集成指南

### 权限控制集成

前端需要集成权限控制系统，确保只有具备相应权限的用户才能访问特定功能：

```javascript
// 权限检查示例
function checkPermission(permission) {
    return $.common.hasPermi(permission);
}

// 按钮权限控制
$(document).ready(function() {
    // 新增按钮权限控制
    if (!checkPermission('system:user:add')) {
        $('.btn-add').hide();
    }
    
    // 编辑按钮权限控制
    $('.btn-edit').click(function() {
        if (!checkPermission('system:user:edit')) {
            $.modal.alertWarning('您没有编辑权限');
            return false;
        }
        // 执行编辑操作
    });
});
```

### 数据权限控制

前端需要配合后端的数据权限控制，确保用户只能看到和操作自己有权限的数据：

```javascript
// 数据权限范围控制
function getUserDataScope() {
    // 获取当前用户的数据权限范围
    // 可能是全部数据、本部门数据、本部门及子部门数据等
    return 'self'; // self/dept/parent/all
}

// 根据权限范围调整查询条件
function adjustQueryParams(params) {
    var dataScope = getUserDataScope();
    
    if (dataScope === 'self') {
        // 只查询自己创建的数据
        params.createBy = getCurrentUserName();
    } else if (dataScope === 'dept') {
        // 只查询本部门数据
        params.deptId = getCurrentDeptId();
    }
    
    return params;
}
```

### API调用最佳实践

```javascript
// 统一的API调用封装
var userApi = {
    // 用户列表
    list: function(params, successCallback, errorCallback) {
        $.ajax({
            url: '/system/user/list',
            type: 'POST',
            data: JSON.stringify(params),
            contentType: 'application/json',
            success: function(response) {
                if (response.code === 0) {
                    successCallback(response.rows, response.total);
                } else {
                    errorCallback(response.msg);
                }
            },
            error: function(xhr, status, error) {
                errorCallback('网络错误，请稍后重试');
            }
        });
    },
    
    // 用户新增
    add: function(user, successCallback, errorCallback) {
        $.ajax({
            url: '/system/user/add',
            type: 'POST',
            data: JSON.stringify(user),
            contentType: 'application/json',
            success: function(response) {
                if (response.code === 0) {
                    successCallback();
                } else {
                    errorCallback(response.msg);
                }
            }
        });
    },
    
    // 用户删除
    remove: function(ids, successCallback, errorCallback) {
        $.ajax({
            url: '/system/user/remove',
            type: 'POST',
            data: { ids: ids },
            success: function(response) {
                if (response.code === 0) {
                    successCallback();
                } else {
                    errorCallback(response.msg);
                }
            }
        });
    }
};

// 使用示例
userApi.list(
    { pageNum: 1, pageSize: 10, loginName: 'admin' },
    function(users, total) {
        console.log('用户列表:', users);
        console.log('总记录数:', total);
    },
    function(error) {
        console.error('获取用户列表失败:', error);
    }
);
```

### 前端权限组件

建议开发通用的权限控制组件：

```javascript
// 权限指令示例（Vue.js风格）
Vue.directive('permission', {
    inserted: function(el, binding, vnode) {
        var permission = binding.value;
        if (!$.common.hasPermi(permission)) {
            el.parentNode && el.parentNode.removeChild(el);
        }
    }
});

// 使用示例
<button v-permission="'system:user:add'">新增用户</button>
```

### 数据表格集成

```javascript
// Bootstrap Table集成示例
$('#userTable').bootstrapTable({
    toolbar: '#toolbar',
    search: true,
    showExport: true,
    exportTypes: ['excel'],
    exportOptions: {
        fileName: '用户数据_' + $.common.getDate(),
        worksheetName: '用户数据'
    },
    columns: [
        {
            checkbox: true,
            visible: checkPermission('system:user:remove')
        },
        {
            field: 'loginName',
            title: '登录名称',
            sortable: true
        },
        {
            field: 'userName',
            title: '用户名称',
            sortable: true
        },
        {
            field: 'dept.deptName',
            title: '部门',
            visible: checkPermission('system:user:view')
        },
        {
            field: 'status',
            title: '状态',
            formatter: function(value) {
                return value === '0' ? '<span class="label label-success">正常</span>' : '<span class="label label-danger">停用</span>';
            },
            visible: checkPermission('system:user:list')
        },
        {
            field: 'createTime',
            title: '创建时间',
            sortable: true,
            visible: checkPermission('system:user:list')
        },
        {
            title: '操作',
            width: '15%',
            formatter: function(value, row) {
                var actions = [];
                
                if (checkPermission('system:user:view')) {
                    actions.push('<a class="btn btn-info btn-xs" href="javascript:;" onclick="viewUser(' + row.userId + ')"><i class="fa fa-eye"></i> 查看</a>');
                }
                
                if (checkPermission('system:user:edit')) {
                    actions.push('<a class="btn btn-primary btn-xs" href="javascript:;" onclick="editUser(' + row.userId + ')"><i class="fa fa-edit"></i> 编辑</a>');
                }
                
                if (checkPermission('system:user:remove')) {
                    actions.push('<a class="btn btn-danger btn-xs" href="javascript:;" onclick="removeUser(' + row.userId + ')"><i class="fa fa-trash"></i> 删除</a>');
                }
                
                return actions.join(' ');
            },
            visible: checkPermission('system:user:view') || checkPermission('system:user:edit') || checkPermission('system:user:remove')
        }
    ]
});
```

## 总结

RuoYi框架的用户管理API提供了完整的企业级用户管理解决方案，具有以下特点：

1. **完整的CRUD功能**：支持用户的全生命周期管理
2. **灵活的权限控制**：基于Apache Shiro的细粒度权限管理
3. **强大的数据安全**：密码加密、重复数据验证、敏感操作保护
4. **便捷的数据处理**：Excel导入导出、批量操作支持
5. **标准化的API设计**：RESTful风格，统一的响应格式
6. **完善的前端集成**：提供完整的前端集成指南和最佳实践

通过合理使用这些API和遵循最佳实践，可以快速构建安全、高效的企业级用户管理系统。