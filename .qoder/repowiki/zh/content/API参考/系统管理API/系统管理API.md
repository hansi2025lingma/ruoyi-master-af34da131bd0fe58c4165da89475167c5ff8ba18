# 系统管理API

<cite>
**本文档引用文件**   
- [SysUserController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysUserController.java)
- [SysRoleController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysRoleController.java)
- [SysMenuController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysMenuController.java)
- [SysDeptController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDeptController.java)
- [SysPostController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysPostController.java)
- [SysDictTypeController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDictTypeController.java)
- [SysDictDataController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDictDataController.java)
- [SysConfigController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysConfigController.java)
- [SysNoticeController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysNoticeController.java)
- [AjaxResult.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/AjaxResult.java)
- [PageDomain.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/page/PageDomain.java)
- [TableDataInfo.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/page/TableDataInfo.java)
- [BaseController.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/controller/BaseController.java)
- [PermissionConstants.java](file://ruoyi-common/src/main/java/com/ruoyi/common/constant/PermissionConstants.java)
</cite>

## 目录
1. [简介](#简介)
2. [通用数据结构](#通用数据结构)
3. [用户管理接口](#用户管理接口)
4. [角色管理接口](#角色管理接口)
5. [菜单管理接口](#菜单管理接口)
6. [部门管理接口](#部门管理接口)
7. [岗位管理接口](#岗位管理接口)
8. [字典管理接口](#字典管理接口)
9. [参数配置接口](#参数配置接口)
10. [通知公告接口](#通知公告接口)
11. [权限控制机制](#权限控制机制)
12. [前端集成方案](#前端集成方案)

## 简介
本API文档详细描述了RuoYi系统管理模块的RESTful接口，涵盖用户、角色、菜单、部门、岗位、字典、参数配置和通知公告等核心功能。所有接口均基于Shiro权限框架进行安全控制，使用AjaxResult封装响应数据，并通过TableDataInfo支持分页查询。文档详细说明了各接口的HTTP方法、URL路径、请求参数、认证要求、请求/响应体结构以及安全验证机制。

## 通用数据结构

### 响应封装结构
所有API响应均封装在AjaxResult对象中，包含状态码、消息和数据。

```mermaid
classDiagram
class AjaxResult {
+static final String CODE_TAG = "code"
+static final String MSG_TAG = "msg"
+static final String DATA_TAG = "data"
+enum Type { SUCCESS, WARN, ERROR }
+AjaxResult()
+AjaxResult(Type type, String msg)
+AjaxResult(Type type, String msg, Object data)
+static AjaxResult success()
+static AjaxResult success(String msg)
+static AjaxResult success(String msg, Object data)
+static AjaxResult warn(String msg)
+static AjaxResult error()
+static AjaxResult error(String msg)
+boolean isSuccess()
+boolean isWarn()
+boolean isError()
+AjaxResult put(String key, Object value)
}
```

**Diagram sources**
- [AjaxResult.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/AjaxResult.java)

### 分页请求参数
分页查询接口使用PageDomain对象接收分页参数。

```mermaid
classDiagram
class PageDomain {
-Integer pageNum
-Integer pageSize
-String orderByColumn
-String isAsc = "asc"
-Boolean reasonable = true
+String getOrderBy()
+Integer getPageNum()
+void setPageNum(Integer pageNum)
+Integer getPageSize()
+void setPageSize(Integer pageSize)
+String getOrderByColumn()
+void setOrderByColumn(String orderByColumn)
+String getIsAsc()
+void setIsAsc(String isAsc)
+Boolean getReasonable()
+void setReasonable(Boolean reasonable)
}
```

**Diagram sources**
- [PageDomain.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/page/PageDomain.java)

### 分页响应结构
分页查询接口返回TableDataInfo对象，包含总记录数和数据列表。

```mermaid
classDiagram
class TableDataInfo {
-long total
-List<?> rows
-int code
-String msg
+TableDataInfo()
+TableDataInfo(List<?> list, long total)
+long getTotal()
+void setTotal(long total)
+List<?> getRows()
+void setRows(List<?> rows)
+int getCode()
+void setCode(int code)
+String getMsg()
+void setMsg(String msg)
}
```

**Diagram sources**
- [TableDataInfo.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/page/TableDataInfo.java)

**Section sources**
- [TableDataInfo.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/page/TableDataInfo.java)
- [BaseController.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/controller/BaseController.java)

## 用户管理接口

### 获取用户列表
获取用户分页列表。

**HTTP方法**: POST  
**URL路径**: `/system/user/list`  
**认证头**: 需要Token认证  
**权限要求**: `system:user:list`  
**请求参数**:
- **Body**: SysUser对象，包含查询条件

**请求体结构**:
```json
{
  "userName": "string",
  "status": "string",
  "phonenumber": "string",
  "params": {
    "beginTime": "string",
    "endTime": "string"
  }
}
```

**响应体结构**:
```json
{
  "code": 0,
  "msg": "string",
  "total": 0,
  "rows": [
    {
      "userId": 0,
      "deptId": 0,
      "userName": "string",
      "nickName": "string",
      "email": "string",
      "phonenumber": "string",
      "sex": "string",
      "avatar": "string",
      "status": "string",
      "loginIp": "string",
      "loginDate": "2023-01-01T00:00:00",
      "createBy": "string",
      "createTime": "2023-01-01T00:00:00",
      "updateBy": "string",
      "updateTime": "2023-01-01T00:00:00",
      "remark": "string",
      "dept": {
        "deptId": 0,
        "deptName": "string"
      },
      "roles": [
        {
          "roleId": 0,
          "roleName": "string"
        }
      ],
      "roleIds": [0],
      "postIds": [0]
    }
  ]
}
```

**Section sources**
- [SysUserController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysUserController.java#L55-L65)

### 新增用户
创建新用户。

**HTTP方法**: POST  
**URL路径**: `/system/user/add`  
**认证头**: 需要Token认证  
**权限要求**: `system:user:add`  
**请求参数**:
- **Body**: SysUser对象

**请求体结构**:
```json
{
  "deptId": 0,
  "userName": "string",
  "nickName": "string",
  "password": "string",
  "email": "string",
  "phonenumber": "string",
  "sex": "string",
  "status": "string",
  "remark": "string",
  "roleIds": [0],
  "postIds": [0]
}
```

**响应体结构**:
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

**Section sources**
- [SysUserController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysUserController.java#L118-L145)

### 修改用户
更新用户信息。

**HTTP方法**: POST  
**URL路径**: `/system/user/edit`  
**认证头**: 需要Token认证  
**权限要求**: `system:user:edit`  
**请求参数**:
- **Body**: SysUser对象，包含userId

**请求体结构**:
```json
{
  "userId": 0,
  "deptId": 0,
  "userName": "string",
  "nickName": "string",
  "email": "string",
  "phonenumber": "string",
  "sex": "string",
  "status": "string",
  "remark": "string",
  "roleIds": [0],
  "postIds": [0]
}
```

**响应体结构**:
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

**Section sources**
- [SysUserController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysUserController.java#L164-L195)

### 删除用户
删除一个或多个用户。

**HTTP方法**: POST  
**URL路径**: `/system/user/remove`  
**认证头**: 需要Token认证  
**权限要求**: `system:user:remove`  
**请求参数**:
- **Body**: ids (逗号分隔的用户ID字符串)

**请求体结构**:
```json
{
  "ids": "1,2,3"
}
```

**响应体结构**:
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

**安全验证**: 当前登录用户不能被删除。

**Section sources**
- [SysUserController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysUserController.java#L270-L280)

### 重置密码
重置用户密码。

**HTTP方法**: POST  
**URL路径**: `/system/user/resetPwd`  
**认证头**: 需要Token认证  
**权限要求**: `system:user:resetPwd`  
**请求参数**:
- **Body**: SysUser对象，包含userId和新密码

**请求体结构**:
```json
{
  "userId": 0,
  "password": "newPassword"
}
```

**响应体结构**:
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

**安全验证**: 如果重置的是当前用户密码，会更新会话中的用户信息。

**Section sources**
- [SysUserController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysUserController.java#L244-L268)

### 分配角色
为用户分配角色。

**HTTP方法**: POST  
**URL路径**: `/system/user/authRole/insertAuthRole`  
**认证头**: 需要Token认证  
**权限要求**: `system:user:edit`  
**请求参数**:
- **Body**: userId (Long), roleIds (Long数组)

**请求体结构**:
```json
{
  "userId": 0,
  "roleIds": [1, 2]
}
```

**响应体结构**:
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

**安全验证**: 操作后会清除所有授权缓存，确保权限立即生效。

**Section sources**
- [SysUserController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysUserController.java#L228-L242)

## 角色管理接口

### 获取角色列表
获取角色分页列表。

**HTTP方法**: POST  
**URL路径**: `/system/role/list`  
**认证头**: 需要Token认证  
**权限要求**: `system:role:list`  
**请求参数**:
- **Body**: SysRole对象，包含查询条件

**请求体结构**:
```json
{
  "roleName": "string",
  "status": "string",
  "params": {
    "beginTime": "string",
    "endTime": "string"
  }
}
```

**响应体结构**:
```json
{
  "code": 0,
  "msg": "string",
  "total": 0,
  "rows": [
    {
      "roleId": 0,
      "roleName": "string",
      "roleKey": "string",
      "roleSort": 0,
      "dataScope": "string",
      "status": "string",
      "delFlag": "string",
      "createBy": "string",
      "createTime": "2023-01-01T00:00:00",
      "updateBy": "string",
      "updateTime": "2023-01-01T00:00:00",
      "remark": "string"
    }
  ]
}
```

**Section sources**
- [SysRoleController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysRoleController.java#L55-L65)

### 新增角色
创建新角色。

**HTTP方法**: POST  
**URL路径**: `/system/role/add`  
**认证头**: 需要Token认证  
**权限要求**: `system:role:add`  
**请求参数**:
- **Body**: SysRole对象

**请求体结构**:
```json
{
  "roleName": "string",
  "roleKey": "string",
  "roleSort": 0,
  "dataScope": "string",
  "status": "string",
  "remark": "string"
}
```

**响应体结构**:
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

**Section sources**
- [SysRoleController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysRoleController.java#L83-L100)

### 修改角色
更新角色信息。

**HTTP方法**: POST  
**URL路径**: `/system/role/edit`  
**认证头**: 需要Token认证  
**权限要求**: `system:role:edit`  
**请求参数**:
- **Body**: SysRole对象，包含roleId

**请求体结构**:
```json
{
  "roleId": 0,
  "roleName": "string",
  "roleKey": "string",
  "roleSort": 0,
  "dataScope": "string",
  "status": "string",
  "remark": "string"
}
```

**响应体结构**:
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

**Section sources**
- [SysRoleController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysRoleController.java#L108-L128)

### 删除角色
删除一个或多个角色。

**HTTP方法**: POST  
**URL路径**: `/system/role/remove`  
**认证头**: 需要Token认证  
**权限要求**: `system:role:remove`  
**请求参数**:
- **Body**: ids (逗号分隔的角色ID字符串)

**请求体结构**:
```json
{
  "ids": "1,2,3"
}
```

**响应体结构**:
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

**Section sources**
- [SysRoleController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysRoleController.java#L178-L185)

### 分配菜单权限
为角色分配菜单权限。

**HTTP方法**: POST  
**URL路径**: `/system/role/authDataScope`  
**认证头**: 需要Token认证  
**权限要求**: `system:role:edit`  
**请求参数**:
- **Body**: SysRole对象，包含roleId和menuIds

**请求体结构**:
```json
{
  "roleId": 0,
  "menuIds": [1, 2, 3]
}
```

**响应体结构**:
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

**安全验证**: 操作后会更新当前用户的权限信息。

**Section sources**
- [SysRoleController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysRoleController.java#L154-L176)

### 分配用户
为角色分配用户。

**HTTP方法**: POST  
**URL路径**: `/system/role/authUser/selectAll`  
**认证头**: 需要Token认证  
**权限要求**: `system:role:edit`  
**请求参数**:
- **Body**: roleId (Long), userIds (逗号分隔的用户ID字符串)

**请求体结构**:
```json
{
  "roleId": 0,
  "userIds": "1,2,3"
}
```

**响应体结构**:
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

**Section sources**
- [SysRoleController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysRoleController.java#L274-L285)

## 菜单管理接口

### 获取菜单列表
获取菜单列表，支持树形结构。

**HTTP方法**: POST  
**URL路径**: `/system/menu/list`  
**认证头**: 需要Token认证  
**权限要求**: `system:menu:list`  
**请求参数**:
- **Body**: SysMenu对象，包含查询条件

**请求体结构**:
```json
{
  "menuName": "string",
  "status": "string"
}
```

**响应体结构**:
```json
[
  {
    "menuId": 0,
    "menuName": "string",
    "parentName": "string",
    "parentId": 0,
    "orderNum": "string",
    "path": "string",
    "component": "string",
    "query": "string",
    "isFrame": "string",
    "isCache": "string",
    "menuType": "string",
    "visible": "string",
    "status": "string",
    "perms": "string",
    "icon": "string",
    "children": []
  }
]
```

**Section sources**
- [SysMenuController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysMenuController.java#L55-L65)

### 新增菜单
创建新菜单。

**HTTP方法**: POST  
**URL路径**: `/system/menu/add`  
**认证头**: 需要Token认证  
**权限要求**: `system:menu:add`  
**请求参数**:
- **Body**: SysMenu对象

**请求体结构**:
```json
{
  "parentId": 0,
  "menuName": "string",
  "menuType": "string",
  "orderNum": "string",
  "visible": "string",
  "status": "string",
  "perms": "string",
  "icon": "string",
  "path": "string",
  "component": "string",
  "query": "string",
  "isFrame": "string",
  "isCache": "string"
}
```

**响应体结构**:
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

**Section sources**
- [SysMenuController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysMenuController.java#L97-L115)

### 修改菜单
更新菜单信息。

**HTTP方法**: POST  
**URL路径**: `/system/menu/edit`  
**认证头**: 需要Token认证  
**权限要求**: `system:menu:edit`  
**请求参数**:
- **Body**: SysMenu对象，包含menuId

**请求体结构**:
```json
{
  "menuId": 0,
  "parentId": 0,
  "menuName": "string",
  "menuType": "string",
  "orderNum": "string",
  "visible": "string",
  "status": "string",
  "perms": "string",
  "icon": "string",
  "path": "string",
  "component": "string",
  "query": "string",
  "isFrame": "string",
  "isCache": "string"
}
```

**响应体结构**:
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

**Section sources**
- [SysMenuController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysMenuController.java#L123-L141)

### 删除菜单
删除菜单。

**HTTP方法**: GET  
**URL路径**: `/system/menu/remove/{menuId}`  
**认证头**: 需要Token认证  
**权限要求**: `system:menu:remove`  
**请求参数**:
- **路径参数**: menuId

**响应体结构**:
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

**安全验证**: 存在子菜单或已分配给角色的菜单不允许删除。

**Section sources**
- [SysMenuController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysMenuController.java#L67-L85)

### 获取菜单树
获取菜单树形结构，用于角色授权。

**HTTP方法**: GET  
**URL路径**: `/system/menu/roleMenuTreeData`  
**认证头**: 需要Token认证  
**权限要求**: 无特定权限要求  
**请求参数**:
- **查询参数**: roleId

**响应体结构**:
```json
[
  {
    "id": 0,
    "pId": 0,
    "name": "string",
    "title": "string",
    "checked": true,
    "open": true,
    "nocheck": false
  }
]
```

**Section sources**
- [SysMenuController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysMenuController.java#L228-L240)

## 部门管理接口

### 获取部门列表
获取部门列表，支持树形结构。

**HTTP方法**: POST  
**URL路径**: `/system/dept/list`  
**认证头**: 需要Token认证  
**权限要求**: `system:dept:list`  
**请求参数**:
- **Body**: SysDept对象，包含查询条件

**请求体结构**:
```json
{
  "deptName": "string",
  "status": "string"
}
```

**响应体结构**:
```json
[
  {
    "deptId": 0,
    "parentId": 0,
    "deptName": "string",
    "orderNum": "string",
    "leader": "string",
    "phone": "string",
    "email": "string",
    "status": "string",
    "createBy": "string",
    "createTime": "2023-01-01T00:00:00",
    "updateBy": "string",
    "updateTime": "2023-01-01T00:00:00",
    "children": []
  }
]
```

**Section sources**
- [SysDeptController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDeptController.java#L55-L65)

### 新增部门
创建新部门。

**HTTP方法**: POST  
**URL路径**: `/system/dept/add`  
**认证头**: 需要Token认证  
**权限要求**: `system:dept:add`  
**请求参数**:
- **Body**: SysDept对象

**请求体结构**:
```json
{
  "parentId": 0,
  "deptName": "string",
  "orderNum": "string",
  "leader": "string",
  "phone": "string",
  "email": "string",
  "status": "string"
}
```

**响应体结构**:
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

**Section sources**
- [SysDeptController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDeptController.java#L83-L97)

### 修改部门
更新部门信息。

**HTTP方法**: POST  
**URL路径**: `/system/dept/edit`  
**认证头**: 需要Token认证  
**权限要求**: `system:dept:edit`  
**请求参数**:
- **Body**: SysDept对象，包含deptId

**请求体结构**:
```json
{
  "deptId": 0,
  "parentId": 0,
  "deptName": "string",
  "orderNum": "string",
  "leader": "string",
  "phone": "string",
  "email": "string",
  "status": "string"
}
```

**响应体结构**:
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

**安全验证**: 上级部门不能是自己，停用部门不能包含未停用的子部门。

**Section sources**
- [SysDeptController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDeptController.java#L105-L130)

### 删除部门
删除部门。

**HTTP方法**: GET  
**URL路径**: `/system/dept/remove/{deptId}`  
**认证头**: 需要Token认证  
**权限要求**: `system:dept:remove`  
**请求参数**:
- **路径参数**: deptId

**响应体结构**:
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

**安全验证**: 存在下级部门或部门存在用户的部门不允许删除。

**Section sources**
- [SysDeptController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDeptController.java#L132-L150)

## 岗位管理接口

### 获取岗位列表
获取岗位分页列表。

**HTTP方法**: POST  
**URL路径**: `/system/post/list`  
**认证头**: 需要Token认证  
**权限要求**: `system:post:list`  
**请求参数**:
- **Body**: SysPost对象，包含查询条件

**请求体结构**:
```json
{
  "postName": "string",
  "status": "string",
  "params": {
    "beginTime": "string",
    "endTime": "string"
  }
}
```

**响应体结构**:
```json
{
  "code": 0,
  "msg": "string",
  "total": 0,
  "rows": [
    {
      "postId": 0,
      "postCode": "string",
      "postName": "string",
      "postSort": "string",
      "status": "string",
      "createBy": "string",
      "createTime": "2023-01-01T00:00:00",
      "updateBy": "string",
      "updateTime": "2023-01-01T00:00:00",
      "remark": "string"
    }
  ]
}
```

**Section sources**
- [SysPostController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysPostController.java#L55-L65)

### 新增岗位
创建新岗位。

**HTTP方法**: POST  
**URL路径**: `/system/post/add`  
**认证头**: 需要Token认证  
**权限要求**: `system:post:add`  
**请求参数**:
- **Body**: SysPost对象

**请求体结构**:
```json
{
  "postCode": "string",
  "postName": "string",
  "postSort": "string",
  "status": "string",
  "remark": "string"
}
```

**响应体结构**:
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

**Section sources**
- [SysPostController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysPostController.java#L83-L98)

### 修改岗位
更新岗位信息。

**HTTP方法**: POST  
**URL路径**: `/system/post/edit`  
**认证头**: 需要Token认证  
**权限要求**: `system:post:edit`  
**请求参数**:
- **Body**: SysPost对象，包含postId

**请求体结构**:
```json
{
  "postId": 0,
  "postCode": "string",
  "postName": "string",
  "postSort": "string",
  "status": "string",
  "remark": "string"
}
```

**响应体结构**:
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

**Section sources**
- [SysPostController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysPostController.java#L106-L126)

### 删除岗位
删除一个或多个岗位。

**HTTP方法**: POST  
**URL路径**: `/system/post/remove`  
**认证头**: 需要Token认证  
**权限要求**: `system:post:remove`  
**请求参数**:
- **Body**: ids (逗号分隔的岗位ID字符串)

**请求体结构**:
```json
{
  "ids": "1,2,3"
}
```

**响应体结构**:
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

**Section sources**
- [SysPostController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysPostController.java#L75-L81)

## 字典管理接口

### 获取字典类型列表
获取字典类型分页列表。

**HTTP方法**: POST  
**URL路径**: `/system/dict/list`  
**认证头**: 需要Token认证  
**权限要求**: `system:dict:list`  
**请求参数**:
- **Body**: SysDictType对象，包含查询条件

**请求体结构**:
```json
{
  "dictName": "string",
  "dictType": "string",
  "status": "string",
  "params": {
    "beginTime": "string",
    "endTime": "string"
  }
}
```

**响应体结构**:
```json
{
  "code": 0,
  "msg": "string",
  "total": 0,
  "rows": [
    {
      "dictId": 0,
      "dictName": "string",
      "dictType": "string",
      "status": "string",
      "createBy": "string",
      "createTime": "2023-01-01T00:00:00",
      "updateBy": "string",
      "updateTime": "2023-01-01T00:00:00",
      "remark": "string"
    }
  ]
}
```

**Section sources**
- [SysDictTypeController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDictTypeController.java#L65-L75)

### 新增字典类型
创建新字典类型。

**HTTP方法**: POST  
**URL路径**: `/system/dict/add`  
**认证头**: 需要Token认证  
**权限要求**: `system:dict:add`  
**请求参数**:
- **Body**: SysDictType对象

**请求体结构**:
```json
{
  "dictName": "string",
  "dictType": "string",
  "status": "string",
  "remark": "string"
}
```

**响应体结构**:
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

**Section sources**
- [SysDictTypeController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDictTypeController.java#L93-L108)

### 获取字典数据列表
获取字典数据分页列表。

**HTTP方法**: POST  
**URL路径**: `/system/dict/data/list`  
**认证头**: 需要Token认证  
**权限要求**: `system:dict:list`  
**请求参数**:
- **Body**: SysDictData对象，包含查询条件

**请求体结构**:
```json
{
  "dictType": "string",
  "dictLabel": "string",
  "status": "string"
}
```

**响应体结构**:
```json
{
  "code": 0,
  "msg": "string",
  "total": 0,
  "rows": [
    {
      "dictCode": 0,
      "dictLabel": "string",
      "dictValue": "string",
      "dictType": "string",
      "cssClass": "string",
      "listClass": "string",
      "isDefault": "string",
      "status": "string",
      "createBy": "string",
      "createTime": "2023-01-01T00:00:00",
      "updateBy": "string",
      "updateTime": "2023-01-01T00:00:00",
      "remark": "string"
    }
  ]
}
```

**Section sources**
- [SysDictDataController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDictDataController.java#L55-L65)

### 新增字典数据
创建新字典数据。

**HTTP方法**: POST  
**URL路径**: `/system/dict/data/add`  
**认证头**: 需要Token认证  
**权限要求**: `system:dict:add`  
**请求参数**:
- **Body**: SysDictData对象

**请求体结构**:
```json
{
  "dictLabel": "string",
  "dictValue": "string",
  "dictType": "string",
  "cssClass": "string",
  "listClass": "string",
  "isDefault": "string",
  "status": "string",
  "remark": "string"
}
```

**响应体结构**:
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

**Section sources**
- [SysDictDataController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDictDataController.java#L83-L95)

## 参数配置接口

### 获取参数列表
获取参数配置分页列表。

**HTTP方法**: POST  
**URL路径**: `/system/config/list`  
**认证头**: 需要Token认证  
**权限要求**: `system:config:list`  
**请求参数**:
- **Body**: SysConfig对象，包含查询条件

**请求体结构**:
```json
{
  "configName": "string",
  "configKey": "string",
  "configType": "string"
}
```

**响应体结构**:
```json
{
  "code": 0,
  "msg": "string",
  "total": 0,
  "rows": [
    {
      "configId": 0,
      "configName": "string",
      "configKey": "string",
      "configValue": "string",
      "configType": "string",
      "createBy": "string",
      "createTime": "2023-01-01T00:00:00",
      "updateBy": "string",
      "updateTime": "2023-01-01T00:00:00",
      "remark": "string"
    }
  ]
}
```

**Section sources**
- [SysConfigController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysConfigController.java#L65-L75)

### 新增参数配置
创建新参数配置。

**HTTP方法**: POST  
**URL路径**: `/system/config/add`  
**认证头**: 需要Token认证  
**权限要求**: `system:config:add`  
**请求参数**:
- **Body**: SysConfig对象

**请求体结构**:
```json
{
  "configName": "string",
  "configKey": "string",
  "configValue": "string",
  "configType": "string",
  "remark": "string"
}
```

**响应体结构**:
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

**Section sources**
- [SysConfigController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysConfigController.java#L93-L108)

### 刷新参数缓存
刷新系统参数缓存。

**HTTP方法**: GET  
**URL路径**: `/system/config/refreshCache`  
**认证头**: 需要Token认证  
**权限要求**: `system:config:remove`  
**请求参数**: 无

**响应体结构**:
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

**Section sources**
- [SysConfigController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysConfigController.java#L148-L157)

## 通知公告接口

### 获取公告列表
获取通知公告分页列表。

**HTTP方法**: POST  
**URL路径**: `/system/notice/list`  
**认证头**: 需要Token认证  
**权限要求**: `system:notice:list`  
**请求参数**:
- **Body**: SysNotice对象，包含查询条件

**请求体结构**:
```json
{
  "noticeTitle": "string",
  "noticeType": "string",
  "status": "string",
  "params": {
    "beginTime": "string",
    "endTime": "string"
  }
}
```

**响应体结构**:
```json
{
  "code": 0,
  "msg": "string",
  "total": 0,
  "rows": [
    {
      "noticeId": 0,
      "noticeTitle": "string",
      "noticeType": "string",
      "noticeContent": "string",
      "status": "string",
      "createBy": "string",
      "createTime": "2023-01-01T00:00:00",
      "updateBy": "string",
      "updateTime": "2023-01-01T00:00:00",
      "remark": "string"
    }
  ]
}
```

**Section sources**
- [SysNoticeController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysNoticeController.java#L55-L65)

### 新增公告
创建新通知公告。

**HTTP方法**: POST  
**URL路径**: `/system/notice/add`  
**认证头**: 需要Token认证  
**权限要求**: `system:notice:add`  
**请求参数**:
- **Body**: SysNotice对象

**请求体结构**:
```json
{
  "noticeTitle": "string",
  "noticeType": "string",
  "noticeContent": "string",
  "status": "string",
  "remark": "string"
}
```

**响应体结构**:
```json
{
  "code": 0,
  "msg": "操作成功"
}
```

**Section sources**
- [SysNoticeController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysNoticeController.java#L83-L95)

## 权限控制机制

### Shiro权限注解
系统使用Apache Shiro框架进行权限控制，通过`@RequiresPermissions`注解实现接口级别的权限验证。

```mermaid
classDiagram
class RequiresPermissions {
+String[] value()
+Logical logical() default Logical.AND
}
class SysUserController {
+@RequiresPermissions("system : user : view") user()
+@RequiresPermissions("system : user : list") list()
+@RequiresPermissions("system : user : add") addSave()
+@RequiresPermissions("system : user : edit") editSave()
+@RequiresPermissions("system : user : remove") remove()
+@RequiresPermissions("system : user : resetPwd") resetPwdSave()
}
class SysRoleController {
+@RequiresPermissions("system : role : view") role()
+@RequiresPermissions("system : role : list") list()
+@RequiresPermissions("system : role : add") addSave()
+@RequiresPermissions("system : role : edit") editSave()
+@RequiresPermissions("system : role : remove") remove()
}
class SysMenuController {
+@RequiresPermissions("system : menu : view") menu()
+@RequiresPermissions("system : menu : list") list()
+@RequiresPermissions("system : menu : add") addSave()
+@RequiresPermissions("system : menu : edit") editSave()
+@RequiresPermissions("system : menu : remove") remove()
}
SysUserController --> RequiresPermissions : "uses"
SysRoleController --> RequiresPermissions : "uses"
SysMenuController --> RequiresPermissions : "uses"
```

**Diagram sources**
- [SysUserController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysUserController.java)
- [SysRoleController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysRoleController.java)
- [SysMenuController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysMenuController.java)

### 权限常量定义
系统定义了通用的权限常量，用于构建权限字符串。

```mermaid
classDiagram
class PermissionConstants {
+static final String ADD_PERMISSION = "add"
+static final String EDIT_PERMISSION = "edit"
+static final String REMOVE_PERMISSION = "remove"
+static final String EXPORT_PERMISSION = "export"
+static final String VIEW_PERMISSION = "view"
+static final String LIST_PERMISSION = "list"
}
```

**Diagram sources**
- [PermissionConstants.java](file://ruoyi-common/src/main/java/com/ruoyi/common/constant/PermissionConstants.java)

### 权限字符串格式
权限字符串采用`模块:操作`的格式，其中：
- **模块**: system:user, system:role, system:menu等
- **操作**: view, list, add, edit, remove, export, resetPwd等

例如：
- `system:user:add` - 用户管理-新增
- `system:role:edit` - 角色管理-修改
- `system:menu:remove` - 菜单管理-删除

**Section sources**
- [PermissionConstants.java](file://ruoyi-common/src/main/java/com/ruoyi/common/constant/PermissionConstants.java)

## 前端集成方案

### API调用示例
以下为前端调用用户管理API的示例：

```javascript
// 获取用户列表
function getUserList(params) {
  return axios.post('/system/user/list', params).then(response => {
    if (response.data.code === 0) {
      return response.data;
    } else {
      throw new Error(response.data.msg);
    }
  });
}

// 新增用户
function addUser(user) {
  return axios.post('/system/user/add', user).then(response => {
    if (response.data.code === 0) {
      return response.data;
    } else {
      throw new Error(response.data.msg);
    }
  });
}

// 修改用户
function editUser(user) {
  return axios.post('/system/user/edit', user).then(response => {
    if (response.data.code === 0) {
      return response.data;
    } else {
      throw new Error(response.data.msg);
    }
  });
}
```

### 权限控制集成
前端应根据用户权限动态控制界面元素的显示和操作。

```javascript
// 检查用户是否有指定权限
function hasPermission(permission) {
  // 假设用户权限信息存储在Vuex store中
  const permissions = store.getters.permissions;
  return permissions.includes(permission);
}

// 在Vue组件中使用
export default {
  computed: {
    showAddButton() {
      return hasPermission('system:user:add');
    },
    showEditButton() {
      return hasPermission('system:user:edit');
    },
    showDeleteButton() {
      return hasPermission('system:user:remove');
    }
  },
  methods: {
    handleAdd() {
      if (hasPermission('system:user:add')) {
        // 执行新增操作
      } else {
        this.$message.warning('您没有权限执行此操作');
      }
    }
  }
}
```

### 分页处理
前端应正确处理分页参数和响应。

```javascript
// 分页查询参数
const pageParams = {
  pageNum: 1,
  pageSize: 10,
  orderByColumn: 'createTime',
  isAsc: 'desc'
};

// 处理分页响应
function handlePageResponse(response) {
  const { total, rows } = response;
  this.total = total;
  this.userList = rows;
}
```

**Section sources**
- [SysUserController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysUserController.java)
- [TableDataInfo.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/page/TableDataInfo.java)