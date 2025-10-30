# 在线你画我猜游戏设计文档

## 1. 概述

### 1.1 系统定位
在线你画我猜游戏是一个集成AI图像识别能力的互动娱乐应用。玩家在画布上自由作画,系统通过通义千问视觉大模型实时识别画作内容并给出猜测结果。

### 1.2 核心价值
- **娱乐性**: 提供趣味的人机交互绘画体验
- **智能化**: 利用AI视觉模型实现智能识别
- **独立性**: 游戏功能独立运行,可选择性集成到若依管理后台

### 1.3 技术架构选型

本系统采用混合架构方案:

| 层级 | 技术栈 | 职责 |
|------|--------|------|
| 前端应用 | Next.js 15+ + React 18+ + TypeScript | 游戏界面、画布交互 |
| 游戏后端 | Next.js API Routes (Node.js) | 游戏逻辑、AI调用 |
| 管理后台 | 若依系统 (Spring Boot + Thymeleaf) | 数据管理、统计分析 |
| AI引擎 | 通义千问视觉模型 (qwen3-vl-plus) | 图像识别 |
| 数据存储 | MySQL 5.7+ | 游戏记录持久化 |

### 1.4 系统边界

**包含功能**:
- 画布绘制与交互
- 图像实时识别
- 游戏会话管理
- 历史记录查询
- 基础数据统计

**不包含功能**:
- 多人对战模式
- 用户等级系统
- 社交分享功能
- 支付与积分体系

---

## 2. 系统架构

### 2.1 整体架构

```mermaid
graph TB
    subgraph "前端层"
        A[Next.js游戏前端]
        B[若依管理界面]
    end
    
    subgraph "应用层"
        C[Next.js API Routes]
        D[Spring Boot服务]
    end
    
    subgraph "服务层"
        E[通义千问API]
        F[文件存储服务]
    end
    
    subgraph "数据层"
        G[(MySQL数据库)]
        H[临时图片存储]
    end
    
    A -->|游戏请求| C
    B -->|管理请求| D
    C -->|图像识别| E
    C -->|保存画作| F
    C -->|记录存储| G
    D -->|数据查询| G
    F --> H
```

### 2.2 部署架构

```mermaid
graph LR
    subgraph "用户端"
        U1[玩家浏览器]
        U2[管理员浏览器]
    end
    
    subgraph "应用服务器"
        N[Next.js应用<br/>端口3000]
        R[若依后台<br/>端口8080]
    end
    
    subgraph "外部服务"
        AI[通义千问API]
    end
    
    subgraph "数据服务"
        DB[(MySQL<br/>端口3306)]
    end
    
    U1 -->|HTTPS| N
    U2 -->|HTTPS| R
    N -->|HTTPS| AI
    N -->|JDBC| DB
    R -->|JDBC| DB
```

### 2.3 模块划分

| 模块名称 | 技术实现 | 核心职责 |
|----------|----------|----------|
| 画布模块 | Next.js + Canvas API | 绘图工具、笔触控制、画布操作 |
| 识别模块 | Next.js API + OpenAI SDK | 图像处理、AI调用、结果解析 |
| 会话模块 | Next.js API + Session | 游戏状态、计时管理 |
| 存储模块 | Next.js API + File System | 图片保存、临时文件清理 |
| 管理模块 | Spring Boot + MyBatis | 数据统计、记录查询、系统配置 |

---

## 3. 前端架构设计

### 3.1 页面结构

```mermaid
graph TD
    A[首页 /] --> B[游戏主界面 /game]
    A --> C[历史记录 /history]
    A --> D[使用说明 /help]
    
    B --> B1[画布区域]
    B --> B2[工具栏]
    B --> B3[AI识别面板]
    B --> B4[控制面板]
    
    C --> C1[记录列表]
    C --> C2[画作预览]
```

### 3.2 核心组件架构

| 组件名称 | 路径 | 职责描述 |
|----------|------|----------|
| GameCanvas | /components/GameCanvas.tsx | 画布容器、事件监听、绘制引擎 |
| DrawingToolbar | /components/DrawingToolbar.tsx | 画笔工具、颜色选择、橡皮擦 |
| AIGuessPanel | /components/AIGuessPanel.tsx | 识别结果展示、思考过程流式显示 |
| ControlPanel | /components/ControlPanel.tsx | 开始/结束游戏、清空画布、提交识别 |
| HistoryList | /components/HistoryList.tsx | 历史记录列表、分页加载 |

### 3.3 状态管理策略

采用 React Hooks + Context API 进行状态管理:

```mermaid
graph TB
    subgraph "全局状态"
        GS[GameContext]
    end
    
    subgraph "状态内容"
        S1[drawingState: 绘制状态]
        S2[toolState: 工具配置]
        S3[gameSession: 游戏会话]
        S4[recognitionResult: 识别结果]
    end
    
    GS --> S1
    GS --> S2
    GS --> S3
    GS --> S4
    
    S1 --> A[isDrawing, paths]
    S2 --> B[color, brushSize, tool]
    S3 --> C[sessionId, startTime, isActive]
    S4 --> D[content, thinking, timestamp]
```

### 3.4 画布交互流程

```mermaid
sequenceDiagram
    participant U as 用户
    participant C as Canvas组件
    participant S as 状态管理
    participant A as API路由
    
    U->>C: 鼠标按下(mousedown)
    C->>S: 更新isDrawing=true
    C->>C: 记录起始坐标
    
    U->>C: 鼠标移动(mousemove)
    C->>C: 判断isDrawing状态
    C->>C: 绘制路径
    C->>S: 添加路径数据
    
    U->>C: 鼠标抬起(mouseup)
    C->>S: 更新isDrawing=false
    
    U->>C: 点击"AI猜一猜"
    C->>C: 将canvas转为base64
    C->>A: POST /api/recognize
    A-->>C: 流式返回识别结果
    C->>S: 更新recognitionResult
```

---

## 4. 后端API设计

### 4.1 Next.js API路由

| 端点路径 | HTTP方法 | 功能说明 |
|----------|----------|----------|
| /api/game/start | POST | 创建游戏会话 |
| /api/game/recognize | POST | 提交画作进行AI识别 |
| /api/game/save | POST | 保存游戏记录 |
| /api/history | GET | 查询历史记录列表 |
| /api/history/[id] | GET | 获取单条记录详情 |

### 4.2 AI识别API详细设计

**接口**: POST /api/game/recognize

**请求结构**:

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| sessionId | string | 是 | 游戏会话ID |
| imageData | string | 是 | Base64编码的画布图像 |
| enableThinking | boolean | 否 | 是否启用思考过程,默认true |

**响应方式**: Server-Sent Events (SSE) 流式响应

**响应数据结构**:

| 事件类型 | 数据字段 | 说明 |
|----------|----------|------|
| thinking | reasoning_content | 思考过程片段 |
| answer | content | 最终答案片段 |
| done | usage | Token使用统计 |
| error | message | 错误信息 |

**业务流程**:

```mermaid
sequenceDiagram
    participant F as 前端
    participant API as Next.js API
    participant FS as 文件系统
    participant AI as 通义千问API
    participant DB as 数据库
    
    F->>API: POST /api/game/recognize
    API->>API: 验证sessionId
    API->>FS: 保存base64图像为临时文件
    FS-->>API: 返回文件URL
    
    API->>AI: 调用OpenAI SDK
    Note over API,AI: 传入图像URL和prompt
    
    loop 流式响应
        AI-->>API: 返回chunk数据
        alt 思考过程
            API-->>F: 发送thinking事件
        else 答案内容
            API-->>F: 发送answer事件
        end
    end
    
    AI-->>API: 响应完成
    API->>DB: 保存识别记录
    API-->>F: 发送done事件
    API->>FS: 清理临时文件
```

### 4.3 通义千问API集成方案

**SDK选择**: 使用 `openai` npm 包的兼容模式

**配置参数**:

| 参数 | 值 | 说明 |
|------|-----|------|
| apiKey | 环境变量DASHSCOPE_API_KEY | 通义千问API密钥 |
| baseURL | https://dashscope.aliyuncs.com/compatible-mode/v1 | API端点 |
| model | qwen3-vl-plus-2025-09-23 | 视觉模型版本 |
| stream | true | 启用流式响应 |
| enable_thinking | true | 开启推理过程 |
| thinking_budget | 81920 | 最大推理Token数 |

**Prompt工程策略**:

系统将构造如下消息结构:

| 角色 | 内容类型 | 内容示例 |
|------|----------|----------|
| user | image_url | 用户绘制的画布图像URL |
| user | text | "请识别这幅画中的内容,简洁描述你看到了什么。" |

**错误处理策略**:

| 错误类型 | 处理方式 |
|----------|----------|
| API密钥无效 | 返回500错误,提示配置问题 |
| 网络超时 | 重试3次,间隔2秒 |
| 图像格式错误 | 返回400错误,提示重新绘制 |
| 限流429 | 返回429错误,建议稍后重试 |
| Token超限 | 截断思考过程,返回已有结果 |

---

## 5. 数据模型设计

### 5.1 游戏记录表

**表名**: `game_draw_record`

| 字段名 | 数据类型 | 约束 | 说明 |
|--------|----------|------|------|
| id | BIGINT | 主键,自增 | 记录ID |
| session_id | VARCHAR(64) | 唯一索引 | 会话ID(UUID) |
| image_path | VARCHAR(255) | NOT NULL | 画作存储路径 |
| ai_thinking | TEXT | 可空 | AI思考过程 |
| ai_answer | VARCHAR(500) | NOT NULL | AI识别结果 |
| token_usage | INT | 默认0 | 消耗Token数 |
| draw_duration | INT | 默认0 | 绘画时长(秒) |
| created_time | DATETIME | NOT NULL | 创建时间 |
| user_id | BIGINT | 外键,可空 | 关联用户ID(若集成若依) |
| status | TINYINT | 默认1 | 记录状态(1正常,0删除) |

**索引设计**:
- PRIMARY KEY: `id`
- UNIQUE KEY: `session_id`
- INDEX: `created_time`
- INDEX: `user_id`

### 5.2 实体关系

```mermaid
erDiagram
    GAME_DRAW_RECORD {
        BIGINT id PK
        VARCHAR session_id UK
        VARCHAR image_path
        TEXT ai_thinking
        VARCHAR ai_answer
        INT token_usage
        INT draw_duration
        DATETIME created_time
        BIGINT user_id FK
        TINYINT status
    }
    
    SYS_USER {
        BIGINT user_id PK
        VARCHAR user_name
        VARCHAR nick_name
    }
    
    GAME_DRAW_RECORD }o--|| SYS_USER : "belongs to"
```

### 5.3 数据流转

```mermaid
graph LR
    A[前端提交] --> B{Next.js API}
    B --> C[临时文件系统]
    B --> D[MySQL数据库]
    
    C --> C1[/tmp/drawings/session_id.png]
    D --> D1[game_draw_record表]
    
    E[若依后台] --> D
    E --> F[数据统计查询]
    E --> G[记录管理]
```

---

## 6. 业务流程设计

### 6.1 完整游戏流程

```mermaid
flowchart TD
    Start([玩家进入游戏页面]) --> Init[初始化画布]
    Init --> Session[创建游戏会话]
    Session --> Draw{开始绘画}
    
    Draw -->|绘制中| Tool[选择工具/颜色]
    Tool --> Draw
    
    Draw -->|完成| Submit[点击提交识别]
    Submit --> Validate{画布是否为空}
    
    Validate -->|是| Tip[提示:请先画点什么]
    Tip --> Draw
    
    Validate -->|否| Convert[转换为Base64图像]
    Convert --> Upload[上传到API]
    Upload --> AI[调用通义千问API]
    
    AI --> Stream{流式响应}
    Stream -->|思考过程| ShowThink[展示AI推理]
    Stream -->|最终答案| ShowAnswer[展示识别结果]
    
    ShowAnswer --> Save[保存游戏记录]
    Save --> Choice{玩家选择}
    
    Choice -->|再玩一次| Clear[清空画布]
    Clear --> Draw
    
    Choice -->|查看历史| History[跳转历史页面]
    Choice -->|退出| End([结束])
```

### 6.2 AI识别核心流程

```mermaid
sequenceDiagram
    participant C as Canvas画布
    participant API as Next.js API
    participant IMG as 图像处理
    participant AI as 通义千问
    participant DB as 数据库
    
    C->>API: 提交base64图像
    API->>IMG: 解析并验证图像
    IMG->>IMG: 转存为临时PNG文件
    IMG-->>API: 返回临时URL
    
    API->>AI: 构造请求消息
    Note over API,AI: 包含图像URL和识别prompt
    
    AI->>AI: 启用thinking模式
    AI-->>API: 流式返回thinking内容
    API-->>C: SSE推送思考过程
    
    AI-->>API: 流式返回answer内容  
    API-->>C: SSE推送识别结果
    
    AI-->>API: 返回token统计
    API->>DB: 保存完整记录
    API->>IMG: 将临时文件移至永久目录
    API-->>C: 发送完成信号
```

### 6.3 历史记录查询流程

```mermaid
flowchart LR
    A[用户访问历史页面] --> B[Next.js API获取列表]
    B --> C{是否登录}
    
    C -->|是| D[查询该用户记录]
    C -->|否| E[查询公开记录/本地缓存]
    
    D --> F[分页加载]
    E --> F
    
    F --> G[渲染列表]
    G --> H{用户操作}
    
    H -->|点击记录| I[获取详情]
    H -->|翻页| F
    
    I --> J[显示画作图像]
    I --> K[显示AI识别过程]
    I --> L[显示元数据]
```

---

## 7. 若依管理后台集成

### 7.1 集成策略

管理后台提供数据管理和统计分析功能,不直接参与游戏逻辑。

**集成方式**:

| 集成点 | 实现方式 | 说明 |
|--------|----------|------|
| 数据库共享 | 共用MySQL实例 | game_draw_record表与若依表在同一库 |
| 用户关联 | 外键关联 | game_draw_record.user_id → sys_user.user_id |
| 菜单入口 | 新增菜单项 | 在若依菜单管理中配置"游戏数据管理" |
| 权限控制 | 复用Shiro | 使用若依现有权限体系 |

### 7.2 管理功能模块

**新增Controller**: `com.ruoyi.web.controller.game.GameRecordController`

**提供接口**:

| 功能 | 接口路径 | 说明 |
|------|----------|------|
| 记录列表 | GET /game/record/list | 分页查询,支持时间/用户筛选 |
| 记录详情 | GET /game/record/{id} | 查看单条记录 |
| 删除记录 | DELETE /game/record/{id} | 软删除 |
| 数据统计 | GET /game/record/stats | 汇总统计 |

### 7.3 统计分析维度

| 统计项 | 计算逻辑 | 展示方式 |
|--------|----------|----------|
| 总游戏次数 | COUNT(id) | 数字面板 |
| 总Token消耗 | SUM(token_usage) | 数字面板 |
| 平均绘画时长 | AVG(draw_duration) | 数字面板 |
| 每日游戏趋势 | GROUP BY DATE(created_time) | 折线图 |
| Token消耗排行 | ORDER BY token_usage DESC LIMIT 10 | 表格 |
| 热门识别词汇 | 分词统计ai_answer | 词云图 |

### 7.4 管理页面结构

```mermaid
graph TB
    A[游戏数据管理] --> B[数据统计面板]
    A --> C[记录列表]
    A --> D[系统配置]
    
    B --> B1[今日/本周/本月统计]
    B --> B2[趋势图表]
    
    C --> C1[搜索筛选]
    C --> C2[记录表格]
    C --> C3[详情弹窗]
    
    D --> D1[API密钥配置]
    D --> D2[存储路径配置]
    D --> D3[限流参数配置]
```

---

## 8. 技术实现细节

### 8.1 画布实现方案

**技术选型**: HTML5 Canvas API

**核心功能**:

| 功能 | 实现方式 |
|------|----------|
| 笔触绘制 | lineTo + stroke 方法,监听mouse/touch事件 |
| 橡皮擦 | globalCompositeOperation = 'destination-out' |
| 颜色选择 | strokeStyle属性动态设置 |
| 线条粗细 | lineWidth属性调整 |
| 撤销操作 | 维护路径历史栈,重绘canvas |
| 清空画布 | clearRect全画布清除 |
| 导出图像 | toDataURL('image/png') 转base64 |

**性能优化策略**:

- 使用 `requestAnimationFrame` 优化绘制性能
- 对于复杂路径采用分层canvas
- 限制历史记录栈深度(最多50步)
- 图像导出时压缩质量参数设为0.8

### 8.2 图像处理流程

```mermaid
flowchart LR
    A[Canvas画布] --> B[toDataURL]
    B --> C[Base64字符串]
    C --> D{API接收}
    
    D --> E[去除data:image/png;base64,前缀]
    E --> F[Buffer.from解码]
    F --> G[写入临时文件]
    
    G --> H[上传到通义或本地存储]
    H --> I{识别完成}
    
    I -->|成功| J[移动到永久目录]
    I -->|失败| K[删除临时文件]
    
    J --> L[返回永久URL]
```

**文件存储规则**:

| 阶段 | 路径 | 命名规则 | 生命周期 |
|------|------|----------|----------|
| 临时存储 | /tmp/drawings/ | {sessionId}_temp.png | 1小时自动清理 |
| 永久存储 | /public/uploads/drawings/{YYYY}/{MM}/ | {sessionId}.png | 永久保存 |

### 8.3 流式响应实现

**技术方案**: Next.js Route Handlers + ReadableStream

**响应头配置**:

```
Content-Type: text/event-stream
Cache-Control: no-cache
Connection: keep-alive
```

**数据格式**:

```
data: {"type":"thinking","content":"我看到了..."}

data: {"type":"answer","content":"这是一只猫"}

data: {"type":"done","usage":{"total_tokens":1234}}
```

**连接管理**:

- 客户端断线自动清理资源
- 服务端30秒心跳检测
- 最大响应时间60秒超时

---

## 9. 环境配置

### 9.1 环境变量

**Next.js应用** (.env.local):

| 变量名 | 示例值 | 说明 |
|--------|--------|------|
| DASHSCOPE_API_KEY | sk-xxx | 通义千问API密钥 |
| DATABASE_URL | mysql://user:pass@localhost:3306/ruoyi | 数据库连接串 |
| UPLOAD_DIR | /public/uploads/drawings | 图片上传目录 |
| MAX_FILE_SIZE | 5242880 | 最大文件大小(5MB) |
| THINKING_BUDGET | 81920 | AI推理Token上限 |

**若依应用** (application.yml):

```
需要添加:
- 游戏模块数据源配置(复用现有数据源)
- 文件访问路径映射
- 跨域配置(允许Next.js应用访问)
```

### 9.2 依赖包

**Next.js核心依赖**:

| 包名 | 版本 | 用途 |
|------|------|------|
| next | ^15.0.0 | Next.js框架 |
| react | ^18.0.0 | React核心 |
| openai | ^4.0.0 | OpenAI SDK(兼容通义) |
| mysql2 | ^3.0.0 | MySQL客户端 |
| uuid | ^9.0.0 | 生成会话ID |

**Spring Boot扩展依赖**:

若依侧无需新增依赖,使用现有的MyBatis、Druid等组件。

---

## 10. 测试策略

### 10.1 测试层级

| 测试类型 | 测试范围 | 工具 |
|----------|----------|------|
| 单元测试 | 画布工具函数、API路由逻辑 | Jest |
| 集成测试 | API与数据库交互、AI调用流程 | Jest + Supertest |
| E2E测试 | 完整游戏流程 | Playwright |
| 性能测试 | 并发识别请求 | Artillery |

### 10.2 关键测试场景

**画布功能测试**:
- 鼠标绘制路径记录正确
- 触摸事件在移动端正常工作
- 撤销/重做功能状态一致
- 导出图像格式和尺寸符合预期

**AI识别测试**:
- 简单图形(圆形、方形)识别准确率 > 80%
- 流式响应数据完整无丢失
- 异常图像(空白、噪点)返回合理提示
- 并发10个请求无阻塞

**数据持久化测试**:
- 记录保存字段完整
- 图片文件存储成功
- 查询历史数据准确
- 软删除不影响统计

### 10.3 测试数据准备

准备以下测试图像:
- 简单几何图形(圆、三角、正方形)
- 常见物体(太阳、房子、树木)
- 动物简笔画(猫、狗、鱼)
- 复杂场景(风景、人物)

---

## 11. 安全设计

### 11.1 安全风险与防护

| 风险类型 | 防护措施 |
|----------|----------|
| API密钥泄露 | 仅在服务端存储,通过环境变量注入 |
| 恶意图片上传 | 限制文件大小、验证图像格式、扫描恶意内容 |
| 接口滥用 | IP限流(每分钟10次)、会话限流(每小时20次) |
| XSS攻击 | AI返回内容转义后渲染 |
| SQL注入 | 使用参数化查询(MyBatis预编译) |
| CSRF | Next.js自动CSRF防护 |

### 11.2 限流策略

**IP级别限流**:

| 时间窗口 | 最大请求数 | 超限响应 |
|----------|------------|----------|
| 1分钟 | 10次识别 | 429 Too Many Requests |
| 1小时 | 50次识别 | 429 Too Many Requests |

**会话级别限流**:
- 单个session最多保存20条记录
- 画布尺寸限制800x600px
- 图像文件不超过5MB

### 11.3 数据脱敏

若集成用户系统,需对以下数据脱敏:
- 历史记录中的用户昵称(仅显示首字母)
- 敏感绘制内容(涉政、暴力等)自动标记为私密

---

## 12. 可扩展性设计

### 12.1 功能扩展点

| 扩展方向 | 实现方式 |
|----------|----------|
| 多人对战模式 | 引入WebSocket,实时同步画布 |
| 题目系统 | 新增题库表,随机下发绘画主题 |
| 积分系统 | 根据AI猜对与否给予积分奖励 |
| 社交分享 | 生成画作海报,集成分享SDK |
| AI训练反馈 | 收集用户对识别结果的纠正数据 |

### 12.2 性能优化预留

**数据库优化**:
- 为 `created_time` 字段建立索引
- 历史数据归档(超过6个月的记录移至归档表)
- 读写分离(查询历史使用只读副本)

**缓存策略**:
- 热门识别结果缓存(Redis)
- CDN加速图片访问
- API响应缓存(相同图像5分钟内返回缓存结果)

**AI调用优化**:
- 批量识别(一次提交多个画作)
- 降级策略(API不可用时使用备用模型)

### 12.3 国际化支持

预留多语言支持:
- 前端UI文案使用i18n
- AI识别prompt支持多语言
- 时间格式本地化

---

## 13. 运维监控

### 13.1 监控指标

| 指标类别 | 具体指标 |
|----------|----------|
| 业务指标 | 日活跃会话数、识别成功率、平均响应时间 |
| 技术指标 | API错误率、数据库连接数、磁盘使用率 |
| 成本指标 | Token消耗总量、存储空间占用 |

### 13.2 日志记录

**日志级别与内容**:

| 级别 | 记录内容 |
|------|----------|
| INFO | 会话创建、识别请求、记录保存 |
| WARN | API限流触发、Token接近上限 |
| ERROR | AI调用失败、数据库错误、文件IO异常 |

**日志格式**:

```
[时间] [级别] [模块] [sessionId] 消息内容
示例:
[2025-01-15 10:23:45] [INFO] [RecognitionAPI] [abc-123] AI识别开始
```

### 13.3 告警机制

| 告警条件 | 通知方式 |
|----------|----------|
| API错误率 > 10% | 邮件 + 钉钉 |
| 识别响应时间 > 30s | 邮件 |
| 磁盘使用 > 80% | 钉钉 |
| 单日Token消耗超预算 | 邮件 |

**数据库优化**:
- 为 `created_time` 字段建立索引
- 历史数据归档(超过6个月的记录移至归档表)
- 读写分离(查询历史使用只读副本)

**缓存策略**:
- 热门识别结果缓存(Redis)
- CDN加速图片访问
- API响应缓存(相同图像5分钟内返回缓存结果)

**AI调用优化**:
- 批量识别(一次提交多个画作)
- 降级策略(API不可用时使用备用模型)

### 12.3 国际化支持

预留多语言支持:
- 前端UI文案使用i18n
- AI识别prompt支持多语言
- 时间格式本地化

---

## 13. 运维监控

### 13.1 监控指标

| 指标类别 | 具体指标 |
|----------|----------|
| 业务指标 | 日活跃会话数、识别成功率、平均响应时间 |
| 技术指标 | API错误率、数据库连接数、磁盘使用率 |
| 成本指标 | Token消耗总量、存储空间占用 |

### 13.2 日志记录

**日志级别与内容**:

| 级别 | 记录内容 |
|------|----------|
| INFO | 会话创建、识别请求、记录保存 |
| WARN | API限流触发、Token接近上限 |
| ERROR | AI调用失败、数据库错误、文件IO异常 |

**日志格式**:

```
[时间] [级别] [模块] [sessionId] 消息内容
示例:
[2025-01-15 10:23:45] [INFO] [RecognitionAPI] [abc-123] AI识别开始
```

### 13.3 告警机制

| 告警条件 | 通知方式 |
|----------|----------|
| API错误率 > 10% | 邮件 + 钉钉 |
| 识别响应时间 > 30s | 邮件 |
| 磁盘使用 > 80% | 钉钉 |
| 单日Token消耗超预算 | 邮件 |
### 12.2 性能优化预留
