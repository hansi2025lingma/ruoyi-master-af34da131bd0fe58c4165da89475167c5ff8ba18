# 通用功能API文档

<cite>
**本文档中引用的文件**
- [CommonController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/common/CommonController.java)
- [SysCaptchaController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysCaptchaController.java)
- [SysLoginController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysLoginController.java)
- [SysRegisterController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysRegisterController.java)
- [Anonymous.java](file://ruoyi-common/src/main/java/com/ruoyi/common/annotation/Anonymous.java)
- [SwaggerController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/tool/SwaggerController.java)
- [FileUploadUtils.java](file://ruoyi-common/src/main/java/com/ruoyi/common/utils/file/FileUploadUtils.java)
- [MimeTypeUtils.java](file://ruoyi-common/src/main/java/com/ruoyi/common/utils/file/MimeTypeUtils.java)
- [RuoYiConfig.java](file://ruoyi-common/src/main/java/com/ruoyi/common/config/RuoYiConfig.java)
- [ServerConfig.java](file://ruoyi-common/src/main/java/com/ruoyi/common/config/ServerConfig.java)
- [application.yml](file://ruoyi-admin/src/main/resources/application.yml)
- [ShiroConfig.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/config/ShiroConfig.java)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构概览](#架构概览)
5. [详细组件分析](#详细组件分析)
6. [依赖关系分析](#依赖关系分析)
7. [性能考虑](#性能考虑)
8. [故障排除指南](#故障排除指南)
9. [结论](#结论)

## 简介

RuoYi框架提供了一套完整的通用功能API，涵盖了文件上传下载、验证码生成、用户登录认证、用户注册等基础服务接口。这些接口采用RESTful设计风格，支持匿名访问特性，为前端实现通用功能提供了标准化的调用方案。

本文档详细说明了每个API的功能、参数、返回值、安全特性和使用方法，帮助开发者快速集成和使用这些通用功能。

## 项目结构

RuoYi框架的通用功能模块主要分布在以下目录结构中：

```mermaid
graph TD
A[RuoYi项目] --> B[ruoyi-admin]
A --> C[ruoyi-common]
A --> D[ruoyi-framework]
B --> E[src/main/java/com/ruoyi/web/controller]
E --> F[common]
E --> G[system]
E --> H[tool]
F --> I[CommonController.java]
G --> J[SysCaptchaController.java]
G --> K[SysLoginController.java]
G --> L[SysRegisterController.java]
H --> M[SwaggerController.java]
C --> N[src/main/java/com/ruoyi/common]
N --> O[utils/file]
N --> P[config]
N --> Q[annotation]
O --> R[FileUploadUtils.java]
O --> S[MimeTypeUtils.java]
P --> T[RuoYiConfig.java]
P --> U[ServerConfig.java]
Q --> V[Anonymous.java]
D --> W[src/main/java/com/ruoyi/framework]
W --> X[config]
W --> Y[shiro]
X --> Z[ShiroConfig.java]
```

**图表来源**
- [CommonController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/common/CommonController.java#L1-L166)
- [SysCaptchaController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysCaptchaController.java#L1-L92)
- [SysLoginController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysLoginController.java#L1-L83)
- [SysRegisterController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysRegisterController.java#L1-L47)

## 核心组件

### 文件上传下载组件
- **CommonController**: 提供通用的文件上传和下载功能
- **FileUploadUtils**: 文件上传工具类，包含文件类型验证和大小限制
- **MimeTypeUtils**: 媒体类型工具类，定义支持的文件类型

### 验证码组件
- **SysCaptchaController**: 验证码生成控制器
- **KaptchaTextCreator**: 验证码文本生成器

### 用户认证组件
- **SysLoginController**: 用户登录控制器
- **SysRegisterController**: 用户注册控制器
- **ShiroConfig**: 安全配置，包含认证过滤器

### 文档组件
- **SwaggerController**: Swagger接口文档访问控制器

**章节来源**
- [CommonController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/common/CommonController.java#L1-L166)
- [SysCaptchaController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysCaptchaController.java#L1-L92)
- [SysLoginController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysLoginController.java#L1-L83)
- [SysRegisterController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysRegisterController.java#L1-L47)

## 架构概览

RuoYi通用功能API采用分层架构设计，确保了良好的可维护性和扩展性：

```mermaid
graph TB
subgraph "表现层"
A[前端应用]
B[浏览器]
end
subgraph "控制层"
C[CommonController]
D[SysCaptchaController]
E[SysLoginController]
F[SysRegisterController]
G[SwaggerController]
end
subgraph "服务层"
H[文件上传服务]
I[验证码服务]
J[认证服务]
K[注册服务]
end
subgraph "工具层"
L[FileUploadUtils]
M[MimeTypeUtils]
N[ServerConfig]
O[RuoYiConfig]
end
subgraph "配置层"
P[ShiroConfig]
Q[Application.yml]
end
A --> C
B --> D
A --> E
A --> F
A --> G
C --> H
D --> I
E --> J
F --> K
H --> L
I --> M
J --> N
K --> O
L --> P
M --> Q
N --> P
O --> Q
```

**图表来源**
- [CommonController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/common/CommonController.java#L25-L35)
- [SysCaptchaController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysCaptchaController.java#L20-L30)
- [SysLoginController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysLoginController.java#L25-L35)
- [SysRegisterController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysRegisterController.java#L20-L30)

## 详细组件分析

### 文件上传接口

#### 单文件上传接口

**接口地址**: `/common/upload`

**请求方法**: `POST`

**请求格式**: `multipart/form-data`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| file | MultipartFile | 是 | 要上传的文件 |

**支持的文件类型**:
- 图片: `bmp`, `gif`, `jpg`, `jpeg`, `png`
- 办公文档: `doc`, `docx`, `xls`, `xlsx`, `ppt`, `pptx`
- 文本文件: `html`, `htm`, `txt`
- 压缩文件: `rar`, `zip`, `gz`, `bz2`
- 视频格式: `mp4`, `avi`, `rmvb`
- PDF文件: `pdf`

**文件大小限制**: 50MB

**返回示例**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "url": "http://localhost:80/common/upload/2024/01/01/abc_123456.jpg",
    "fileName": "/upload/2024/01/01/abc_123456.jpg",
    "newFileName": "abc_123456.jpg",
    "originalFilename": "example.jpg"
  }
}
```

#### 多文件上传接口

**接口地址**: `/common/uploads`

**请求方法**: `POST`

**请求格式**: `multipart/form-data`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| files | List<MultipartFile> | 是 | 要上传的文件列表 |

**返回示例**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "urls": "url1,url2,url3",
    "fileNames": "fileName1,fileName2,fileName3",
    "newFileNames": "newFileName1,newFileName2,newFileName3",
    "originalFilenames": "original1,original2,original3"
  }
}
```

**章节来源**
- [CommonController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/common/CommonController.java#L65-L130)
- [FileUploadUtils.java](file://ruoyi-common/src/main/java/com/ruoyi/common/utils/file/FileUploadUtils.java#L25-L35)
- [MimeTypeUtils.java](file://ruoyi-common/src/main/java/com/ruoyi/common/utils/file/MimeTypeUtils.java#L20-L45)

### 文件下载接口

#### 通用文件下载接口

**接口地址**: `/common/download`

**请求方法**: `GET`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| fileName | String | 是 | 文件名称 |
| delete | Boolean | 否 | 下载后是否删除文件，默认false |

**路径参数**: `/common/download?fileName=xxx&delete=false`

**响应**: 流式文件下载，Content-Type为`application/octet-stream`

#### 本地资源下载接口

**接口地址**: `/common/download/resource`

**请求方法**: `GET`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| resource | String | 是 | 资源路径 |

**路径参数**: `/common/download/resource?resource=/profile/upload/2024/01/01/example.jpg`

**章节来源**
- [CommonController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/common/CommonController.java#L45-L85)
- [CommonController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/common/CommonController.java#L140-L165)

### 验证码生成接口

#### 验证码获取接口

**接口地址**: `/captcha/captchaImage`

**请求方法**: `GET`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 | 默认值 |
|--------|------|------|------|--------|
| type | String | 否 | 验证码类型 | math |

**支持的验证码类型**:
- `math`: 数学运算验证码（默认）
- `char`: 字符验证码

**返回**: 验证码图片（JPEG格式）

**安全特性**: 
- 验证码有效期：即时生成即时失效
- 防止重复使用
- 支持多种验证模式

**章节来源**
- [SysCaptchaController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysCaptchaController.java#L35-L85)

### 用户登录接口

#### 登录接口

**接口地址**: `/login`

**请求方法**: `POST`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| username | String | 是 | 用户名 |
| password | String | 是 | 密码 |
| rememberMe | Boolean | 否 | 是否记住我 |

**返回示例**:
```json
{
  "code": 200,
  "msg": "操作成功"
}
```

**认证流程**:
1. 前端发送用户名密码
2. 后端验证用户名密码
3. 生成认证令牌
4. 返回成功响应

**安全特性**:
- 使用Apache Shiro进行认证
- 支持记住我功能
- 密码加密存储
- 防暴力破解

**章节来源**
- [SysLoginController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysLoginController.java#L55-L75)

### 用户注册接口

#### 注册接口

**接口地址**: `/register`

**请求方法**: `POST`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| username | String | 是 | 用户名 |
| password | String | 是 | 密码 |
| email | String | 否 | 邮箱 |
| phonenumber | String | 否 | 手机号 |

**返回示例**:
```json
{
  "code": 200,
  "msg": "操作成功"
}
```

**注册条件**:
- 系统必须开启注册功能（通过配置项`sys.account.registerUser`控制）
- 用户名唯一性验证
- 密码强度检查

**章节来源**
- [SysRegisterController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysRegisterController.java#L35-L45)

### Swagger接口文档

#### 文档访问接口

**接口地址**: `/tool/swagger`

**请求方法**: `GET`

**访问路径**: `/tool/swagger`

**功能**: 重定向到Swagger UI界面，提供API文档和测试功能

**访问地址**: `http://localhost:80/tool/swagger`

**章节来源**
- [SwaggerController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/tool/SwaggerController.java#L15-L20)

## 依赖关系分析

### 组件依赖关系图

```mermaid
graph TD
A[CommonController] --> B[FileUploadUtils]
A --> C[FileUtils]
A --> D[ServerConfig]
A --> E[RuoYiConfig]
F[SysCaptchaController] --> G[KaptchaTextCreator]
F --> H[Producer]
I[SysLoginController] --> J[ShiroConfig]
I --> K[ConfigService]
L[SysRegisterController] --> M[SysRegisterService]
L --> N[ISysConfigService]
O[SwaggerController] --> P[BaseController]
B --> Q[MimeTypeUtils]
B --> R[FileException]
S[FileUploadUtils] --> T[FileUtils]
S --> U[DateUtils]
S --> V[Seq]
W[ServerConfig] --> X[ServletUtils]
```

**图表来源**
- [CommonController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/common/CommonController.java#L1-L25)
- [SysCaptchaController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysCaptchaController.java#L1-L20)
- [SysLoginController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysLoginController.java#L1-L25)

### 安全配置依赖

```mermaid
graph LR
A[ShiroConfig] --> B[CaptchaValidateFilter]
A --> C[OnlineSessionFilter]
A --> D[KickoutSessionFilter]
A --> E[CsrfValidateFilter]
F[Anonymous注解] --> G[Shiro过滤器链]
G --> H[匿名访问URL配置]
I[PermitAllUrlProperties] --> J[动态URL配置]
```

**图表来源**
- [ShiroConfig.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/config/ShiroConfig.java#L314-L341)
- [Anonymous.java](file://ruoyi-common/src/main/java/com/ruoyi/common/annotation/Anonymous.java#L1-L20)

**章节来源**
- [ShiroConfig.java](file://ruoyi-framework/src/main/java/com/ruoyi/framework/config/ShiroConfig.java#L285-L385)

## 性能考虑

### 文件上传性能优化

1. **文件大小限制**: 默认50MB，可根据实际需求调整
2. **并发处理**: 支持多文件并发上传
3. **临时文件管理**: 自动清理上传过程中的临时文件
4. **内存优化**: 大文件采用流式处理

### 验证码性能优化

1. **缓存策略**: 验证码即时生成即时失效
2. **数学运算**: 支持数学运算提高安全性
3. **字符验证码**: 支持简单字符验证

### 认证性能优化

1. **会话管理**: 支持分布式会话
2. **记住我**: 减少重复认证
3. **并发控制**: 限制同一用户的并发会话数

## 故障排除指南

### 文件上传常见问题

**问题**: 文件上传失败
**可能原因**:
- 文件大小超过限制
- 文件类型不支持
- 磁盘空间不足

**解决方案**:
1. 检查文件大小是否超过50MB限制
2. 确认文件类型是否在支持列表中
3. 检查服务器磁盘空间

**问题**: 上传路径不存在
**解决方案**: 确保配置的上传路径存在且可写

### 验证码常见问题

**问题**: 验证码无法显示
**可能原因**:
- 验证码服务未启动
- 浏览器缓存问题
- 网络连接问题

**解决方案**:
1. 检查验证码服务状态
2. 清除浏览器缓存
3. 检查网络连接

### 认证常见问题

**问题**: 登录失败
**可能原因**:
- 用户名密码错误
- 账户被锁定
- 验证码错误

**解决方案**:
1. 确认用户名密码正确
2. 检查账户状态
3. 刷新验证码

**章节来源**
- [FileUploadUtils.java](file://ruoyi-common/src/main/java/com/ruoyi/common/utils/file/FileUploadUtils.java#L142-L176)
- [application.yml](file://ruoyi-admin/src/main/resources/application.yml#L80-L90)

## 结论

RuoYi框架的通用功能API提供了完整的基础服务接口，涵盖了文件处理、用户认证、验证码生成等核心功能。这些接口具有以下特点：

1. **标准化设计**: 采用RESTful API设计规范
2. **安全可靠**: 内置多种安全防护机制
3. **易于集成**: 提供清晰的接口文档和示例
4. **高性能**: 优化的文件处理和认证机制
5. **可扩展**: 良好的架构设计支持功能扩展

通过合理使用这些通用功能API，开发者可以快速构建稳定可靠的业务系统，减少重复开发工作，提高开发效率。

建议在实际使用中：
- 根据业务需求调整配置参数
- 实施适当的安全措施
- 定期监控和维护系统性能
- 及时更新和升级框架版本