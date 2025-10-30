# 菜单管理API

<cite>
**本文档中引用的文件**
- [SysMenuController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysMenuController.java)
- [SysMenu.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/entity/SysMenu.java)
- [ISysMenuService.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/ISysMenuService.java)
- [SysMenuServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysMenuServiceImpl.java)
- [Ztree.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/Ztree.java)
- [UserConstants.java](file://ruoyi-common/src/main/java/com/ruoyi/common/constant/UserConstants.java)
- [SysMenuMapper.xml](file://ruoyi-system/src/main/resources/mapper/system/SysMenuMapper.xml)
- [menu.html](file://ruoyi-admin/src/main/resources/templates/system/menu/menu.html)
- [add.html](file://ruoyi-admin/src/main/resources/templates/system/menu/add.html)
- [edit.html](file://ruoyi-admin/src/main/resources/templates/system/menu/edit.html)
- [tree.html](file://ruoyi-admin/src/main/resources/templates/system/menu/tree.html)
</cite>

## 目录
1. [简介](#简介)
2. [项目架构](#项目架构)
3. [核心组件](#核心组件)
4. [RESTful API端点](#restful-api端点)
5. [菜单树形结构接口](#菜单树形结构接口)
6. [权限控制机制](#权限控制机制)
7. [菜单操作流程](#菜单操作流程)
8. [错误处理机制](#错误处理机制)
9. [性能优化建议](#性能优化建议)
10. [故障排除指南](#故障排除指南)

## 简介

RuoYi框架的菜单管理模块提供了完整的菜单CRUD功能，支持树形结构展示、动态权限控制、拖拽排序等特性。该模块采用前后端分离架构，通过RESTful API提供服务，并集成了Apache Shiro权限框架实现细粒度的权限控制。

### 主要特性

- **树形菜单结构**：支持无限层级的父子关系菜单
- **动态权限控制**：基于Shiro的权限注解实现细粒度访问控制
- **拖拽排序**：支持菜单项的可视化排序调整
- **图标选择**：集成FontAwesome图标库，支持自定义菜单图标
- **依赖检查**：删除菜单前自动检查是否存在子菜单或被角色引用
- **权限缓存**：菜单变更后自动刷新权限缓存

## 项目架构

```mermaid
graph TB
subgraph "前端层"
A[菜单管理界面]
B[树形表格组件]
C[表单验证组件]
end
subgraph "控制器层"
D[SysMenuController]
end
subgraph "服务层"
E[ISysMenuService]
F[SysMenuServiceImpl]
end
subgraph "数据访问层"
G[SysMenuMapper]
H[SysRoleMenuMapper]
end
subgraph "数据模型层"
I[SysMenu实体]
J[Ztree树结构]
end
subgraph "权限框架"
K[Shiro权限控制]
L[AuthorizationUtils]
end
A --> D
B --> D
C --> D
D --> E
E --> F
F --> G
F --> H
F --> I
F --> J
D --> K
F --> L
```

**图表来源**
- [SysMenuController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysMenuController.java#L1-L210)
- [SysMenuServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysMenuServiceImpl.java#L1-L439)

## 核心组件

### SysMenu实体类

SysMenu实体类定义了菜单的基本属性和业务逻辑：

```mermaid
classDiagram
class SysMenu {
+Long menuId
+String menuName
+String parentName
+Long parentId
+String orderNum
+String url
+String target
+String menuType
+String visible
+String isRefresh
+String perms
+String icon
+SysMenu[] children
+getMenuId() Long
+setMenuId(Long menuId)
+getMenuName() String
+setMenuName(String menuName)
+getParentId() Long
+setParentId(Long parentId)
+getOrderNum() String
+setOrderNum(String orderNum)
+getUrl() String
+setUrl(String url)
+getMenuType() String
+setMenuType(String menuType)
+getPerms() String
+setPerms(String perms)
+getIcon() String
+setIcon(String icon)
+getChildren() SysMenu[]
+setChildren(SysMenu[] children)
}
class BaseEntity {
+String createBy
+Date createTime
+String updateBy
+Date updateTime
+String remark
}
SysMenu --|> BaseEntity
```

**图表来源**
- [SysMenu.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/entity/SysMenu.java#L1-L215)

### Ztree树结构

Ztree类用于前端树形控件的数据传输：

```mermaid
classDiagram
class Ztree {
+Long id
+Long pId
+String name
+String title
+boolean checked
+boolean open
+boolean nocheck
+getId() Long
+setId(Long id)
+getpId() Long
+setpId(Long pId)
+getName() String
+setName(String name)
+getTitle() String
+setTitle(String title)
+isChecked() boolean
+setChecked(boolean checked)
+isOpen() boolean
+setOpen(boolean open)
+isNocheck() boolean
+setNocheck(boolean nocheck)
}
```

**图表来源**
- [Ztree.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/Ztree.java#L1-L105)

**章节来源**
- [SysMenu.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/entity/SysMenu.java#L1-L215)
- [Ztree.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/Ztree.java#L1-L105)

## RESTful API端点

### 基础菜单管理接口

| HTTP方法 | URL路径 | 描述 | 认证要求 | 请求参数 | 响应格式 |
|---------|---------|------|----------|----------|----------|
| GET | `/system/menu` | 菜单管理页面 | system:menu:view | 无 | HTML页面 |
| POST | `/system/menu/list` | 获取菜单列表 | system:menu:list | SysMenu查询条件 | JSON数组 |
| GET | `/system/menu/remove/{menuId}` | 删除菜单 | system:menu:remove | menuId路径参数 | AjaxResult |

### 菜单操作接口

| HTTP方法 | URL路径 | 描述 | 认证要求 | 请求参数 | 响应格式 |
|---------|---------|------|----------|----------|----------|
| GET | `/system/menu/add/{parentId}` | 新增菜单页面 | system:menu:add | parentId路径参数 | HTML页面 |
| POST | `/system/menu/add` | 新增菜单保存 | system:menu:add | SysMenu表单数据 | AjaxResult |
| GET | `/system/menu/edit/{menuId}` | 修改菜单页面 | system:menu:edit | menuId路径参数 | HTML页面 |
| POST | `/system/menu/edit` | 修改菜单保存 | system:menu:edit | SysMenu表单数据 | AjaxResult |
| POST | `/system/menu/updateSort` | 保存菜单排序 | 无 | menuIds, orderNums数组 | AjaxResult |

### 菜单树形结构接口

| HTTP方法 | URL路径 | 描述 | 认证要求 | 请求参数 | 响应格式 |
|---------|---------|------|----------|----------|----------|
| GET | `/system/menu/roleMenuTreeData` | 加载角色菜单树 | 无 | SysRole角色对象 | List\<Ztree\> |
| GET | `/system/menu/menuTreeData` | 加载所有菜单树 | 无 | 无 | List\<Ztree\> |
| GET | `/system/menu/selectMenuTree/{menuId}` | 选择菜单树 | 无 | menuId路径参数 | HTML页面 |

### 辅助功能接口

| HTTP方法 | URL路径 | 描述 | 认证要求 | 请求参数 | 响应格式 |
|---------|---------|------|----------|----------|----------|
| GET | `/system/menu/icon` | 选择菜单图标 | 无 | 无 | HTML页面 |
| POST | `/system/menu/checkMenuNameUnique` | 校验菜单名称唯一性 | 无 | SysMenu菜单信息 | boolean |

**章节来源**
- [SysMenuController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysMenuController.java#L1-L210)

## 菜单树形结构接口

### roleMenuTreeData接口

**接口描述**：加载指定角色的菜单树形结构，用于角色权限配置。

**请求参数**：
- `role`：SysRole角色对象（包含roleId）

**响应结构**：
```json
[
  {
    "id": 1,
    "pId": 0,
    "name": "系统管理",
    "title": "系统管理",
    "checked": true,
    "open": true,
    "nocheck": false
  },
  {
    "id": 2,
    "pId": 1,
    "name": "用户管理",
    "title": "用户管理",
    "checked": false,
    "open": false,
    "nocheck": false
  }
]
```

**使用场景**：
- 角色权限配置页面
- 菜单权限分配对话框
- 权限预览和编辑

### menuTreeData接口

**接口描述**：加载所有可用菜单的树形结构，用于菜单选择和导航。

**请求参数**：无

**响应结构**：同roleMenuTreeData接口

**使用场景**：
- 上级菜单选择
- 菜单导航树
- 权限审计

### 树形结构数据转换流程

```mermaid
flowchart TD
A["查询菜单数据"] --> B["初始化Ztree对象"]
B --> C["设置基础属性"]
C --> D{"是否为角色菜单?"}
D --> |是| E["检查权限状态"]
D --> |否| F["直接添加到结果"]
E --> G["设置checked状态"]
G --> H["添加到结果列表"]
F --> H
H --> I{"还有其他菜单?"}
I --> |是| B
I --> |否| J["返回树形结构"]
```

**图表来源**
- [SysMenuServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysMenuServiceImpl.java#L219-L266)

**章节来源**
- [SysMenuController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysMenuController.java#L150-L180)
- [SysMenuServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysMenuServiceImpl.java#L219-L266)

## 权限控制机制

### Shiro权限注解

RuoYi框架使用Apache Shiro进行权限控制，通过`@RequiresPermissions`注解实现细粒度的访问控制：

```java
// 菜单查看权限
@RequiresPermissions("system:menu:view")

// 菜单列表权限
@RequiresPermissions("system:menu:list")

// 菜单新增权限
@RequiresPermissions("system:menu:add")

// 菜单修改权限
@RequiresPermissions("system:menu:edit")

// 菜单删除权限
@RequiresPermissions("system:menu:remove")
```

### 权限标识（perms字段）

菜单的perms字段与Shiro注解配合工作：

| 菜单类型 | perms格式 | 示例 | 说明 |
|---------|-----------|------|------|
| 目录(M) | system:menu:* | system:menu:* | 目录级别权限 |
| 菜单(C) | system:menu:view | system:menu:view | 具体功能权限 |
| 按钮(F) | system:menu:add | system:menu:add | 操作级别权限 |

### 权限检查流程

```mermaid
sequenceDiagram
participant User as 用户
participant Controller as 控制器
participant Shiro as Shiro框架
participant Service as 业务服务
participant Cache as 权限缓存
User->>Controller : 发起请求
Controller->>Shiro : 权限验证
Shiro->>Cache : 检查缓存权限
Cache-->>Shiro : 返回权限信息
Shiro->>Shiro : 验证@RequiresPermissions
alt 权限验证通过
Shiro-->>Controller : 允许访问
Controller->>Service : 执行业务逻辑
Service-->>Controller : 返回结果
Controller-->>User : 返回响应
else 权限验证失败
Shiro-->>Controller : 拒绝访问
Controller-->>User : 返回403错误
end
```

**图表来源**
- [PermissionsAspect.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/aspectj/PermissionsAspect.java#L1-L29)

### 权限缓存刷新机制

菜单变更后会自动清除权限缓存：

```java
// 清除所有权限缓存
AuthorizationUtils.clearAllCachedAuthorizationInfo();
```

**章节来源**
- [SysMenuController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysMenuController.java#L40-L50)
- [PermissionsAspect.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/aspectj/PermissionsAspect.java#L1-L29)

## 菜单操作流程

### 菜单新增流程

```mermaid
flowchart TD
A["点击新增按钮"] --> B["加载新增页面"]
B --> C["选择上级菜单"]
C --> D["填写菜单信息"]
D --> E["校验菜单名称唯一性"]
E --> F{"名称是否唯一?"}
F --> |否| G["提示错误信息"]
F --> |是| H["提交表单"]
H --> I["调用insertMenu"]
I --> J["清除权限缓存"]
J --> K["返回成功结果"]
G --> D
```

**请求示例**：
```json
POST /system/menu/add
Content-Type: application/x-www-form-urlencoded

menuName=用户管理&
menuType=C&
parentId=2&
url=/system/user&
perms=system:user:view&
orderNum=1&
icon=fa-user&
visible=0&
isRefresh=1&
target=menuItem
```

**响应示例**：
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": true
}
```

### 菜单修改流程

```mermaid
flowchart TD
A["选择菜单项"] --> B["点击修改按钮"]
B --> C["加载编辑页面"]
C --> D["显示当前菜单信息"]
D --> E["修改菜单信息"]
E --> F["校验菜单名称唯一性"]
F --> G{"名称是否唯一?"}
G --> |否| H["提示错误信息"]
G --> |是| I["提交表单"]
I --> J["调用updateMenu"]
J --> K["清除权限缓存"]
K --> L["返回成功结果"]
H --> E
```

### 菜单删除流程

```mermaid
flowchart TD
A["选择菜单项"] --> B["点击删除按钮"]
B --> C["确认删除对话框"]
C --> D["检查子菜单数量"]
D --> E{"是否存在子菜单?"}
E --> |是| F["提示存在子菜单"]
E --> |否| G["检查角色引用"]
G --> H{"是否被角色引用?"}
H --> |是| I["提示菜单已分配"]
H --> |否| J["执行删除操作"]
J --> K["清除权限缓存"]
K --> L["返回成功结果"]
F --> M["取消删除"]
I --> M
```

**删除前置检查**：
- `selectCountMenuByParentId(menuId)`：检查是否存在子菜单
- `selectCountRoleMenuByMenuId(menuId)`：检查是否被角色引用

**章节来源**
- [SysMenuController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysMenuController.java#L50-L120)
- [SysMenuServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysMenuServiceImpl.java#L270-L320)

## 错误处理机制

### 删除权限检查错误

当尝试删除菜单时，系统会进行双重检查：

```java
// 检查是否存在子菜单
if (menuService.selectCountMenuByParentId(menuId) > 0) {
    return AjaxResult.warn("存在子菜单,不允许删除");
}

// 检查是否被角色引用
if (menuService.selectCountRoleMenuByMenuId(menuId) > 0) {
    return AjaxResult.warn("菜单已分配,不允许删除");
}
```

### 菜单名称重复错误

```java
// 校验菜单名称唯一性
if (!menuService.checkMenuNameUnique(menu)) {
    return error("新增菜单'" + menu.getMenuName() + "'失败，菜单名称已存在");
}
```

### 排序保存错误

```java
try {
    // 批量更新排序
    for (int i = 0; i < menuIds.length; i++) {
        SysMenu menu = new SysMenu();
        menu.setMenuId(Convert.toLong(menuIds[i]));
        menu.setOrderNum(orderNums[i]);
        menuMapper.updateMenuSort(menu);
    }
} catch (Exception e) {
    throw new ServiceException("保存排序异常，请联系管理员");
}
```

**章节来源**
- [SysMenuController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysMenuController.java#L50-L60)
- [SysMenuServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysMenuServiceImpl.java#L380-L400)

## 性能优化建议

### 树形结构优化

1. **懒加载策略**：对于大型菜单树，采用懒加载方式，只加载当前可见的节点
2. **缓存机制**：将菜单树结构缓存在Redis中，减少数据库查询
3. **分页查询**：对大量菜单数据进行分页处理

### 权限查询优化

1. **批量查询**：使用批量查询替代多次单条查询
2. **索引优化**：在menu_id、parent_id、role_id等字段上建立索引
3. **权限缓存**：将用户权限信息缓存在Session或Redis中

### 数据库优化

```sql
-- 菜单表索引优化
CREATE INDEX idx_menu_parent ON sys_menu(parent_id);
CREATE INDEX idx_menu_type ON sys_menu(menu_type);
CREATE INDEX idx_menu_visible ON sys_menu(visible);

-- 角色菜单关联表索引优化
CREATE INDEX idx_role_menu_role ON sys_role_menu(role_id);
CREATE INDEX idx_role_menu_menu ON sys_role_menu(menu_id);
```

## 故障排除指南

### 常见问题及解决方案

#### 1. 菜单无法显示

**症状**：菜单树为空或部分菜单不显示

**可能原因**：
- 菜单状态设置为隐藏（visible=1）
- 用户权限不足
- 菜单类型不正确

**解决方法**：
```sql
-- 检查菜单状态
SELECT menu_id, menu_name, visible FROM sys_menu WHERE visible = '1';

-- 检查用户权限
SELECT m.menu_name, m.perms FROM sys_menu m 
LEFT JOIN sys_role_menu rm ON m.menu_id = rm.menu_id
LEFT JOIN sys_user_role ur ON rm.role_id = ur.role_id
WHERE ur.user_id = ?;
```

#### 2. 权限控制失效

**症状**：@RequiresPermissions注解不生效

**可能原因**：
- Shiro配置错误
- 权限缓存未清除
- perms字段格式不正确

**解决方法**：
```java
// 手动清除权限缓存
AuthorizationUtils.clearAllCachedAuthorizationInfo();

// 检查perms格式
System.out.println("权限格式：" + SysMenuServiceImpl.PREMISSION_STRING);
```

#### 3. 菜单拖拽排序异常

**症状**：菜单排序保存失败

**可能原因**：
- 数据库事务异常
- 参数传递错误
- 权限不足

**解决方法**：
```java
// 检查参数格式
System.out.println("菜单ID数组：" + Arrays.toString(menuIds));
System.out.println("排序数组：" + Arrays.toString(orderNums));

// 检查数据库连接
System.out.println("当前数据库连接：" + jdbcTemplate.getDataSource());
```

### 调试工具

#### 1. 菜单树调试

```javascript
// 在浏览器控制台中检查菜单树数据
console.log('菜单树数据：', $('#bootstrap-tree-table').bootstrapTreeTable('getData'));
```

#### 2. 权限调试

```javascript
// 检查当前用户权限
console.log('用户权限：', $.common.hasPermi('system:menu:view'));
```

#### 3. SQL调试

在application.yml中启用SQL日志：
```yaml
mybatis:
  configuration:
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
```

**章节来源**
- [SysMenuServiceImpl.java](file://ruoyi-system/src/main/java/com/ruoyi/system/service/impl/SysMenuServiceImpl.java#L380-L439)
- [SysMenuMapper.xml](file://ruoyi-system/src/main/resources/mapper/system/SysMenuMapper.xml#L1-L124)