# 认证与安全API

<cite>
**本文档引用文件**  
- [SysCaptchaController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysCaptchaController.java)
- [SysLoginController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysLoginController.java)
- [SysRegisterController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysRegisterController.java)
- [CaptchaConfig.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/config/CaptchaConfig.java)
- [CaptchaValidateFilter.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/web/filter/captcha/CaptchaValidateFilter.java)
- [SysLoginService.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/service/SysLoginService.java)
- [SysRegisterService.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/service/SysRegisterService.java)
- [UserConstants.java](file://ruoyi-common/src/main/java/com/ruoyi/common/constant/UserConstants.java)
- [ShiroConstants.java](file://ruoyi-common/src/main/java/com/ruoyi/common/constant/ShiroConstants.java)
- [Anonymous.java](file://ruoyi-common/src/main/java/com/ruoyi/common/annotation/Anonymous.java)
- [login.html](file://ruoyi-admin/src/main/resources/templates/login.html)
- [register.html](file://ruoyi-admin/src/main/resources/templates/register.html)
</cite>

## 目录
1. [简介](#简介)
2. [验证码生成接口](#验证码生成接口)
3. [用户登录接口](#用户登录接口)
4. [用户注册接口](#用户注册接口)
5. [安全设计与注解](#安全设计与注解)
6. [前端集成实践](#前端集成实践)
7. [异常处理机制](#异常处理机制)
8. [总结](#总结)

## 简介
本文档全面阐述RuoYi系统中认证与安全相关的三大核心接口：验证码生成、用户登录和用户注册。详细说明各接口的实现机制、数据流程、安全策略及前后端集成方式，为开发者提供完整的参考指南。

## 验证码生成接口

`SysCaptchaController` 负责生成图形验证码，支持字符型和算术型两种模式。该接口通过Kaptcha库生成验证码图像，并将其直接输出为JPEG流。

验证码生成时，系统会根据请求参数 `type` 决定使用哪种模式：
- `char`：标准字符验证码
- `math`：算术表达式验证码

生成的验证码文本内容存储在HTTP Session中，键名为 `kaptchaCode`（字符型）或 `kaptchaCodeMath`（算术型），通过常量 `Constants.KAPTCHA_SESSION_KEY` 引用。

```mermaid
sequenceDiagram
participant 前端 as 前端
participant 控制器 as SysCaptchaController
participant 生产者 as Producer
participant 会话 as HttpSession
前端->>控制器 : GET /captcha/captchaImage?type=math
控制器->>控制器 : 获取Session
控制器->>生产者 : createText() (根据type)
生产者-->>控制器 : 返回验证码文本
控制器->>生产者 : createImage(text)
生产者-->>控制器 : 返回BufferedImage
控制器->>会话 : setAttribute(KAPTCHA_SESSION_KEY, code)
控制器->>前端 : 输出JPEG图像流
```

**图示来源**  
- [SysCaptchaController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysCaptchaController.java#L50-L90)
- [CaptchaConfig.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/config/CaptchaConfig.java#L20-L80)

**本节来源**  
- [SysCaptchaController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysCaptchaController.java#L1-L90)
- [CaptchaConfig.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/config/CaptchaConfig.java#L1-L80)

## 用户登录接口

`SysLoginController` 处理用户登录请求，集成Apache Shiro框架进行身份认证。登录流程包括用户名密码校验、验证码验证（如启用）、Token生成等环节。

登录接口采用POST方式提交，返回 `AjaxResult` 对象。系统通过 `UsernamePasswordToken` 封装用户凭证，并由Shiro的 `Subject` 执行登录操作。认证成功后返回成功状态，失败则捕获 `AuthenticationException` 并返回相应错误信息。

```mermaid
sequenceDiagram
participant 前端 as 前端
participant 控制器 as SysLoginController
participant 服务 as SysLoginService
participant Shiro as SecurityUtils
participant 数据库 as UserService
前端->>控制器 : POST /login
控制器->>Shiro : 创建UsernamePasswordToken
控制器->>Shiro : 获取Subject
控制器->>Shiro : subject.login(token)
Shiro->>服务 : 执行认证逻辑
服务->>服务 : 验证码校验
服务->>数据库 : 查询用户信息
数据库-->>服务 : 返回SysUser
服务->>服务 : 密码比对与策略检查
服务-->>Shiro : 认证结果
Shiro-->>控制器 : 认证成功/失败
控制器-->>前端 : AjaxResult (success/error)
```

**图示来源**  
- [SysLoginController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysLoginController.java#L50-L80)
- [SysLoginService.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/service/SysLoginService.java#L35-L180)

**本节来源**  
- [SysLoginController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysLoginController.java#L1-L80)
- [SysLoginService.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/service/SysLoginService.java#L1-L200)

## 用户注册接口

`SysRegisterController` 提供用户注册功能，通过 `SysRegisterService` 执行具体的注册逻辑。注册前需确保系统已开启注册功能（通过配置项 `sys.account.registerUser` 控制）。

注册流程包含以下步骤：
1. 检查系统是否允许注册
2. 验证验证码（如启用）
3. 校验用户名和密码格式
4. 检查用户名唯一性
5. 密码加密存储
6. 创建用户记录

```mermaid
flowchart TD
Start([开始注册]) --> CheckEnabled["检查注册功能是否开启"]
CheckEnabled --> |关闭| ReturnError["返回: 功能未开启"]
CheckEnabled --> |开启| ValidateCaptcha["验证验证码"]
ValidateCaptcha --> |错误| ReturnCaptchaError["返回: 验证码错误"]
ValidateCaptcha --> |正确| ValidateInput["验证输入参数"]
ValidateInput --> InputValid{"用户名/密码有效?"}
InputValid --> |否| ReturnInputError["返回: 输入错误"]
InputValid --> |是| CheckUnique["检查用户名唯一性"]
CheckUnique --> |已存在| ReturnUniqueError["返回: 用户名已存在"]
CheckUnique --> |唯一| EncryptPassword["加密密码"]
EncryptPassword --> SaveUser["保存用户信息"]
SaveUser --> End([注册完成])
```

**图示来源**  
- [SysRegisterController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysRegisterController.java#L30-L45)
- [SysRegisterService.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/service/SysRegisterService.java#L20-L80)

**本节来源**  
- [SysRegisterController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysRegisterController.java#L1-L45)
- [SysRegisterService.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/service/SysRegisterService.java#L1-L80)

## 安全设计与注解

所有认证相关接口均使用 `@Anonymous` 注解，允许未认证用户访问。该注解定义在 `ruoyi-common` 模块中，作用于方法或类级别，标识无需权限验证的匿名访问点。

```mermaid
classDiagram
class Anonymous {
<<annotation>>
}
class SysCaptchaController {
+getKaptchaImage()
}
class SysLoginController {
+login()
+ajaxLogin()
}
class SysRegisterController {
+register()
+ajaxRegister()
}
Anonymous <.. SysCaptchaController : @Anonymous
Anonymous <.. SysLoginController : @Anonymous
Anonymous <.. SysRegisterController : @Anonymous
```

系统通过多层安全机制防止暴力破解：
- **验证码防护**：登录和注册时强制校验验证码
- **IP黑名单**：通过 `sys.login.blackIPList` 配置禁止访问的IP列表
- **密码重试限制**：连续失败达到阈值后抛出 `UserPasswordRetryLimitExceedException`
- **CSRF防护**：集成 `CsrfValidateFilter` 防止跨站请求伪造

**图示来源**  
- [Anonymous.java](file://ruoyi-common/src/main/java/com/ruoyi/common/annotation/Anonymous.java#L1-L20)
- [CaptchaValidateFilter.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/web/filter/captcha/CaptchaValidateFilter.java#L1-L80)
- [ShiroConfig.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/config/ShiroConfig.java#L300-L350)

**本节来源**  
- [Anonymous.java](file://ruoyi-common/src/main/java/com/ruoyi/common/annotation/Anonymous.java#L1-L20)
- [ShiroConstants.java](file://ruoyi-common/src/main/java/com/ruoyi/common/constant/ShiroConstants.java#L1-L80)
- [CaptchaValidateFilter.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/web/filter/captcha/CaptchaValidateFilter.java#L1-L80)

## 前端集成实践

前端通过Thymeleaf模板引擎渲染登录和注册页面，动态加载验证码配置（`captchaEnabled` 和 `captchaType`）。

### 登录页面集成
```html
<div th:if="${captchaEnabled==true}">
    <input type="text" name="validateCode" placeholder="验证码"/>
    <img th:src="@{/captcha/captchaImage(type=${captchaType})}" class="imgcode"/>
</div>
```

### 注册页面集成
```html
<div th:if="${captchaEnabled==true}">
    <input type="text" name="validateCode" placeholder="验证码"/>
    <img th:src="@{/captcha/captchaImage(type=${captchaType})}" class="imgcode"/>
</div>
```

JavaScript文件 `login.js` 和 `register.js` 处理表单提交、验证码刷新等交互逻辑，通过AJAX调用后端接口并处理响应。

**本节来源**  
- [login.html](file://ruoyi-admin/src/main/resources/templates/login.html#L50-L70)
- [register.html](file://ruoyi-admin/src/main/resources/templates/register.html#L50-L70)

## 异常处理机制

系统定义了完善的异常体系，确保安全相关的错误能够被正确捕获和处理：

| 异常类 | 触发条件 | 错误信息 |
|--------|---------|---------|
| `CaptchaException` | 验证码错误 | "验证码错误" |
| `UserNotExistsException` | 用户不存在 | "用户不存在" |
| `UserPasswordNotMatchException` | 密码不匹配 | "用户或密码错误" |
| `UserPasswordRetryLimitExceedException` | 密码重试超限 | "密码输入错误次数超限，请稍后重试" |
| `BlackListException` | IP在黑名单 | "登录受限，请联系管理员" |
| `UserBlockedException` | 用户被锁定 | "账户已被停用，请联系管理员" |

这些异常由 `GlobalExceptionHandler` 统一捕获，并返回标准化的错误响应。

```mermaid
stateDiagram-v2
[*] --> Idle
Idle --> LoginAttempt : 用户尝试登录
LoginAttempt --> ValidateCaptcha : 验证验证码
ValidateCaptcha --> |失败| CaptchaError : 抛出CaptchaException
ValidateCaptcha --> |成功| ValidateCredentials : 验证凭据
ValidateCredentials --> |失败| PasswordError : 记录失败次数
PasswordError --> CheckRetryLimit : 检查重试次数
CheckRetryLimit --> |超限| LockAccount : 抛出UserPasswordRetryLimitExceedException
CheckRetryLimit --> |未超限| ReturnError : 返回密码错误
ValidateCredentials --> |成功| Success : 登录成功
CaptchaError --> [*]
LockAccount --> [*]
ReturnError --> [*]
Success --> [*]
```

**图示来源**  
- [SysLoginService.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/service/SysLoginService.java#L50-L100)
- [UserPasswordRetryLimitExceedException.java](file://ruoyi-common/src/main/java/com/ruoyi/common/exception/user/UserPasswordRetryLimitExceedException.java#L1-L15)

**本节来源**  
- [SysLoginService.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/shiro/service/SysLoginService.java#L1-L200)
- [UserConstants.java](file://ruoyi-common/src/main/java/com/ruoyi/common/constant/UserConstants.java#L1-L80)

## 总结
RuoYi系统的认证与安全API设计严谨，通过验证码、Shiro框架、重试限制等多重机制保障系统安全。所有接口均通过 `@Anonymous` 注解明确标识为匿名可访问，同时在服务层进行完整的安全校验。前后端分离的设计使得接口易于集成，标准化的响应格式便于客户端处理。建议在生产环境中始终启用验证码，并合理配置密码策略和IP黑名单以增强安全性。