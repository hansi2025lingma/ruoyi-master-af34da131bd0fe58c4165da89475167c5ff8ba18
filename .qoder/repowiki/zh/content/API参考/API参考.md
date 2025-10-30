# API参考

<cite>
**本文档引用的文件**
- [SysUserController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysUserController.java)
- [SysRoleController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysRoleController.java)
- [SysMenuController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysMenuController.java)
- [SysDeptController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDeptController.java)
- [SysDictTypeController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDictTypeController.java)
- [SysConfigController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysConfigController.java)
- [SysNoticeController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysNoticeController.java)
- [SysLoginController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysLoginController.java)
- [SysProfileController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysProfileController.java)
- [SysOperlogController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysOperlogController.java)
- [SysLogininforController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysLogininforController.java)
- [SysUserOnlineController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysUserOnlineController.java)
- [CacheController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/CacheController.java)
- [CommonController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/common/CommonController.java)
- [AjaxResult.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/AjaxResult.java)
</cite>

## 目录
1. [简介](#简介)
2. [通用响应格式](#通用响应格式)
3. [系统管理模块](#系统管理模块)
   1. [用户管理](#用户管理)
   2. [角色管理](#角色管理)
   3. [菜单管理](#菜单管理)
   4. [部门管理](#部门管理)
   5. [字典管理](#字典管理)
   6. [参数配置](#参数配置)
   7. [通知公告](#通知公告)
4. [监控管理模块](#监控管理模块)
   1. [操作日志](#操作日志)
   2. [登录日志](#登录日志)
   3. [在线用户](#在线用户)
   4. [缓存监控](#缓存监控)
5. [认证与安全](#认证与安全)
   1. [用户登录](#用户登录)
   2. [用户注册](#用户注册)
   3. [个人信息管理](#个人信息管理)
6. [文件上传与下载](#文件上传与下载)
7. [前端开发最佳实践](#前端开发最佳实践)
8. [常见错误排查](#常见错误排查)

## 简介
本API参考文档为RuoYi系统提供完整的RESTful API接口说明。文档按功能模块组织，详细描述了每个API的HTTP方法、URL路径、请求参数、请求头、请求体和响应体结构。所有接口均使用`AjaxResult`对象进行封装，确保了统一的响应格式。接口的访问均受Shiro权限控制，需要有效的认证Token。

**本文档引用的文件**
- [SysUserController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysUserController.java)
- [SysRoleController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysRoleController.java)
- [SysMenuController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysMenuController.java)

## 通用响应格式
所有API接口的响应体均封装在`AjaxResult`对象中，该对象是一个包含`code`、`msg`和`data`字段的JSON对象。

```json
{
  "code": 0,
  "msg": "操作成功",
  "data": {}
}
```

### 响应字段说明
| 字段 | 类型 | 说明 |
| :--- | :--- | :--- |
| `code` | 整数 | 响应状态码，0表示成功，非0表示错误 |
| `msg` | 字符串 | 响应消息，描述操作结果 |
| `data` | 对象 | 返回的具体数据，可能为null或空对象 |

### 通用响应码
| 状态码 | 说明 |
| :--- | :--- |
| `0` | 操作成功 |
| `301` | 警告信息 |
| `500` | 操作失败或系统错误 |

### AjaxResult类定义
```java
public class AjaxResult extends HashMap<String, Object> {
    public static final String CODE_TAG = "code";
    public static final String MSG_TAG = "msg";
    public static final String DATA_TAG = "data";
    
    public enum Type {
        SUCCESS(0), // 成功
        WARN(301),  // 警告
        ERROR(500); // 错误
        private final int value;
        Type(int value) { this.value = value; }
        public int value() { return this.value; }
    }
}
```

**本文档引用的文件**
- [AjaxResult.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/AjaxResult.java)

## 系统管理模块

### 用户管理
用户管理API提供了对系统用户进行增删改查、权限分配和状态管理的功能。

#### 获取用户列表
获取用户列表数据，支持分页和条件查询。

- **HTTP方法**: `POST`
- **URL路径**: `/system/user/list`
- **认证要求**: 需要`system:user:list`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求体**:
  ```json
  {
    "loginName": "string",
    "phonenumber": "string",
    "status": "string"
  }
  ```
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": {
      "rows": [
        {
          "userId": 1,
          "loginName": "admin",
          "userName": "超级管理员",
          "email": "admin@ruoyi.com",
          "phonenumber": "15888888888",
          "status": "0"
        }
      ],
      "total": 1
    }
  }
  ```

#### 新增用户
创建新用户。

- **HTTP方法**: `POST`
- **URL路径**: `/system/user/add`
- **认证要求**: 需要`system:user:add`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求体**:
  ```json
  {
    "loginName": "newuser",
    "userName": "新用户",
    "password": "123456",
    "deptId": 100,
    "roleIds": [2]
  }
  ```
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

#### 修改用户
更新用户信息。

- **HTTP方法**: `POST`
- **URL路径**: `/system/user/edit`
- **认证要求**: 需要`system:user:edit`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求体**:
  ```json
  {
    "userId": 1,
    "userName": "已修改的用户名",
    "email": "newemail@ruoyi.com"
  }
  ```
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

#### 删除用户
删除一个或多个用户。

- **HTTP方法**: `POST`
- **URL路径**: `/system/user/remove`
- **认证要求**: 需要`system:user:remove`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求参数**:
  - `ids` (字符串): 要删除的用户ID，多个ID用逗号分隔
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

#### 用户状态修改
修改用户状态（启用/停用）。

- **HTTP方法**: `POST`
- **URL路径**: `/system/user/changeStatus`
- **认证要求**: 需要`system:user:edit`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求体**:
  ```json
  {
    "userId": 1,
    "status": "1"
  }
  ```
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

**本文档引用的文件**
- [SysUserController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysUserController.java)

### 角色管理
角色管理API提供了对系统角色进行增删改查和权限分配的功能。

#### 获取角色列表
获取角色列表数据，支持分页和条件查询。

- **HTTP方法**: `POST`
- **URL路径**: `/system/role/list`
- **认证要求**: 需要`system:role:list`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求体**:
  ```json
  {
    "roleName": "string",
    "status": "string"
  }
  ```
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": {
      "rows": [
        {
          "roleId": 1,
          "roleName": "管理员",
          "roleKey": "admin",
          "status": "0"
        }
      ],
      "total": 1
    }
  }
  ```

#### 新增角色
创建新角色。

- **HTTP方法**: `POST`
- **URL路径**: `/system/role/add`
- **认证要求**: 需要`system:role:add`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求体**:
  ```json
  {
    "roleName": "新角色",
    "roleKey": "newrole",
    "roleSort": 1
  }
  ```
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

#### 修改角色
更新角色信息。

- **HTTP方法**: `POST`
- **URL路径**: `/system/role/edit`
- **认证要求**: 需要`system:role:edit`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求体**:
  ```json
  {
    "roleId": 1,
    "roleName": "已修改的角色"
  }
  ```
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

#### 删除角色
删除一个或多个角色。

- **HTTP方法**: `POST`
- **URL路径**: `/system/role/remove`
- **认证要求**: 需要`system:role:remove`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求参数**:
  - `ids` (字符串): 要删除的角色ID，多个ID用逗号分隔
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

#### 角色状态修改
修改角色状态（启用/停用）。

- **HTTP方法**: `POST`
- **URL路径**: `/system/role/changeStatus`
- **认证要求**: 需要`system:role:edit`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求体**:
  ```json
  {
    "roleId": 1,
    "status": "1"
  }
  ```
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

**本文档引用的文件**
- [SysRoleController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysRoleController.java)

### 菜单管理
菜单管理API提供了对系统菜单进行增删改查和排序的功能。

#### 获取菜单列表
获取菜单列表数据，支持树形结构。

- **HTTP方法**: `POST`
- **URL路径**: `/system/menu/list`
- **认证要求**: 需要`system:menu:list`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求体**:
  ```json
  {
    "menuName": "string",
    "status": "string"
  }
  ```
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": [
      {
        "menuId": 1,
        "menuName": "系统管理",
        "parentId": 0,
        "orderNum": 1,
        "children": [
          {
            "menuId": 100,
            "menuName": "用户管理",
            "parentId": 1
          }
        ]
      }
    ]
  }
  ```

#### 新增菜单
创建新菜单。

- **HTTP方法**: `POST`
- **URL路径**: `/system/menu/add`
- **认证要求**: 需要`system:menu:add`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求体**:
  ```json
  {
    "menuName": "新菜单",
    "parentId": 1,
    "menuType": "C",
    "orderNum": 1
  }
  ```
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

#### 修改菜单
更新菜单信息。

- **HTTP方法**: `POST`
- **URL路径**: `/system/menu/edit`
- **认证要求**: 需要`system:menu:edit`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求体**:
  ```json
  {
    "menuId": 1,
    "menuName": "已修改的菜单"
  }
  ```
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

#### 删除菜单
删除一个菜单。

- **HTTP方法**: `GET`
- **URL路径**: `/system/menu/remove/{menuId}`
- **认证要求**: 需要`system:menu:remove`权限
- **请求头**: `Authorization: Bearer <token>`
- **路径参数**:
  - `menuId` (长整型): 要删除的菜单ID
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

#### 保存菜单排序
保存菜单的排序信息。

- **HTTP方法**: `POST`
- **URL路径**: `/system/menu/updateSort`
- **认证要求**: 需要`system:menu:edit`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求参数**:
  - `menuIds` (字符串数组): 菜单ID数组
  - `orderNums` (字符串数组): 对应的排序号数组
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

**本文档引用的文件**
- [SysMenuController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysMenuController.java)

### 部门管理
部门管理API提供了对系统部门进行增删改查的功能。

#### 获取部门列表
获取部门列表数据，支持树形结构。

- **HTTP方法**: `POST`
- **URL路径**: `/system/dept/list`
- **认证要求**: 需要`system:dept:list`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求体**:
  ```json
  {
    "deptName": "string",
    "status": "string"
  }
  ```
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": [
      {
        "deptId": 100,
        "deptName": "研发部门",
        "parentId": 0,
        "orderNum": 1,
        "children": [
          {
            "deptId": 101,
            "deptName": "研发一组",
            "parentId": 100
          }
        ]
      }
    ]
  }
  ```

#### 新增部门
创建新部门。

- **HTTP方法**: `POST`
- **URL路径**: `/system/dept/add`
- **认证要求**: 需要`system:dept:add`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求体**:
  ```json
  {
    "deptName": "新部门",
    "parentId": 100,
    "orderNum": 1
  }
  ```
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

#### 修改部门
更新部门信息。

- **HTTP方法**: `POST`
- **URL路径**: `/system/dept/edit`
- **认证要求**: 需要`system:dept:edit`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求体**:
  ```json
  {
    "deptId": 100,
    "deptName": "已修改的部门"
  }
  ```
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

#### 删除部门
删除一个部门。

- **HTTP方法**: `GET`
- **URL路径**: `/system/dept/remove/{deptId}`
- **认证要求**: 需要`system:dept:remove`权限
- **请求头**: `Authorization: Bearer <token>`
- **路径参数**:
  - `deptId` (长整型): 要删除的部门ID
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

**本文档引用的文件**
- [SysDeptController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDeptController.java)

### 字典管理
字典管理API提供了对系统数据字典进行增删改查的功能。

#### 获取字典类型列表
获取字典类型列表数据，支持分页。

- **HTTP方法**: `POST`
- **URL路径**: `/system/dict/list`
- **认证要求**: 需要`system:dict:list`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求体**:
  ```json
  {
    "dictName": "string",
    "dictType": "string"
  }
  ```
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": {
      "rows": [
        {
          "dictId": 1,
          "dictName": "用户性别",
          "dictType": "sys_user_sex",
          "status": "0"
        }
      ],
      "total": 1
    }
  }
  ```

#### 新增字典类型
创建新字典类型。

- **HTTP方法**: `POST`
- **URL路径**: `/system/dict/add`
- **认证要求**: 需要`system:dict:add`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求体**:
  ```json
  {
    "dictName": "新字典",
    "dictType": "new_dict"
  }
  ```
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

#### 修改字典类型
更新字典类型信息。

- **HTTP方法**: `POST`
- **URL路径**: `/system/dict/edit`
- **认证要求**: 需要`system:dict:edit`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求体**:
  ```json
  {
    "dictId": 1,
    "dictName": "已修改的字典"
  }
  ```
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

#### 删除字典类型
删除一个或多个字典类型。

- **HTTP方法**: `POST`
- **URL路径**: `/system/dict/remove`
- **认证要求**: 需要`system:dict:remove`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求参数**:
  - `ids` (字符串): 要删除的字典类型ID，多个ID用逗号分隔
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

#### 刷新字典缓存
刷新系统字典缓存。

- **HTTP方法**: `GET`
- **URL路径**: `/system/dict/refreshCache`
- **认证要求**: 需要`system:dict:remove`权限
- **请求头**: `Authorization: Bearer <token>`
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

**本文档引用的文件**
- [SysDictTypeController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysDictTypeController.java)

### 参数配置
参数配置API提供了对系统参数进行增删改查的功能。

#### 获取参数列表
获取参数配置列表数据，支持分页。

- **HTTP方法**: `POST`
- **URL路径**: `/system/config/list`
- **认证要求**: 需要`system:config:list`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求体**:
  ```json
  {
    "configName": "string",
    "configKey": "string"
  }
  ```
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": {
      "rows": [
        {
          "configId": 1,
          "configName": "主框架页-默认皮肤样式名称",
          "configKey": "sys.index.skinName",
          "configValue": "skin-blue"
        }
      ],
      "total": 1
    }
  }
  ```

#### 新增参数配置
创建新参数配置。

- **HTTP方法**: `POST`
- **URL路径**: `/system/config/add`
- **认证要求**: 需要`system:config:add`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求体**:
  ```json
  {
    "configName": "新参数",
    "configKey": "new.config",
    "configValue": "value"
  }
  ```
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

#### 修改参数配置
更新参数配置信息。

- **HTTP方法**: `POST`
- **URL路径**: `/system/config/edit`
- **认证要求**: 需要`system:config:edit`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求体**:
  ```json
  {
    "configId": 1,
    "configValue": "new_value"
  }
  ```
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

#### 删除参数配置
删除一个或多个参数配置。

- **HTTP方法**: `POST`
- **URL路径**: `/system/config/remove`
- **认证要求**: 需要`system:config:remove`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求参数**:
  - `ids` (字符串): 要删除的参数配置ID，多个ID用逗号分隔
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

#### 刷新参数缓存
刷新系统参数缓存。

- **HTTP方法**: `GET`
- **URL路径**: `/system/config/refreshCache`
- **认证要求**: 需要`system:config:remove`权限
- **请求头**: `Authorization: Bearer <token>`
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

**本文档引用的文件**
- [SysConfigController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysConfigController.java)

### 通知公告
通知公告API提供了对系统公告进行增删改查的功能。

#### 获取公告列表
获取通知公告列表数据，支持分页。

- **HTTP方法**: `POST`
- **URL路径**: `/system/notice/list`
- **认证要求**: 需要`system:notice:list`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求体**:
  ```json
  {
    "noticeTitle": "string",
    "status": "string"
  }
  ```
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": {
      "rows": [
        {
          "noticeId": 1,
          "noticeTitle": "系统维护通知",
          "noticeContent": "系统将于今晚22:00进行维护",
          "status": "0"
        }
      ],
      "total": 1
    }
  }
  ```

#### 新增公告
创建新通知公告。

- **HTTP方法**: `POST`
- **URL路径**: `/system/notice/add`
- **认证要求**: 需要`system:notice:add`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求体**:
  ```json
  {
    "noticeTitle": "新公告",
    "noticeContent": "这是新发布的公告内容",
    "status": "0"
  }
  ```
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

#### 修改公告
更新通知公告信息。

- **HTTP方法**: `POST`
- **URL路径**: `/system/notice/edit`
- **认证要求**: 需要`system:notice:edit`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求体**:
  ```json
  {
    "noticeId": 1,
    "noticeContent": "已更新的公告内容"
  }
  ```
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

#### 删除公告
删除一个或多个通知公告。

- **HTTP方法**: `POST`
- **URL路径**: `/system/notice/remove`
- **认证要求**: 需要`system:notice:remove`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求参数**:
  - `ids` (字符串): 要删除的公告ID，多个ID用逗号分隔
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

**本文档引用的文件**
- [SysNoticeController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysNoticeController.java)

## 监控管理模块

### 操作日志
操作日志API提供了对系统操作日志进行查询和清理的功能。

#### 获取操作日志列表
获取操作日志列表数据，支持分页。

- **HTTP方法**: `POST`
- **URL路径**: `/monitor/operlog/list`
- **认证要求**: 需要`monitor:operlog:list`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求体**:
  ```json
  {
    "title": "string",
    "businessType": "string",
    "status": "string"
  }
  ```
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": {
      "rows": [
        {
          "operId": 1,
          "title": "用户管理",
          "businessType": "INSERT",
          "method": "com.ruoyi.web.controller.system.SysUserController.addSave",
          "status": "0"
        }
      ],
      "total": 1
    }
  }
  ```

#### 导出操作日志
导出操作日志数据为Excel文件。

- **HTTP方法**: `POST`
- **URL路径**: `/monitor/operlog/export`
- **认证要求**: 需要`monitor:operlog:export`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求体**:
  ```json
  {
    "title": "用户管理"
  }
  ```
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": "操作日志.xlsx"
  }
  ```

#### 删除操作日志
删除一个或多个操作日志。

- **HTTP方法**: `POST`
- **URL路径**: `/monitor/operlog/remove`
- **认证要求**: 需要`monitor:operlog:remove`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求参数**:
  - `ids` (字符串): 要删除的操作日志ID，多个ID用逗号分隔
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

#### 清空操作日志
清空所有操作日志。

- **HTTP方法**: `POST`
- **URL路径**: `/monitor/operlog/clean`
- **认证要求**: 需要`monitor:operlog:remove`权限
- **请求头**: `Authorization: Bearer <token>`
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

**本文档引用的文件**
- [SysOperlogController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysOperlogController.java)

### 登录日志
登录日志API提供了对系统登录日志进行查询和清理的功能。

#### 获取登录日志列表
获取登录日志列表数据，支持分页。

- **HTTP方法**: `POST`
- **URL路径**: `/monitor/logininfor/list`
- **认证要求**: 需要`monitor:logininfor:list`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求体**:
  ```json
  {
    "userName": "string",
    "status": "string"
  }
  ```
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": {
      "rows": [
        {
          "infoId": 1,
          "userName": "admin",
          "ipaddr": "127.0.0.1",
          "status": "0",
          "msg": "登录成功"
        }
      ],
      "total": 1
    }
  }
  ```

#### 导出登录日志
导出登录日志数据为Excel文件。

- **HTTP方法**: `POST`
- **URL路径**: `/monitor/logininfor/export`
- **认证要求**: 需要`monitor:logininfor:export`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求体**:
  ```json
  {
    "userName": "admin"
  }
  ```
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": "登录日志.xlsx"
  }
  ```

#### 删除登录日志
删除一个或多个登录日志。

- **HTTP方法**: `POST`
- **URL路径**: `/monitor/logininfor/remove`
- **认证要求**: 需要`monitor:logininfor:remove`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求参数**:
  - `ids` (字符串): 要删除的登录日志ID，多个ID用逗号分隔
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

#### 清空登录日志
清空所有登录日志。

- **HTTP方法**: `POST`
- **URL路径**: `/monitor/logininfor/clean`
- **认证要求**: 需要`monitor:logininfor:remove`权限
- **请求头**: `Authorization: Bearer <token>`
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

#### 解锁账户
解锁被锁定的用户账户。

- **HTTP方法**: `POST`
- **URL路径**: `/monitor/logininfor/unlock`
- **认证要求**: 需要`monitor:logininfor:unlock`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求参数**:
  - `loginName` (字符串): 要解锁的用户名
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

**本文档引用的文件**
- [SysLogininforController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysLogininforController.java)

### 在线用户
在线用户API提供了对系统在线用户进行查询和强制下线的功能。

#### 获取在线用户列表
获取在线用户列表数据，支持分页。

- **HTTP方法**: `POST`
- **URL路径**: `/monitor/online/list`
- **认证要求**: 需要`monitor:online:list`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求体**:
  ```json
  {
    "userName": "string",
    "ipaddr": "string"
  }
  ```
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": {
      "rows": [
        {
          "sessionId": "session123",
          "loginName": "admin",
          "userName": "超级管理员",
          "ipaddr": "127.0.0.1",
          "status": "on_line"
        }
      ],
      "total": 1
    }
  }
  ```

#### 强制用户下线
强制一个或多个在线用户下线。

- **HTTP方法**: `POST`
- **URL路径**: `/monitor/online/batchForceLogout`
- **认证要求**: 需要`monitor:online:batchForceLogout`或`monitor:online:forceLogout`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求参数**:
  - `ids` (字符串): 要强制下线的会话ID，多个ID用逗号分隔
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

**本文档引用的文件**
- [SysUserOnlineController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/SysUserOnlineController.java)

### 缓存监控
缓存监控API提供了对系统缓存进行查询和清理的功能。

#### 获取缓存名称列表
获取系统所有缓存的名称列表。

- **HTTP方法**: `POST`
- **URL路径**: `/monitor/cache/getNames`
- **认证要求**: 需要`monitor:cache:view`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求参数**:
  - `fragment` (字符串): 片段标识
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": [
      "sys-user",
      "sys-config",
      "sys-dict"
    ]
  }
  ```

#### 获取缓存键列表
获取指定缓存名称下的所有缓存键。

- **HTTP方法**: `POST`
- **URL路径**: `/monitor/cache/getKeys`
- **认证要求**: 需要`monitor:cache:view`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求参数**:
  - `fragment` (字符串): 片段标识
  - `cacheName` (字符串): 缓存名称
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": [
      "user:1",
      "user:2"
    ]
  }
  ```

#### 获取缓存值
获取指定缓存名称和缓存键的缓存值。

- **HTTP方法**: `POST`
- **URL路径**: `/monitor/cache/getValue`
- **认证要求**: 需要`monitor:cache:view`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求参数**:
  - `fragment` (字符串): 片段标识
  - `cacheName` (字符串): 缓存名称
  - `cacheKey` (字符串): 缓存键
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": {
      "userId": 1,
      "loginName": "admin"
    }
  }
  ```

#### 清理指定缓存
清理指定名称的缓存。

- **HTTP方法**: `POST`
- **URL路径**: `/monitor/cache/clearCacheName`
- **认证要求**: 需要`monitor:cache:view`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求参数**:
  - `cacheName` (字符串): 要清理的缓存名称
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

#### 清理指定缓存键
清理指定名称和键的缓存。

- **HTTP方法**: `POST`
- **URL路径**: `/monitor/cache/clearCacheKey`
- **认证要求**: 需要`monitor:cache:view`权限
- **请求头**: `Authorization: Bearer <token>`
- **请求参数**:
  - `cacheName` (字符串): 缓存名称
  - `cacheKey` (字符串): 要清理的缓存键
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

#### 清理所有缓存
清理系统所有缓存。

- **HTTP方法**: `GET`
- **URL路径**: `/monitor/cache/clearAll`
- **认证要求**: 需要`monitor:cache:view`权限
- **请求头**: `Authorization: Bearer <token>`
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

**本文档引用的文件**
- [CacheController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/monitor/CacheController.java)

## 认证与安全

### 用户登录
用户登录API提供了用户身份验证功能。

#### 用户登录
用户通过用户名和密码进行登录。

- **HTTP方法**: `POST`
- **URL路径**: `/login`
- **认证要求**: 无需认证
- **请求头**: `Content-Type: application/x-www-form-urlencoded`
- **请求参数**:
  - `username` (字符串): 用户名
  - `password` (字符串): 密码
  - `rememberMe` (布尔值): 是否记住我
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

**本文档引用的文件**
- [SysLoginController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysLoginController.java)

### 用户注册
用户注册API提供了新用户注册功能。

#### 用户注册
新用户通过填写信息进行注册。

- **HTTP方法**: `POST`
- **URL路径**: `/register`
- **认证要求**: 无需认证
- **请求头**: `Content-Type: application/json`
- **请求体**:
  ```json
  {
    "loginName": "newuser",
    "userName": "新用户",
    "password": "123456",
    "email": "newuser@ruoyi.com"
  }
  ```
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

**本文档引用的文件**
- [SysRegisterController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysRegisterController.java)

### 个人信息管理
个人信息管理API提供了用户查看和修改自己信息的功能。

#### 获取个人信息
获取当前登录用户的个人信息。

- **HTTP方法**: `GET`
- **URL路径**: `/system/user/profile`
- **认证要求**: 需要登录
- **请求头**: `Authorization: Bearer <token>`
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": {
      "userId": 1,
      "loginName": "admin",
      "userName": "超级管理员",
      "email": "admin@ruoyi.com",
      "phonenumber": "15888888888"
    }
  }
  ```

#### 修改个人信息
修改当前登录用户的个人信息。

- **HTTP方法**: `POST`
- **URL路径**: `/system/user/profile/update`
- **认证要求**: 需要登录
- **请求头**: `Authorization: Bearer <token>`
- **请求体**:
  ```json
  {
    "userName": "已修改的用户名",
    "email": "newemail@ruoyi.com"
  }
  ```
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

#### 修改密码
修改当前登录用户的密码。

- **HTTP方法**: `POST`
- **URL路径**: `/system/user/profile/resetPwd`
- **认证要求**: 需要登录
- **请求头**: `Authorization: Bearer <token>`
- **请求参数**:
  - `oldPassword` (字符串): 旧密码
  - `newPassword` (字符串): 新密码
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": null
  }
  ```

#### 修改头像
修改当前登录用户的头像。

- **HTTP方法**: `POST`
- **URL路径**: `/system/user/profile/updateAvatar`
- **认证要求**: 需要登录
- **请求头**: `Authorization: Bearer <token>`
- **请求参数**:
  - `avatarfile` (文件): 头像文件
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": {
      "url": "http://localhost:8080/profile/avatar/2023/04/01/avatar_123456.jpg"
    }
  }
  ```

**本文档引用的文件**
- [SysProfileController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysProfileController.java)

## 文件上传与下载
文件上传与下载API提供了通用的文件处理功能。

### 文件上传
#### 单文件上传
上传单个文件。

- **HTTP方法**: `POST`
- **URL路径**: `/common/upload`
- **认证要求**: 需要登录
- **请求头**: `Authorization: Bearer <token>`
- **请求参数**:
  - `file` (文件): 要上传的文件
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": {
      "url": "http://localhost:8080/profile/upload/2023/04/01/file_123456.jpg",
      "fileName": "upload/2023/04/01/file_123456.jpg",
      "newFileName": "file_123456.jpg",
      "originalFilename": "original.jpg"
    }
  }
  ```

#### 多文件上传
上传多个文件。

- **HTTP方法**: `POST`
- **URL路径**: `/common/uploads`
- **认证要求**: 需要登录
- **请求头**: `Authorization: Bearer <token>`
- **请求参数**:
  - `files` (文件数组): 要上传的文件列表
- **响应体**:
  ```json
  {
    "code": 0,
    "msg": "操作成功",
    "data": {
      "urls": "http://localhost:8080/profile/upload/2023/04/01/file_123456.jpg,http://localhost:8080/profile/upload/2023/04/01/file_789012.jpg",
      "fileNames": "upload/2023/04/01/file_123456.jpg,upload/2023/04/01/file_789012.jpg",
      "newFileNames": "file_123456.jpg,file_789012.jpg",
      "originalFilenames": "original1.jpg,original2.jpg"
    }
  }
  ```

### 文件下载
#### 通用文件下载
下载指定文件。

- **HTTP方法**: `GET`
- **URL路径**: `/common/download`
- **认证要求**: 需要登录
- **请求参数**:
  - `fileName` (字符串): 文件名
  - `delete` (布尔值): 下载后是否删除
- **响应**: 文件流

#### 本地资源下载
下载本地资源文件。

- **HTTP方法**: `GET`
- **URL路径**: `/common/download/resource`
- **认证要求**: 需要登录
- **请求参数**:
  - `resource` (字符串): 资源路径
- **响应**: 文件流

**本文档引用的文件**
- [CommonController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/common/CommonController.java)

## 前端开发最佳实践
为前端开发者提供调用API的最佳实践指南。

### 请求封装
建议使用axios等HTTP客户端库对API请求进行封装，统一处理认证、错误和响应。

```javascript
// 示例：axios请求封装
const apiClient = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 10000,
  headers: {
    'Authorization': 'Bearer ' + getToken(),
    'Content-Type': 'application/json'
  }
});

// 响应拦截器
apiClient.interceptors.response.use(
  response => {
    const { code, msg, data } = response.data;
    if (code === 0) {
      return data;
    } else {
      Message.error(msg);
      return Promise.reject(new Error(msg));
    }
  },
  error => {
    if (error.response?.status === 401) {
      // 未授权，跳转到登录页
      router.push('/login');
    }
    return Promise.reject(error);
  }
);
```

### 错误处理
统一处理API返回的错误码，提供友好的用户提示。

```javascript
function handleApiError(code, message) {
  switch (code) {
    case 0:
      // 成功，无需处理
      break;
    case 301:
      // 警告
      ElMessage.warning(message);
      break;
    case 500:
      // 错误
      ElMessage.error(message);
      break;
    default:
      ElMessage.error('未知错误');
  }
}
```

### 权限控制
在前端路由和组件中进行权限控制，避免用户访问无权限的页面。

```javascript
// 路由守卫
router.beforeEach((to, from, next) => {
  const requiredPermission = to.meta.permission;
  if (requiredPermission && !hasPermission(requiredPermission)) {
    next('/403');
  } else {
    next();
  }
});
```

### 数据缓存
对于不经常变化的数据（如字典数据），建议在前端进行缓存，减少API调用。

```javascript
// 字典数据缓存
const dictCache = new Map();

async function getDictData(dictType) {
  if (dictCache.has(dictType)) {
    return dictCache.get(dictType);
  }
  
  const data = await apiClient.get(`/system/dict/type/${dictType}/list`);
  dictCache.set(dictType, data);
  return data;
}
```

## 常见错误排查
提供常见错误的排查指南。

### 401 未授权错误
**问题**: 请求返回401状态码，提示"未登录或登录超时"
**解决方案**:
1. 检查请求头中是否包含`Authorization`字段
2. 确认Token是否正确且未过期
3. 检查登录状态，必要时重新登录获取新Token

### 403 权限不足错误
**问题**: 请求返回403状态码，提示"权限不足"
**解决方案**:
1. 确认当前用户是否具有访问该API所需的权限
2. 检查API的权限注解（如`@RequiresPermissions`）是否正确
3. 联系管理员确认用户角色和权限配置

### 500 服务器内部错误
**问题**: 请求返回500状态码
**解决方案**:
1. 检查请求参数是否符合API要求
2. 查看服务器日志，定位具体错误原因
3. 确认请求体JSON格式是否正确

### 文件上传失败
**问题**: 文件上传接口返回错误
**解决方案**:
1. 检查文件大小是否超过系统限制
2. 确认文件类型是否在允许的范围内
3. 检查服务器上传目录是否有写权限

### 数据不一致
**问题**: 获取的数据与预期不符
**解决方案**:
1. 检查API请求参数是否正确
2. 确认是否需要刷新缓存（如调用`/refreshCache`接口）
3. 检查数据库数据是否正确