# 文件管理API详细文档

<cite>
**本文档引用的文件**
- [CommonController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/common/CommonController.java)
- [FileUploadUtils.java](file://ruoyi-common/src/main/java/com/ruoyi/common/utils/file/FileUploadUtils.java)
- [FileTypeUtils.java](file://ruoyi-common/src/main/java/com/ruoyi/common/utils/file/FileTypeUtils.java)
- [FileUtils.java](file://ruoyi-common/src/main/java/com/ruoyi/common/utils/file/FileUtils.java)
- [MimeTypeUtils.java](file://ruoyi-common/src/main/java/com/ruoyi/common/utils/file/MimeTypeUtils.java)
- [RuoYiConfig.java](file://ruoyi-common/src/main/java/com/ruoyi/common/config/RuoYiConfig.java)
- [Anonymous.java](file://ruoyi-common/src/main/java/com/ruoyi/common/annotation/Anonymous.java)
- [AjaxResult.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/AjaxResult.java)
- [FileSizeLimitExceededException.java](file://ruoyi-common/src/main/java/com/ruoyi/common/exception/file/FileSizeLimitExceededException.java)
- [InvalidExtensionException.java](file://ruoyi-common/src/main/java/com/ruoyi/common/exception/file/InvalidExtensionException.java)
- [FileNameLengthLimitExceededException.java](file://ruoyi-common/src/main/java/com/ruoyi/common/exception/file/FileNameLengthLimitExceededException.java)
</cite>

## 目录
1. [概述](#概述)
2. [项目架构](#项目架构)
3. [核心组件分析](#核心组件分析)
4. [文件上传功能](#文件上传功能)
5. [文件下载功能](#文件下载功能)
6. [安全性设计](#安全性设计)
7. [异常处理机制](#异常处理机制)
8. [配置参数详解](#配置参数详解)
9. [调用示例](#调用示例)
10. [最佳实践](#最佳实践)

## 概述

文件管理API是RuoYi框架中的核心功能模块，提供了完整的文件上传和下载解决方案。该系统采用Spring MVC架构，支持单文件和多文件上传，具备完善的文件类型校验、大小限制、路径安全保护等特性。

### 主要特性

- **多文件上传支持**：支持单文件和批量文件上传
- **文件类型校验**：基于扩展名和MIME类型的双重校验
- **大小限制控制**：默认50MB大小限制，可自定义配置
- **路径安全保护**：防止路径穿越攻击
- **匿名访问支持**：通过@Anonymous注解允许未授权访问
- **流式响应处理**：高效处理大文件下载

## 项目架构

```mermaid
graph TB
subgraph "前端层"
A[文件上传组件]
B[文件下载链接]
end
subgraph "控制器层"
C[CommonController]
end
subgraph "服务层"
D[FileUploadUtils]
E[FileUtils]
F[FileTypeUtils]
end
subgraph "配置层"
G[RuoYiConfig]
H[ServerConfig]
end
subgraph "异常处理层"
I[FileSizeLimitExceededException]
J[InvalidExtensionException]
K[FileNameLengthLimitExceededException]
end
subgraph "存储层"
L[本地文件系统]
end
A --> C
B --> C
C --> D
C --> E
D --> F
C --> G
C --> H
D --> I
D --> J
D --> K
D --> L
```

**图表来源**
- [CommonController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/common/CommonController.java#L1-L166)
- [FileUploadUtils.java](file://ruoyi-common/src/main/java/com/ruoyi/common/utils/file/FileUploadUtils.java#L1-L232)
- [FileUtils.java](file://ruoyi-common/src/main/java/com/ruoyi/common/utils/file/FileUtils.java#L1-L292)

## 核心组件分析

### CommonController - 文件管理控制器

CommonController是文件管理功能的主要入口点，提供了三个核心接口：

```mermaid
classDiagram
class CommonController {
-Logger log
-ServerConfig serverConfig
-String FILE_DELIMETER
+fileDownload(String, Boolean, HttpServletResponse, HttpServletRequest)
+uploadFile(MultipartFile) AjaxResult
+uploadFiles(MultipartFile[]) AjaxResult
+resourceDownload(String, HttpServletRequest, HttpServletResponse)
}
class AjaxResult {
+success() AjaxResult
+error(String) AjaxResult
+put(String, Object) AjaxResult
}
class ServerConfig {
+getUrl() String
}
CommonController --> AjaxResult : "返回"
CommonController --> ServerConfig : "依赖"
```

**图表来源**
- [CommonController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/common/CommonController.java#L25-L166)
- [AjaxResult.java](file://ruoyi-common/src/main/java/com/ruoyi/common/core/domain/AjaxResult.java#L11-L226)

**章节来源**
- [CommonController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/common/CommonController.java#L25-L166)

### FileUploadUtils - 文件上传工具类

FileUploadUtils负责文件上传的核心逻辑，包括文件校验、存储路径生成和文件名处理：

```mermaid
classDiagram
class FileUploadUtils {
+long DEFAULT_MAX_SIZE
+int DEFAULT_FILE_NAME_LENGTH
-String defaultBaseDir
+upload(MultipartFile) String
+upload(String, MultipartFile) String
+upload(String, MultipartFile, String[]) String
+assertAllowed(MultipartFile, String[]) void
+getExtension(MultipartFile) String
+extractFilename(MultipartFile) String
+getAbsoluteFile(String, String) File
+getPathFileName(String, String) String
}
class MimeTypeUtils {
+String[] IMAGE_EXTENSION
+String[] DEFAULT_ALLOWED_EXTENSION
+String[] VIDEO_EXTENSION
+String[] MEDIA_EXTENSION
}
FileUploadUtils --> MimeTypeUtils : "使用"
```

**图表来源**
- [FileUploadUtils.java](file://ruoyi-common/src/main/java/com/ruoyi/common/utils/file/FileUploadUtils.java#L20-L232)
- [MimeTypeUtils.java](file://ruoyi-common/src/main/java/com/ruoyi/common/utils/file/MimeTypeUtils.java#L1-L60)

**章节来源**
- [FileUploadUtils.java](file://ruoyi-common/src/main/java/com/ruoyi/common/utils/file/FileUploadUtils.java#L20-L232)

## 文件上传功能

### 单文件上传接口

#### 接口描述
`POST /common/upload` - 单文件上传接口，支持multipart/form-data格式请求。

#### 请求参数
| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| file | MultipartFile | 是 | 待上传的文件对象 |

#### 支持的文件类型
系统支持以下文件类型：

| 类型分类 | 支持格式 | MIME类型 |
|----------|----------|----------|
| 图片文件 | bmp, gif, jpg, jpeg, png | image/* |
| 文档文件 | doc, docx, xls, xlsx, ppt, pptx, html, htm, txt | application/* |
| 压缩文件 | rar, zip, gz, bz2 | application/* |
| 视频文件 | mp4, avi, rmvb | video/* |
| 音频文件 | mp3, wav, wma, wmv, mid | audio/* |
| PDF文件 | pdf | application/pdf |

#### 文件大小限制
- **默认限制**：50MB
- **配置位置**：`FileUploadUtils.DEFAULT_MAX_SIZE`
- **异常处理**：FileSizeLimitExceededException

#### 文件名长度限制
- **默认限制**：100字符
- **配置位置**：`FileUploadUtils.DEFAULT_FILE_NAME_LENGTH`
- **异常处理**：FileNameLengthLimitExceededException

#### 上传流程图

```mermaid
flowchart TD
Start([开始上传]) --> ValidateFile["验证文件对象"]
ValidateFile --> CheckSize["检查文件大小"]
CheckSize --> SizeOK{"大小是否超限?"}
SizeOK --> |是| ThrowSizeEx["抛出FileSizeLimitExceededException"]
SizeOK --> |否| CheckName["检查文件名长度"]
CheckName --> NameOK{"文件名是否过长?"}
NameOK --> |是| ThrowNameEx["抛出FileNameLengthLimitExceededException"]
NameOK --> |否| CheckExt["检查文件扩展名"]
CheckExt --> ExtOK{"扩展名是否合法?"}
ExtOK --> |否| ThrowExtEx["抛出InvalidExtensionException"]
ExtOK --> |是| ExtractName["提取文件名"]
ExtractName --> GenPath["生成存储路径"]
GenPath --> SaveFile["保存文件"]
SaveFile --> ReturnResult["返回上传结果"]
ThrowSizeEx --> End([结束])
ThrowNameEx --> End
ThrowExtEx --> End
ReturnResult --> End
```

**图表来源**
- [FileUploadUtils.java](file://ruoyi-common/src/main/java/com/ruoyi/common/utils/file/FileUploadUtils.java#L80-L120)

### 多文件上传接口

#### 接口描述
`POST /common/uploads` - 批量文件上传接口，支持同时上传多个文件。

#### 请求参数
| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| files | List<MultipartFile> | 是 | 待上传的文件列表 |

#### 返回结构
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "urls": "文件URL列表（逗号分隔）",
    "fileNames": "原始文件名列表（逗号分隔）",
    "newFileNames": "新生成的文件名列表（逗号分隔）",
    "originalFilenames": "上传前的原始文件名列表（逗号分隔）"
  }
}
```

### 上传成功响应示例

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "url": "/profile/upload/2024/01/15/ruoyi_abc123.jpg",
    "fileName": "/profile/upload/2024/01/15/ruoyi_abc123.jpg",
    "newFileName": "ruoyi_abc123.jpg",
    "originalFilename": "example.jpg"
  }
}
```

**章节来源**
- [CommonController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/common/CommonController.java#L60-L120)
- [FileUploadUtils.java](file://ruoyi-common/src/main/java/com/ruoyi/common/utils/file/FileUploadUtils.java#L80-L150)

## 文件下载功能

### 通用下载接口

#### 接口描述
`GET /common/download` - 通用文件下载接口，支持文件名安全校验和流式响应。

#### 请求参数
| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| fileName | String | 是 | 要下载的文件名 |
| delete | Boolean | 否 | 下载后是否删除文件，默认false |

#### 安全校验机制

```mermaid
flowchart TD
Start([开始下载]) --> CheckFileName["检查文件名"]
CheckFileName --> HasDotDot{"包含..字符?"}
HasDotDot --> |是| Reject["拒绝访问"]
HasDotDot --> |否| CheckExt["检查文件扩展名"]
CheckExt --> ExtAllowed{"扩展名是否允许?"}
ExtAllowed --> |否| Reject
ExtAllowed --> |是| GenRealName["生成真实文件名"]
GenRealName --> SetHeaders["设置响应头"]
SetHeaders --> StreamFile["流式传输文件"]
StreamFile --> DeleteFlag{"需要删除文件?"}
DeleteFlag --> |是| DeleteFile["删除临时文件"]
DeleteFlag --> |否| End([结束])
DeleteFile --> End
Reject --> End
```

**图表来源**
- [FileUtils.java](file://ruoyi-common/src/main/java/com/ruoyi/common/utils/file/FileUtils.java#L100-L130)

#### Content-Disposition头设置

系统自动设置兼容不同浏览器的Content-Disposition头：

```java
// 设置附件响应头
FileUtils.setAttachmentResponseHeader(response, realFileName);

// 构建Content-Disposition值
StringBuilder contentDispositionValue = new StringBuilder();
contentDispositionValue.append("attachment; filename=")
    .append(percentEncodedFileName)
    .append(";")
    .append("filename*=")
    .append("utf-8''")
    .append(percentEncodedFileName);
```

### 资源下载接口

#### 接口描述
`GET /common/download/resource` - 本地资源下载接口，支持静态资源文件下载。

#### 请求参数
| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| resource | String | 是 | 资源文件路径 |

#### 安全特性
- **路径穿越防护**：严格检查文件路径中的".."
- **扩展名白名单**：只允许预定义的文件类型
- **相对路径限制**：确保文件位于允许的目录范围内

**章节来源**
- [CommonController.java](file://ruoyi-admin/src/main/java/com/ruoyi/web/controller/common/CommonController.java#L35-L58)
- [FileUtils.java](file://ruoyi-common/src/main/java/com/ruoyi/common/utils/file/FileUtils.java#L100-L150)

## 安全性设计

### XSS过滤与防护

系统在文件上传过程中实施多重安全防护措施：

#### 路径穿越攻击防护
```java
// 检查文件名是否包含路径穿越尝试
public static boolean checkAllowDownload(String resource) {
    // 禁止目录上跳级别
    if (StringUtils.contains(resource, "..")) {
        return false;
    }
    // 其他安全检查...
}
```

#### 文件名验证
```java
// 文件名正则表达式模式
public static String FILENAME_PATTERN = "[a-zA-Z0-9_\\-\\|\\.\\u4e00-\\u9fa5]+";

// 验证文件名合法性
public static boolean isValidFilename(String filename) {
    return filename.matches(FILENAME_PATTERN);
}
```

### 匿名访问控制

#### @Anonymous注解特性
```java
@Target({ ElementType.METHOD, ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Anonymous {
    // 允许匿名访问的标记注解
}
```

#### 安全边界控制
- **仅限文件上传下载**：匿名访问主要用于文件管理功能
- **无状态验证**：不依赖会话或认证信息
- **资源访问限制**：只能访问公共文件资源

### 文件类型安全

#### 双重校验机制
1. **扩展名校验**：基于预定义的文件扩展名列表
2. **MIME类型校验**：通过文件内容检测确定真实类型

#### 支持的安全文件类型
```java
public static final String[] DEFAULT_ALLOWED_EXTENSION = {
    // 图片
    "bmp", "gif", "jpg", "jpeg", "png",
    // 文档
    "doc", "docx", "xls", "xlsx", "ppt", "pptx", 
    "html", "htm", "txt",
    // 压缩文件
    "rar", "zip", "gz", "bz2",
    // 视频
    "mp4", "avi", "rmvb",
    // 音频
    "mp3", "wav", "wma", "wmv", "mid",
    // PDF
    "pdf"
};
```

**章节来源**
- [FileUtils.java](file://ruoyi-common/src/main/java/com/ruoyi/common/utils/file/FileUtils.java#L100-L130)
- [MimeTypeUtils.java](file://ruoyi-common/src/main/java/com/ruoyi/common/utils/file/MimeTypeUtils.java#L25-L45)
- [Anonymous.java](file://ruoyi-common/src/main/java/com/ruoyi/common/annotation/Anonymous.java#L1-L20)

## 异常处理机制

### 文件上传异常分类

```mermaid
classDiagram
class FileException {
<<abstract>>
+String message
}
class FileUploadException {
+String message
}
class FileSizeLimitExceededException {
-long defaultMaxSize
+FileSizeLimitExceededException(long)
}
class FileNameLengthLimitExceededException {
-int defaultFileNameLength
+FileNameLengthLimitExceededException(int)
}
class InvalidExtensionException {
-String[] allowedExtension
-String extension
-String filename
+InvalidImageExtensionException
+InvalidFlashExtensionException
+InvalidMediaExtensionException
+InvalidVideoExtensionException
}
FileException <|-- FileUploadException
FileUploadException <|-- FileSizeLimitExceededException
FileUploadException <|-- FileNameLengthLimitExceededException
FileUploadException <|-- InvalidExtensionException
```

**图表来源**
- [FileSizeLimitExceededException.java](file://ruoyi-common/src/main/java/com/ruoyi/common/exception/file/FileSizeLimitExceededException.java#L1-L17)
- [FileNameLengthLimitExceededException.java](file://ruoyi-common/src/main/java/com/ruoyi/common/exception/file/FileNameLengthLimitExceededException.java#L1-L17)
- [InvalidExtensionException.java](file://ruoyi-common/src/main/java/com/ruoyi/common/exception/file/InvalidExtensionException.java#L1-L81)

### 异常处理流程

```mermaid
flowchart TD
Start([文件上传开始]) --> TryCatch["try-catch块"]
TryCatch --> SizeEx{"FileSizeLimitExceededException?"}
SizeEx --> |是| SizeMsg["返回大小超限错误"]
SizeEx --> |否| NameEx{"FileNameLengthLimitExceededException?"}
NameEx --> |是| NameMsg["返回文件名过长错误"]
NameEx --> |否| ExtEx{"InvalidExtensionException?"}
ExtEx --> |是| ExtMsg["返回类型不支持错误"]
ExtEx --> |否| OtherEx["其他异常处理"]
SizeMsg --> ErrorResponse["返回错误响应"]
NameMsg --> ErrorResponse
ExtMsg --> ErrorResponse
OtherEx --> ErrorResponse
ErrorResponse --> End([结束])
```

### 常见异常响应

#### 文件大小超限
```json
{
  "code": 500,
  "msg": "upload.exceed.maxSize",
  "data": null
}
```

#### 文件类型不支持
```json
{
  "code": 500,
  "msg": "文件[example.exe]后缀[exe]不正确，请上传[bmp,gif,jpg,jpeg,png]格式",
  "data": null
}
```

#### 文件名过长
```json
{
  "code": 500,
  "msg": "upload.filename.exceed.length",
  "data": null
}
```

**章节来源**
- [FileSizeLimitExceededException.java](file://ruoyi-common/src/main/java/com/ruoyi/common/exception/file/FileSizeLimitExceededException.java#L1-L17)
- [FileNameLengthLimitExceededException.java](file://ruoyi-common/src/main/java/com/ruoyi/common/exception/file/FileNameLengthLimitExceededException.java#L1-L17)
- [InvalidExtensionException.java](file://ruoyi-common/src/main/java/com/ruoyi/common/exception/file/InvalidExtensionException.java#L1-L81)

## 配置参数详解

### 存储路径配置

#### 配置类结构
```java
public class RuoYiConfig {
    // 上传路径
    public static String getUploadPath() {
        return getProfile() + "/upload";
    }
    
    // 下载路径
    public static String getDownloadPath() {
        return getProfile() + "/download/";
    }
    
    // 导入路径
    public static String getImportPath() {
        return getProfile() + "/import";
    }
    
    // 头像路径
    public static String getAvatarPath() {
        return getProfile() + "/avatar";
    }
}
```

#### 默认存储结构
```
/profile/
├── upload/          # 文件上传目录
├── download/        # 文件下载目录  
├── import/          # 导入文件目录
└── avatar/          # 用户头像目录
```

### 文件大小限制配置

#### 默认配置值
```java
public static final long DEFAULT_MAX_SIZE = 50 * 1024 * 1024L; // 50MB
public static final int DEFAULT_FILE_NAME_LENGTH = 100; // 100字符
```

#### 配置修改方式
```java
// 在FileUploadUtils中直接修改常量值
// 或通过配置文件动态调整
```

### MIME类型配置

#### 支持的媒体类型
```java
public static final String[] IMAGE_EXTENSION = { "bmp", "gif", "jpg", "jpeg", "png" };
public static final String[] VIDEO_EXTENSION = { "mp4", "avi", "rmvb" };
public static final String[] MEDIA_EXTENSION = { "swf", "flv", "mp3", "wav", /* ... */ };
public static final String[] DEFAULT_ALLOWED_EXTENSION = { /* 所有支持的扩展名 */ };
```

**章节来源**
- [RuoYiConfig.java](file://ruoyi-common/src/main/java/com/ruoyi/common/config/RuoYiConfig.java#L80-L125)
- [FileUploadUtils.java](file://ruoyi-common/src/main/java/com/ruoyi/common/utils/file/FileUploadUtils.java#L25-L35)
- [MimeTypeUtils.java](file://ruoyi-common/src/main/java/com/ruoyi/common/utils/file/MimeTypeUtils.java#L25-L45)

## 调用示例

### 成功上传示例

#### 单文件上传
```javascript
// 使用FormData对象
const formData = new FormData();
formData.append('file', fileInput.files[0]);

fetch('/common/upload', {
    method: 'POST',
    body: formData
})
.then(response => response.json())
.then(data => {
    console.log('上传成功:', data.data.url);
    console.log('文件名:', data.data.newFileName);
});
```

#### 多文件上传
```javascript
// 批量选择文件
const files = Array.from(fileInput.files);
const formData = new FormData();

files.forEach((file, index) => {
    formData.append(`files[${index}]`, file);
});

fetch('/common/uploads', {
    method: 'POST',
    body: formData
})
.then(response => response.json())
.then(data => {
    const urls = data.data.urls.split(',');
    const fileNames = data.data.fileNames.split(',');
    console.log('上传完成:', urls);
});
```

### 错误处理示例

#### 文件大小超限
```json
{
  "code": 500,
  "msg": "upload.exceed.maxSize",
  "data": null
}
```

#### 文件类型不支持
```json
{
  "code": 500,
  "msg": "文件[script.exe]后缀[exe]不正确，请上传[bmp,gif,jpg,jpeg,png]格式",
  "data": null
}
```

#### 文件名过长
```json
{
  "code": 500,
  "msg": "upload.filename.exceed.length",
  "data": null
}
```

### 文件下载示例

#### 通用下载
```javascript
// 直接访问下载链接
window.location.href = `/common/download?fileName=${encodeURIComponent('example.jpg')}`;

// 带删除标志的下载
window.location.href = `/common/download?fileName=${encodeURIComponent('temp.pdf')}&delete=true`;
```

#### 资源下载
```javascript
// 访问静态资源
window.location.href = `/common/download/resource?resource=${encodeURIComponent('static/css/style.css')}`;
```

## 最佳实践

### 前端集成建议

#### 文件上传组件
1. **进度显示**：使用XMLHttpRequest的progress事件显示上传进度
2. **文件预览**：支持图片文件的实时预览
3. **拖拽上传**：实现拖拽区域，提升用户体验
4. **批量上传**：支持多文件同时选择和上传

#### 错误处理策略
1. **用户友好提示**：将技术性错误信息转换为用户可理解的提示
2. **重试机制**：对于网络异常导致的上传失败，提供重试按钮
3. **文件大小提醒**：在用户选择文件时预先检查文件大小

### 后端优化建议

#### 性能优化
1. **异步处理**：对于大文件上传，考虑使用异步处理机制
2. **缓存策略**：对频繁访问的文件建立适当的缓存机制
3. **压缩传输**：对文本文件启用gzip压缩

#### 安全加固
1. **文件扫描**：集成病毒扫描服务，防止恶意文件上传
2. **访问日志**：记录所有文件访问行为，便于审计
3. **定期清理**：建立临时文件清理机制，避免磁盘空间耗尽

### 部署注意事项

#### 系统要求
- **磁盘空间**：根据预期的文件存储需求预留足够的磁盘空间
- **内存配置**：合理配置JVM内存，特别是大文件上传时的堆内存
- **并发控制**：根据服务器性能设置合理的并发上传限制

#### 监控指标
- **上传成功率**：监控文件上传的成功率和失败原因
- **存储使用率**：定期检查文件存储空间的使用情况
- **响应时间**：监控文件上传和下载的平均响应时间

通过遵循这些最佳实践，可以确保文件管理API在生产环境中的稳定运行和良好的用户体验。