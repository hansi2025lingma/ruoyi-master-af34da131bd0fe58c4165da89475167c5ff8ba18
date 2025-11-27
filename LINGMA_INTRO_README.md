# 灵码介绍菜单功能说明

## 功能概述
在若依后台管理系统中新增"灵码介绍"菜单，用于展示阿里云通义灵码的产品介绍、核心能力、应用场景和更新日志等信息。

## 已完成的工作

### 1. 数据库变更
- **文件位置**：`sql/ry_20250416.sql`
- **变更内容**：
  - 在第161行后新增菜单记录：
    ```sql
    insert into sys_menu values('5', '灵码介绍', '0', '5', '/lingma/intro', 'menuItem', 'C', '0', '1', 'lingma:intro:view', 'fa fa-lightbulb-o', 'admin', sysdate(), '', null, '阿里云通义灵码介绍页面');
    ```
  - 在第375行为普通角色（role_id=2）添加菜单权限：
    ```sql
    insert into sys_role_menu values ('2', '5');
    ```

### 2. 后端Controller
- **文件位置**：`ruoyi-admin/src/main/java/com/ruoyi/web/controller/lingma/LingmaController.java`
- **功能说明**：
  - 创建了LingmaController控制器
  - 实现了`/lingma/intro`路由映射
  - 添加了权限控制注解`@RequiresPermissions("lingma:intro:view")`

### 3. 前端页面
- **文件位置**：`ruoyi-admin/src/main/resources/templates/lingma/intro.html`
- **页面特点**：
  - 参考main.html的布局风格
  - 采用Bootstrap响应式布局
  - 包含产品介绍、核心能力、应用场景、更新日志等内容
  - 支持移动端自适应显示

### 4. 静态资源
- **文件位置**：`ruoyi-admin/src/main/resources/static/img/lingma/qr_code.png`
- **说明**：创建了灵码图片目录，并复制了二维码图片作为占位符

## 部署步骤

### 方式一：全新部署（推荐用于新环境）
如果是全新安装若依系统，直接执行更新后的SQL脚本即可：
```bash
mysql -u用户名 -p密码 数据库名 < sql/ry_20250416.sql
```

### 方式二：增量更新（用于已有系统）
如果系统已经在运行，需要单独执行以下SQL语句：

```sql
-- 1. 插入灵码介绍菜单
INSERT INTO sys_menu 
  (menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
VALUES 
  ('5', '灵码介绍', '0', '5', '/lingma/intro', 'menuItem', 'C', '0', '1', 'lingma:intro:view', 'fa fa-lightbulb-o', 'admin', NOW(), '阿里云通义灵码介绍页面');

-- 2. 为普通角色授权（可选，根据实际需求调整）
INSERT INTO sys_role_menu VALUES ('2', '5');

-- 3. 如需为其他角色授权，参考以下格式
-- INSERT INTO sys_role_menu VALUES ('角色ID', '5');
```

### 应用重启
数据库更新后，重启若依应用：
```bash
# Linux环境
./ry.sh restart

# Windows环境
.\bin\run.bat
```

## 功能验证

### 1. 菜单显示验证
- 使用admin账号登录系统
- 在左侧菜单栏应该能看到"灵码介绍"菜单项（图标为灯泡）
- 菜单显示顺序应在"若依官网"之后

### 2. 页面访问验证
- 点击"灵码介绍"菜单
- 页面应以页签方式打开
- 页面标题应显示为"灵码介绍"
- 页面内容完整显示，包括：
  - 顶部横幅：产品Logo、核心介绍、能力清单
  - 主内容区：应用场景、更新日志、资源链接

### 3. 权限控制验证
- 使用普通用户账号登录（如果已授权）
- 应该能看到并访问"灵码介绍"菜单
- 如果未授权，则菜单不可见

### 4. 响应式布局验证
- 调整浏览器窗口大小
- 页面应自动适应不同分辨率
- 移动端访问时，布局应调整为单列显示

## 权限管理

### 授权给其他角色
如需为其他角色授予访问权限，可通过以下两种方式：

#### 方式一：通过系统界面配置
1. 登录系统
2. 进入"系统管理" -> "角色管理"
3. 选择需要授权的角色，点击"修改"
4. 在菜单权限树中勾选"灵码介绍"
5. 点击"保存"

#### 方式二：直接修改数据库
```sql
-- 为角色ID为X的角色授权
INSERT INTO sys_role_menu VALUES ('X', '5');
```

### 取消权限
```sql
-- 取消角色ID为X的角色权限
DELETE FROM sys_role_menu WHERE role_id = 'X' AND menu_id = '5';
```

## 自定义调整

### 修改菜单显示顺序
修改sys_menu表中的order_num字段：
```sql
UPDATE sys_menu SET order_num = '新顺序' WHERE menu_id = '5';
```

### 修改菜单图标
修改sys_menu表中的icon字段（FontAwesome图标）：
```sql
-- 可选图标：fa fa-lightbulb-o（灯泡）、fa fa-code（代码）、fa fa-magic（魔法棒）
UPDATE sys_menu SET icon = 'fa fa-code' WHERE menu_id = '5';
```

### 更新页面内容
直接编辑HTML模板文件：
```
ruoyi-admin/src/main/resources/templates/lingma/intro.html
```

### 替换二维码图片
替换以下文件：
```
ruoyi-admin/src/main/resources/static/img/lingma/qr_code.png
```
建议使用PNG格式，尺寸264x264像素

## 注意事项

1. **菜单ID冲突**：确保menu_id='5'未被占用，如有冲突需调整为其他数值
2. **权限标识唯一**：权限标识`lingma:intro:view`需保持唯一性
3. **缓存清理**：菜单更新后可能需要清理系统缓存或重新登录才能生效
4. **超级管理员**：role_id=1的超级管理员自动拥有所有权限，无需配置
5. **路径映射**：确保Controller路由`/lingma/intro`与菜单url配置一致

## 问题排查

### 菜单不显示
- 检查数据库中菜单记录是否插入成功
- 检查visible字段是否为'0'（显示状态）
- 检查当前角色是否有权限（查询sys_role_menu表）
- 尝试清理缓存或重新登录

### 页面无法访问
- 检查Controller文件是否编译成功
- 检查权限注解配置是否正确
- 查看应用日志，检查是否有异常信息
- 确认HTML模板文件路径正确

### 图片不显示
- 检查图片文件是否存在
- 检查图片路径是否正确（th:src="@{/img/lingma/qr_code.png}"）
- 清理浏览器缓存后重试

## 技术支持

如有问题，可参考：
- 若依官方文档：http://doc.ruoyi.vip
- 通义灵码官网：https://tongyi.aliyun.com/lingma
- 灵码帮助文档：https://help.aliyun.com/zh/lingma/
