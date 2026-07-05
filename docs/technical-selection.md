# ListenBi 技术选型说明

## 1. 推荐技术栈

当前项目推荐采用以下 Android 技术栈：

1. `Kotlin`
2. `Jetpack Compose`
3. `Material 3`
4. `Navigation Compose`
5. `ViewModel + StateFlow`
6. `Retrofit + OkHttp + Kotlinx Serialization`
7. `Room + DataStore`
8. `Media3 + ExoPlayer + MediaSessionService`
9. `Hilt`
10. `Paging 3`

## 2. 为什么这套技术栈适合 ListenBi

### 2.1 Kotlin

Kotlin 是现代 Android 开发的默认选择，与协程、Flow、Compose 以及当前 Jetpack 生态天然一致。

### 2.2 Jetpack Compose

Compose 很适合本项目这类：

1. 页面结构清晰的应用
2. 状态驱动渲染
3. 需要快速迭代播放页和列表页
4. 后续可能做自适应布局的场景

### 2.3 Material 3

Material 3 足以支撑本项目“简洁、工具化”的界面方向，可以减少引入额外 UI 库的必要性，并保持整体风格统一。

### 2.4 Media3

Media3 是本项目的核心基础设施之一，因为 ListenBi 本质上是一个播放产品，而不只是一个内容浏览器。

它适合承载：

1. 音频播放
2. 媒体会话
3. 后台播放
4. 未来系统级媒体控制接入

### 2.5 Room 与 DataStore

建议职责划分：

1. `Room`：存储听书条目、播放进度、书签、缓存等结构化数据
2. `DataStore`：存储倍速、自动播放、最近使用配置等轻量偏好

### 2.6 Retrofit 与 OkHttp

这一组合适合对接外部接口，并处理以下问题：

1. Cookie 注入
2. 登录态透传
3. 签名逻辑
4. 日志与重试策略

### 2.7 Hilt

Hilt 是更稳妥的依赖注入方案，因为项目很可能会逐步引入：

1. Repository
2. DAO
3. Service
4. PlayerManager
5. 网络拦截器

## 3. 早期不建议引入的方向

为保持项目稳定，早期应避免：

1. 过重的第三方 UI 套件
2. 多套职责重复的网络或图片库
3. 与 Compose 状态模型冲突的自定义状态管理框架
4. 过早进行多模块拆分

## 4. 当前仓库基线

当前项目已经具备：

1. Kotlin
2. Compose
3. Material 3
4. Gradle Kotlin DSL 工程结构
5. Navigation Compose
6. Hilt
7. Room
8. DataStore
9. Retrofit + OkHttp + Kotlinx Serialization
10. Media3 + ExoPlayer
11. Coil Compose
12. ZXing Core

当前新增依赖的职责：

1. `Retrofit + OkHttp`：访问 Bilibili API、注入 Cookie 与通用请求头
2. `kotlinx.serialization`：解析 Bilibili DTO
3. `Room`：保存听书条目、播放进度和书签
4. `DataStore`：保存 Cookie、后台播放偏好和收藏夹筛选配置
5. `Media3 + ExoPlayer`：播放真实 DASH 音频流
6. `Coil`：展示收藏项与播放页封面
7. `ZXing Core`：在设置页将 Bilibili 扫码登录 URL 生成为二维码位图

## 5. 实际落地建议

项目前期应保持克制：

1. 在功能边界没有足够明确前，先维持单模块
2. 只为当前里程碑引入必要依赖
3. 从一开始就把播放架构边界设计清楚
4. Bilibili 接口兼容逻辑集中在 `data.remote` 和播放源解析层
5. 不为 UI 便利绕过 Repository、DataSource 或 PlayerController 边界
