# ListenBi 架构说明

## 1. 架构目标

当前架构需要同时满足两件事：

1. 支撑一个已经可运行的真实 Android 应用
2. 在不拆模块的前提下保持边界清晰，便于后续迭代

当前最重要的质量目标是：

1. UI 状态流清晰
2. 远端数据、本地业务模型和本地持久化分层
3. 播放逻辑独立于页面
4. 外部接口变化尽量收敛在 `data.remote` 和 `player`

## 2. 当前高层结构

### 2.1 UI 层

主要位于：

1. `ui/navigation`
2. `ui/home`
3. `ui/favorites`
4. `ui/player`
5. `ui/settings`

职责：

1. 渲染页面
2. 收集 ViewModel 状态
3. 分发用户交互事件

### 2.2 展示层

当前主要由各页面 `ViewModel` 组成。

职责：

1. 组织页面状态
2. 调用仓库和播放协调器
3. 维护用户动作对应的状态流转

当前状态管理基线是 `ViewModel + StateFlow`。

### 2.3 数据层

主要位于：

1. `data/model`
2. `data/repository`
3. `data/local`
4. `data/remote`
5. `data/preferences`

职责：

1. 管理远端接口调用
2. 管理本地持久化
3. 管理 DTO、Entity 和本地业务模型映射
4. 管理轻量配置和偏好

### 2.4 播放层

主要位于 `player/`。

职责：

1. 解析听书条目的可播放音频源
2. 驱动 Media3 / ExoPlayer
3. 协调播放状态、续播和进度落库
4. 提供后台播放会话入口

## 3. 当前关键边界

### 3.1 导航边界

当前底栏只保留三个入口：

1. 书架
2. 收藏夹
3. 我的

播放器使用独立详情路由。收藏夹和「我的」在存在有效播放会话时显示迷你播放条，打开播放器依旧进入同一条路由。书架以「继续收听」承载同一会话。导航层复用 Activity 作用域的 `HomeViewModel` 渲染书架和迷你条，迷你条和全屏播放器的播放／暂停都通过 `ListeningSessionCoordinator`。离开播放器时先应用后台播放偏好并保存进度，再返回上一页。

### 3.2 远端边界

`data.remote` 负责所有 Bilibili 外部依赖相关逻辑，包括：

1. API 定义
2. DTO
3. WBI 签名
4. Cookie 注入
5. 扫码登录
6. 远端错误转换

页面层和本地存储层不能直接依赖远端 DTO。

### 3.3 本地业务模型边界

`data/model` 中的模型用于表达 ListenBi 自己的稳定业务概念，例如：

1. `ListenItem`
2. `FavoriteCollection`
3. `FavoriteItem`
4. `PlaybackProgress`
5. `PlaybackBookmark`
6. `NowPlayingItem`

这些模型不应随着远端接口字段微调而大面积波动。

### 3.4 本地持久化边界

当前本地状态分两类：

1. `Room`
   保存听书条目、播放进度和书签等结构化数据。
2. `DataStore`
   保存后台播放开关、主题模式、收藏夹筛选和登录相关轻量数据。

续播状态和书签以本地数据为准，不依赖 Bilibili 官方历史记录。

### 3.5 播放边界

当前播放链路的核心角色包括：

1. `PlaybackSourceResolver`
2. `BilibiliPlaybackSourceResolver`
3. `PlayerController`
4. `Media3PlayerController`
5. `ListeningSessionCoordinator`
6. `ListenBiPlaybackService`

播放完成事件和切换 P 的播放器命令必须回到 Media3 所属的主线程执行。`ListeningSessionCoordinator`
负责串行化切书、切 P 和自动续播操作；播放进度以 `listenItemId + segmentIndex + positionMs`
为归属保存，切换书籍前先落库当前书籍的最新状态，避免不同书籍共享或覆盖进度。

其中：

1. `PlaybackSourceResolver` 负责把听书条目解析为可播放音频源
2. `PlayerController` 负责播放器控制与状态暴露
3. `ListeningSessionCoordinator` 负责把播放源解析、续播、落库和会话动作串起来
4. `ListenBiPlaybackService` 负责后台 `MediaSessionService` 会话

## 4. 当前核心数据流

### 4.1 收藏夹读取

1. `FavoritesViewModel` 请求 `FavoritesRepository`
2. `FavoritesRepository` 调用 `data.remote`
3. 远端 DTO 被映射为本地 `FavoriteCollection` / `FavoriteItem`
4. UI 渲染收藏夹或收藏项列表

### 4.2 从收藏夹开始播放

1. 用户在收藏夹页点击收藏项
2. `FavoritesViewModel` 先把收藏项加入本地书架
3. `ListeningSessionCoordinator` 接管播放
4. `BilibiliPlaybackSourceResolver` 解析真实音频流
5. `PlayerController` 驱动 Media3 播放

### 4.3 书架条目播放

1. 书架优先把当前会话放入「继续收听」，其次使用最近写入的本地播放进度。
2. 点击条目主体或「继续收听」时，`HomeViewModel` 调用播放协调器。会话准备后跳转播放器，失败时在书架反馈。
3. 列表右侧按钮可在书架直接播放或暂停。

### 4.4 续播和书签

1. 播放过程中播放器状态持续更新
2. 关键时机保存本地播放进度
3. 书签始终保存在 Room
4. 重新打开条目时优先读取本地续播信息

## 5. 当前包结构意图

项目使用单模块 `:app`，应用包名为 `app.cat.listen`。当前目录如下，省略 Gradle 生成目录。

```text
ListenBi/
├── app/
│   └── src/
│       ├── main/
│       │   ├── java/app/cat/listen/
│       │   │   ├── ui/          书架、收藏夹、播放器、设置、导航与主题
│       │   │   ├── data/        model、repository、remote、local、preferences
│       │   │   ├── player/      播放控制、会话、音源解析与后台服务
│       │   │   └── di/          Hilt 依赖装配
│       │   ├── res/            Android 资源
│       │   └── AndroidManifest.xml
│       ├── test/               JVM 单测及测试替身，包路径与主代码对应
│       └── androidTest/        设备端测试
├── docs/                      产品、架构、计划与开发规则
└── gradle/                    版本目录和 Wrapper
```

播放器的 `PlayerScreen` 随页面生命周期订阅 `PlayerViewModel.state`，并把导航和用户事件传给可独立预览的 `PlayerContent`。ViewModel 汇总播放快照、分 P、倍速设置和书签，处理笔记保存以及切换分 P 或跳转书签的结果。页面内容持有弹层的显示状态，主控区持有拖动期间的临时进度。手势结束后，主控区发送一次跳转请求，由 ViewModel 通过播放层更新并保存进度。

播放器专属组件留在 `ui/player`。Media3 控制器通过播放快照公开缓冲和播放错误，媒体会话继续由 `ListenBiPlaybackService` 管理。

## 6. 架构警戒线

1. 不在 Composable 中写长生命周期播放逻辑
2. 不让 UI 直接依赖远端 DTO
3. 不把 Cookie、WBI 或接口兼容逻辑散落到页面层
4. 不把本地进度和书签依赖在远端状态上
5. 不把敏感用户数据写入仓库、文档或测试数据

## 7. UI 主题迁移

全局主题由 `ui/theme` 管理。书架、收藏夹、播放器与个人页把状态接入和内容渲染分开，使用固定数据预览界面状态。详见 [Material You 主题迁移方案](material-you-migration.md)。
