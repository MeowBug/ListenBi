# ListenBi 仓库协作说明

## 项目概述

ListenBi 是一个 Android 听书应用，核心目标是将用户在 Bilibili 收藏夹中的内容转化为“以音频收听为主”的使用体验。

产品方向聚焦于：

1. 浏览 Bilibili 收藏夹内容
2. 识别和管理适合听书的长音频/长视频内容
3. 只播放音频，不强调视频观看
4. 本地保存播放进度与书签

当前仓库状态：

1. Android 项目，语言为 `Kotlin`
2. UI 基于 `Jetpack Compose`
3. 当前为单模块 `:app` 工程
4. 包名当前为 `app.cat.listen`
5. 项目仍处于早期骨架阶段，优先进行小步、清晰、可解释的改动

## 产品方向

第一阶段应严格聚焦以下能力：

1. 导入并浏览 Bilibili 收藏夹
2. 将适合听的收藏内容标记为“听书条目”
3. 从视频内容中提取并播放音频流
4. 为单视频、多 P 视频、系列内容保存播放进度
5. 添加、查看和跳转书签

早期阶段不要扩展到无关的社交、社区或推荐功能。

## 默认技术栈

除非有明确理由，否则默认采用以下技术路线：

1. `Kotlin`
2. `Jetpack Compose`
3. `Material 3`
4. `Navigation Compose`
5. `ViewModel + StateFlow`
6. `Repository` 模式的数据层
7. `Room` 存储结构化本地数据
8. `DataStore` 存储轻量配置
9. `Retrofit + OkHttp + Kotlinx Serialization` 处理接口访问
10. `Media3 + ExoPlayer + MediaSessionService` 处理播放能力
11. `Hilt` 处理依赖注入

## 工作规则

### 架构

1. UI 状态保持单向流动：`UI -> ViewModel -> state -> UI`
2. 业务规则不要写进 Composable
3. 播放逻辑必须和页面 UI 解耦
4. Bilibili 接口模型与本地业务模型必须分层处理
5. 优先保持文件职责单一、体量可控

### UI

1. 界面风格保持简洁、克制、工具化
2. 优先使用官方 `Material 3` 组件，不默认引入第三方 UI 套件
3. 未经明确要求，不引入花哨动效或装饰性复杂视觉
4. 优先优化单手操作与播放控制可读性

### 数据与播放

1. 播放进度和书签属于应用本地数据
2. Bilibili 远端数据视为外部可刷新数据，不作为唯一持久状态来源
3. 播放能力设计时要预留后台播放方向，即使第一版先做前台播放
4. 设计模型时必须考虑：
   - 单视频
   - 多 P 视频
   - 多视频组成的听书系列

### 安全与合规

1. 不要把本项目描述成 Bilibili 官方产品
2. 所有文档和用户可见文案都要明确这是第三方工具
3. 禁止提交 Cookie、Token、用户隐私标识或抓取到的私有接口数据
4. 开发者本地敏感配置必须放在忽略文件或本地配置中

## 仓库约定

### 目录意图

当前重要路径：

1. `app/src/main/java/app/cat/listen/`
2. `app/src/main/res/`
3. `docs/`
4. `gradle/libs.versions.toml`

建议后续代码组织方向：

1. `ui/`：页面与纯 UI 状态
2. `data/`：仓库、DTO、持久化、远端数据源
3. `domain/`：复杂度上来后再引入的核心业务模型与用例
4. `player/`：播放编排、会话与服务集成

### 依赖管理

1. 优先通过 `gradle/libs.versions.toml` 管理版本
2. 避免引入职责重复的库
3. 除非任务明确要求，否则优先使用稳定版本

### 命名

1. 页面 Composable 使用明确名称，例如 `FavoritesScreen`、`PlayerScreen`
2. ViewModel 类名必须以 `ViewModel` 结尾
3. Repository 接口命名应体现业务意图，不要暴露实现细节
4. Room 的 Entity、DAO、本地模型要与 API DTO 明确区分

## 开发命令

在仓库根目录执行：

1. `./gradlew assembleDebug`
2. `./gradlew testDebugUnitTest`
3. `./gradlew connectedDebugAndroidTest`
4. `./gradlew lint`

验证时使用“能覆盖当前改动的最小命令”。如果只是文档改动，可以不运行构建或测试。

## 文档规则

1. 项目相关文档统一放在 `docs/`
2. 当产品范围、架构方向或协作规则变化时，同步更新文档
3. 文档优先记录“决策与约束”，避免空泛描述
4. 临时性结论必须明确标注为暂定

## 变更策略

针对当前早期项目阶段：

1. 优先小步提交
2. 不要随意重命名包名或 `applicationId`
3. 在没有真实边界压力前，不要过早拆成多模块
4. 如果改动影响架构，应同步更新 `docs/architecture.md` 和 `docs/development-rules.md`

## Agent 临时工作目录

Agent 在仓库内生成的一次性脚本、临时运行文件和中间结果统一放在根目录的 `.agent-tmp/`。Git 忽略该目录。开始使用时可执行 `mkdir -p .agent-tmp`，任务完成后清理本次生成且无需保留的文件。长期维护的脚本应纳入版本管理。

## Android 开发 Skill

涉及 Compose 页面、Material 3 主题或 Android 设备验证时，使用项目入口 `$listenbi-android`，按任务选择上游 Skill。入口位于 `.agents/skills/listenbi-android/SKILL.md`，使用与更新方式见 [Android Agent Skills 指南](docs/android-agent-skills.md)。
