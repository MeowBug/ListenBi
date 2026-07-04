# ListenBi 可运行功能骨架设计

## 1. 目标

本轮目标是交付一个“当前功能骨架可运行版” Android 应用，用稳定的本地模型、导航结构和假实现打通核心页面与状态流，为后续真实远端接入、真实音频播放和登录态配置预留清晰边界。

本轮不追求真实 Bilibili 接口接入，也不追求真实音频流解析，只要求：

1. 应用可以编译运行
2. 具备首页、收藏夹、听书库、播放页、设置页导航骨架
3. 页面通过 `ViewModel + StateFlow` 获取状态
4. Repository、Player、本地持久化边界已冻结
5. 进度与书签具备最小本地实现

## 2. 里程碑边界

本轮里程碑聚焦以下内容：

1. 建立应用导航入口和页面占位结构
2. 定义收藏夹、收藏项、听书条目、播放进度、书签等业务模型
3. 定义 `FavoritesRepository`、`LibraryRepository`、`PlaybackProgressRepository`、`BookmarkRepository`、`PlayerController` 等接口
4. 提供假数据驱动的收藏夹浏览和听书库展示
5. 提供假播放器状态流，用于驱动播放页和“最近在听”展示
6. 提供进度与书签的最小本地持久化实现
7. 在文档中记录所有后续待实现内容

本轮不包含：

1. 真实 Bilibili 接口访问
2. Cookie、Token 或登录态管理
3. Media3 真正播放链路
4. 后台播放服务
5. 智能听书内容识别
6. 系列自动归并逻辑

## 3. 目录与职责

本轮采用单模块内按 feature + 责任分包：

1. `app.cat.listen.ui`
   - `navigation`：路由、底部导航、应用入口
   - `home`：首页状态与页面
   - `favorites`：收藏夹页状态与页面
   - `library`：听书库页状态与页面
   - `player`：播放页状态与页面
   - `settings`：设置页占位与第三方说明
2. `app.cat.listen.data`
   - `model`：本地业务模型
   - `repository`：仓库接口
   - `fake`：假实现与假数据
   - `local`：最小本地持久化实现
3. `app.cat.listen.player`
   - `PlayerController` 接口
   - 假播放器状态实现

## 4. 核心模型

本轮冻结以下模型命名：

1. `FavoriteCollection`
   - 表示一个收藏夹
2. `FavoriteItem`
   - 表示收藏夹中的单个内容条目
3. `ListenItem`
   - 表示用户在 ListenBi 中标记后的“可听条目”
4. `PlaybackProgress`
   - 表示某个听书条目的本地续播信息
5. `PlaybackBookmark`
   - 表示某个听书条目的本地书签
6. `NowPlayingItem`
   - 表示播放器当前载入的播放对象

本轮不引入远端 DTO 和 Room Entity 的额外分层类型，以控制复杂度；但会通过目录边界和接口边界保留后续拆分空间。

## 5. 数据流设计

### 5.1 收藏夹浏览

1. `FavoritesViewModel` 从 `FavoritesRepository` 拉取收藏夹与收藏项
2. 假实现返回内置示例数据
3. UI 展示加载、内容、空状态

### 5.2 听书库

1. `LibraryViewModel` 从 `LibraryRepository` 获取已标记听书条目
2. 假实现基于内置听书库样例
3. UI 展示条目、进度摘要和书签数量

### 5.3 播放页

1. `PlayerViewModel` 订阅 `PlayerController` 状态流
2. `PlayerController` 使用假实现维护当前条目、播放状态和进度
3. 播放动作仅改变本地假状态，不触发真实媒体播放

### 5.4 进度与书签

1. `PlaybackProgressRepository` 负责保存和读取进度
2. `BookmarkRepository` 负责保存和读取书签
3. 本轮用 `DataStore` 做最小本地持久化，避免过早接入 Room
4. 后续替换为 Room 时，Repository 接口不变

## 6. 页面设计

### 6.1 首页

展示：

1. 最近在听
2. 继续播放入口
3. 收藏夹快捷入口
4. 本轮说明卡片，提示当前是第三方工具的骨架版本

### 6.2 收藏夹页

展示：

1. 收藏夹列表
2. 当前收藏夹下的内容列表
3. 手动标记为听书条目的动作入口

### 6.3 听书库页

展示：

1. 已标记的听书条目
2. 最近进度
3. 书签数量

### 6.4 播放页

展示：

1. 标题、副标题
2. 当前进度
3. 播放/暂停、快进、回退占位控制
4. 书签列表与添加书签动作

### 6.5 设置页

展示：

1. 第三方工具说明
2. 当前为骨架版说明
3. 后续将支持的能力列表

## 7. 测试策略

本轮优先为非 UI 行为补最小单元测试：

1. 假仓库返回预期样例数据
2. 进度存取逻辑可用
3. 书签存取逻辑可用

UI 以编译通过和最小可运行为主，不在本轮扩展复杂 UI 测试。

## 8. 后续待实现

以下内容明确延期到后续版本：

1. `data.remote`：Bilibili 收藏夹远端接口与 DTO
2. 登录态和会话配置存储
3. `Media3 + ExoPlayer + MediaSessionService` 真正播放能力
4. Room 持久化迁移
5. 多 P 视频与系列内容的完整聚合与续播策略
6. 倍速、后台播放、通知栏控制
7. 智能听书条目识别与系列整理
