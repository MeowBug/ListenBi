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

### 4.1 当前一期实现的实际落地边界

当前仓库已经从“可运行功能骨架版”推进到“真实 Bilibili API + 真实音频播放”的一期最小闭环。当前冻结以下边界：

1. `ui/navigation` 负责应用入口、路由和底部导航
2. `ui/home`、`ui/favorites`、`ui/library`、`ui/player`、`ui/settings` 负责页面与 ViewModel
3. `data/model` 放本地业务模型，不让 UI 直接依赖远端结构
4. `data/repository` 放仓库接口
5. `data/fake` 仅保留为测试、预览或无登录态调试用的替代实现
6. `data/local` 放最小本地持久化实现
7. `data.remote` 放 Bilibili API、DTO、Cookie、WBI 签名和错误转换
8. `player` 放播放器接口、Media3 实现、播放源解析和会话编排

当前已接入的基础设施：

1. `Room` 负责持久化听书条目、播放进度和书签
2. `Hilt` 负责组织 Repository、DAO、播放器控制器和 ViewModel 依赖
3. `Media3 + ExoPlayer` 作为播放层基础依赖接入 `PlayerController`
4. `Retrofit + OkHttp + Kotlinx Serialization` 负责 Bilibili API 调用与 DTO 解析
5. `DataStore` 负责 Cookie 与后台播放偏好
6. `Coil` 负责展示收藏项和播放页封面

### 4.2 真实 Bilibili API 接入边界

真实远端能力集中放在 `data.remote`：

1. `BilibiliApiService` 只声明 HTTP 接口
2. `RetrofitBilibiliRemoteDataSource` 负责接口调用、WBI 参数签名和错误转换
3. `BilibiliFavoritesRepository` 负责把远端收藏夹 DTO 映射为本地 `FavoriteCollection` 与 `FavoriteItem`
4. `BilibiliPlaybackSourceResolver` 负责根据 `bvid/aid/cid` 解析可播放音频流
5. UI 和播放器层不得直接依赖 Bilibili DTO

登录态通过设置页手动输入 Cookie，并使用 DataStore 本地保存。Cookie 只在请求拦截器和播放源请求头中使用，不得写死进源码、文档示例或测试数据。

播放源解析采用最小可用策略：

1. 收藏项保留 `bvid/aid`
2. 播放前请求视频详情获取分 P `cid`
3. 请求播放地址时优先选择 DASH audio 中带宽最高的音频流
4. 将音频 URL 和必要请求头交给 Media3/ExoPlayer
5. 多 P 当前支持按本地进度中的 `segmentIndex` 恢复，也支持在播放页通过弹窗列表手动选择分 P
6. 单个分 P 播放结束后会自动继续下一 P，最后一 P 结束时保存当前进度并停止自动切换

Bilibili 接口属于外部非官方依赖，字段、签名和访问限制都可能变化。所有这类变化必须控制在 `data.remote` 和 `player` 的播放源解析边界内。

### 4.3 播放与本地状态边界

播放层当前由三类对象协作：

1. `PlaybackSourceResolver`：把听书条目解析为可播放音频源
2. `PlayerController`：封装 Media3/ExoPlayer，暴露播放状态、跳转和暂停继续动作
3. `ListeningSessionCoordinator`：协调播放源解析、进度读取、进度保存和本地听书库写入

后台播放通知约定：

1. 后台播放通知基于 Media3 `MediaSessionService`，不自建独立通知体系
2. `ListenBiPlaybackService` 持有与 UI 共用的 `ExoPlayer` 对应的 `MediaSession`
3. 通知展示当前听书条目的标题、作者/副标题、封面和播放状态
4. 通知按钮第一版固定为后退 30 秒、播放/暂停、前进 30 秒
5. 点击通知主体应打开应用并导航到播放页
6. 这是 ListenBi 本地播放器体验，不代表 Bilibili 官方播放入口

本地状态约定：

1. 播放进度和书签以 Room 为准，不依赖 Bilibili 历史记录
2. 正在播放中的实时位置以 `PlayerController.state` 为准
3. 后台播放开启时，重新进入播放页不能用旧持久化进度覆盖当前实时进度
4. 后台播放关闭时，离开播放页应暂停并保存当前进度
5. 应用 `onStop/onDestroy` 时尝试保存当前播放进度

### 4.4 UI 交互边界

当前主要 UI 约定：

1. 收藏夹页采用两级结构：收藏夹列表 -> 收藏夹内容列表
2. 首页采用单一书架，按最近播放优先排序，不再拆成正在听、近期听、可继续等多个区域
3. 首页条目点击主体进入播放页，右侧播放按钮只负责播放/暂停
4. 首页条目长按展开编辑操作，滑动列表或点击其它区域时应收起展开状态
5. 首页仅对当前正在播放条目展示进度组件
6. 播放页采用音频优先布局，核心控制单独成行，功能入口单独成行
7. 播放页的多 P 选择和倍速选择使用弹窗列表，避免横向控件挤压换行
8. 书签支持创建、点击跳转、重命名和删除
9. 书签编辑状态必须在播放器每秒状态刷新时保留
10. 有封面 URL 时优先显示真实封面，缺失时才使用文字占位
11. Bilibili 图片地址进入 UI 前或展示前应规范化为 `https`

## 5. 核心流程

### 5.1 收藏夹读取流程

1. 用户打开收藏夹页面
2. ViewModel 调用 Repository
3. Repository 访问远端数据源
4. UI 渲染加载、成功或失败状态

### 5.2 开始播放流程

1. 用户选择某个听书内容
2. ViewModel 请求播放层准备资源
3. Repository 将收藏项转为本地听书条目
4. 播放源解析器根据 `bvid/aid` 与本地进度解析音频流
5. 播放层将音频源交给 Media3/ExoPlayer 播放
6. UI 展示当前进度与控制信息

首页播放按钮的行为与进入播放页不同：

1. 点击条目主体会开始播放并进入播放页
2. 点击条目右侧播放按钮只在首页内播放或暂停
3. 当前条目播放中时按钮展示暂停图标，其它状态展示播放图标
4. 最近播放记录由 `RecentListeningStore` 维护，并影响首页书架排序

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
5. 用户可以重命名或删除书签

## 6. 架构警戒线

1. 不要让 Composable 持有长生命周期播放逻辑
2. 不要让 UI 直接依赖远端 DTO
3. 不要把书签和进度逻辑混进底层原始播放器封装
4. 不要把远端接口可用性当成续播状态的唯一来源
5. 不要把真实 Cookie、Token 或用户私有数据写入测试、文档或源码
