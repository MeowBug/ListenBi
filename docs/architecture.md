# ListenBi 架构说明

## 1. 架构目标

当前架构需要同时满足两个目标：

1. 现在能支撑一个简单可用的 Android 应用
2. 未来可以平滑演进成更完整的听书播放产品

最重要的质量目标包括：

1. 状态流清晰
2. 播放逻辑独立
3. 进度与书签可本地持久化
4. 远端内容与本地业务模型边界明确

## 2. 推荐的高层分层

### 2.1 UI 层

职责：

1. 渲染页面
2. 收集 ViewModel 提供的状态
3. 上抛用户操作事件

典型组成：

1. Screen
2. Route
3. UI State
4. 可复用 Compose 组件

### 2.2 展示层

职责：

1. 将仓库或用例层数据整理为 UI 状态
2. 协调页面动作
3. 通过 `StateFlow` 暴露状态

典型组成：

1. `ViewModel`
2. 事件处理逻辑
3. 状态映射或 reducer

### 2.3 数据层

职责：

1. 调用远端接口
2. 读写本地数据库
3. 管理 DTO、Entity、业务模型之间的映射

典型组成：

1. Repository
2. 远端数据源
3. 本地数据源
4. Room DAO 与 Entity

### 2.4 播放层

职责：

1. 管理播放器实例与生命周期
2. 协调音频播放会话行为
3. 向 UI 提供播放状态
4. 定期同步和保存播放进度

典型组成：

1. Player Manager / Controller
2. Media3 Player 封装
3. MediaSession / Service 集成
4. 进度同步组件

## 3. 核心数据边界

### 3.1 远端内容模型

表示来自 Bilibili 的原始数据，例如：

1. 收藏夹
2. 收藏项
3. 播放资源元信息

这类模型不能直接等同于本地业务对象。

### 3.2 本地业务模型

表示 ListenBi 自己定义并持久化的业务概念，例如：

1. 听书条目
2. 听书系列
3. 播放进度
4. 书签

这些模型应尽量稳定，不应因为远端接口结构小变动而大面积连锁修改。

## 4. 建议的包结构演进方向

在项目规模还小的时候，先按 feature + 责任分包即可。

示例方向：

1. `app.cat.listen.ui.home`
2. `app.cat.listen.ui.favorites`
3. `app.cat.listen.ui.library`
4. `app.cat.listen.ui.player`
5. `app.cat.listen.data.remote`
6. `app.cat.listen.data.local`
7. `app.cat.listen.data.repository`
8. `app.cat.listen.player`

只有当单模块内边界已经明显痛苦时，再考虑升级为独立模块。

### 4.1 当前骨架版的实际落地边界

当前仓库的第一轮实现采用“可运行功能骨架版”策略，先冻结以下边界：

1. `ui/navigation` 负责应用入口、路由和底部导航
2. `ui/home`、`ui/favorites`、`ui/library`、`ui/player`、`ui/settings` 负责页面与 ViewModel
3. `data/model` 放本地业务模型，不让 UI 直接依赖远端结构
4. `data/repository` 放仓库接口
5. `data/fake` 放用于页面打通的假实现
6. `data/local` 放最小本地持久化实现
7. `player` 放播放器接口和骨架实现

这一阶段远端 Bilibili 仍保留假实现，但本地基础设施已经开始接入：

1. `Room` 负责持久化听书条目、播放进度和书签
2. `Hilt` 负责组织 Repository、DAO、播放器控制器和 ViewModel 依赖
3. `Media3 + ExoPlayer` 作为播放层基础依赖接入 `PlayerController`

当前仍不解析真实 Bilibili 音频流，播放控制器只先承接页面状态、进度跳转和后续媒体源接入边界。

## 5. 核心流程

### 5.1 收藏夹读取流程

1. 用户打开收藏夹页面
2. ViewModel 调用 Repository
3. Repository 访问远端数据源
4. UI 渲染加载、成功或失败状态

### 5.2 开始播放流程

1. 用户选择某个听书内容
2. ViewModel 请求播放层准备资源
3. 当前阶段由假远端内容生成本地听书条目
4. 播放层通过 `PlayerController` 更新当前播放状态
5. 后续真实接入时再在播放层解析可播放音频源并交给 Media3 播放
6. UI 展示当前进度与控制信息

### 5.3 进度恢复流程

1. 用户重新打开某个听书条目
2. 应优先读取本地进度
3. 播放从上次位置附近恢复
4. 播放过程中持续写回进度

### 5.4 书签流程

1. 用户在播放过程中创建书签
2. 记录当前播放位置
3. 将书签保存到本地
4. 书签列表可用于跳转回对应位置

## 6. 架构警戒线

1. 不要让 Composable 持有长生命周期播放逻辑
2. 不要让 UI 直接依赖远端 DTO
3. 不要把书签和进度逻辑混进底层原始播放器封装
4. 不要把远端接口可用性当成续播状态的唯一来源
