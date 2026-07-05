# ListenBi 技术选型说明

## 1. 当前技术基线

ListenBi 当前以 Android 原生技术栈为主，核心选择如下：

1. `Kotlin`
2. `Jetpack Compose`
3. `Material 3`
4. `Navigation Compose`
5. `ViewModel + StateFlow`
6. `Hilt`
7. `Retrofit + OkHttp + Kotlinx Serialization`
8. `Room`
9. `DataStore`
10. `Media3 + ExoPlayer + MediaSessionService`
11. `Coil`
12. `ZXing Core`

## 2. 选型理由

### 2.1 Kotlin

Kotlin 是当前 Android 项目的默认语言，适合与协程、Flow、Compose 和 Jetpack 体系配合。

### 2.2 Compose + Material 3

这套组合适合 ListenBi 当前的产品形态：

1. 页面数量有限但状态交互较多
2. 播放页和列表页需要高频迭代
3. 整体设计目标偏简洁和工具化

### 2.3 Navigation Compose

当前项目采用三栏底部导航加独立播放页的结构，Navigation Compose 足以覆盖现有导航复杂度，并保持页面跳转逻辑集中。

### 2.4 ViewModel + StateFlow

当前页面都以状态驱动渲染为主，使用 `ViewModel + StateFlow` 可以保证：

1. 页面状态可预测
2. 生命周期友好
3. 与 Compose 生态天然匹配

### 2.5 Retrofit + OkHttp + Kotlinx Serialization

这组技术用于承载 Bilibili 远端访问能力，适合处理：

1. API 声明
2. Cookie 注入
3. WBI 签名
4. DTO 解析
5. 统一错误处理

### 2.6 Room + DataStore

当前本地数据分工明确：

1. `Room` 负责听书条目、播放进度、书签
2. `DataStore` 负责登录态轻量信息、后台播放开关、主题模式、收藏夹筛选

### 2.7 Media3 + ExoPlayer + MediaSessionService

ListenBi 本质上是一个音频播放工具，因此播放基础设施是核心依赖。

当前这套组合负责：

1. 音频流播放
2. 播放状态暴露
3. 后台媒体会话
4. 后续系统媒体控制扩展

### 2.8 Hilt

当前项目已经引入远端数据源、本地存储、播放器和服务对象，Hilt 能保持装配关系清晰，避免手写依赖管理继续膨胀。

## 3. 当前仓库内的实际落地

当前技术选型已经真实落地到以下能力：

1. Compose 页面和主题系统
2. Hilt 依赖注入
3. Room 本地数据库
4. DataStore 偏好与配置
5. Retrofit / OkHttp 远端接口层
6. Media3 / ExoPlayer 播放链路
7. Coil 封面加载
8. ZXing 二维码生成

## 4. 当前不优先引入的方向

为保持项目克制，当前不优先引入：

1. 第三方大型 UI 套件
2. 额外状态管理框架
3. 职责重复的网络或图片库
4. 提前多模块拆分
5. 与当前需求不匹配的复杂离线方案

## 5. 依赖管理约定

1. 版本统一优先放在 `gradle/libs.versions.toml`
2. 新增依赖前先确认是否与现有职责重叠
3. 修改 Gradle 插件或依赖版本前，应预期需要重新刷新或下载依赖
4. 与 Bilibili 接口兼容相关的改动优先控制在远端和播放边界内
