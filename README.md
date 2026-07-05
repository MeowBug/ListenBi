# ListenBi

ListenBi 是一个面向 Android 的第三方听书工具，目标是把用户在 Bilibili 收藏夹中的内容转化为更适合“只听不看”的收听体验。

它不是 Bilibili 官方产品。应用内登录态、Cookie 和其他敏感信息只应保存在用户本机，不能提交到仓库或公开分享。

## 项目简介

ListenBi 当前聚焦于一个明确场景：把收藏夹里的长视频、小说讲述、课程、故事、解说等内容，当作音频内容来管理和收听。

当前版本已经具备一套最小可用闭环：

1. 通过设置页扫码登录 Bilibili 账号
2. 读取用户收藏夹和收藏夹内容
3. 将收藏项加入本地书架，或手动输入 BV/av 号添加条目
4. 解析真实视频详情、分 P 信息和可播放音频流
5. 使用 Media3 / ExoPlayer 播放音频
6. 本地保存播放进度、分 P 位置和书签
7. 提供后台播放开关、主题切换和收藏夹筛选

## 功能概览

### 首页

1. 以单一“书架”展示本地听书条目
2. 最近播放条目优先排序
3. 支持手动输入 BV 号或 av 号添加内容
4. 点击条目进入播放页
5. 点击条目右侧按钮可直接播放或暂停
6. 长按条目展开删除操作

### 收藏夹

1. 读取并展示 Bilibili 收藏夹列表
2. 支持进入指定收藏夹查看内容
3. 点击收藏项后加入本地书架并开始播放
4. 可配合设置页的收藏夹筛选仅展示选中的收藏夹

### 播放页

1. 音频优先的播放界面
2. 进度拖动、播放/暂停、前进后退 30 秒
3. 上一分 P / 下一分 P 切换
4. 分 P 目录弹窗
5. 倍速选择
6. 书签创建、跳转、重命名和删除

### 我的

1. 扫码登录与账号信息展示
2. 收藏夹筛选
3. 主题模式切换
4. 后台播放开关
5. GitHub 项目入口

## 使用说明

### 环境要求

1. Android Studio 较新稳定版
2. 可用的 Android SDK 与模拟器或真机
3. JDK 与 Gradle 配置需和仓库当前设置保持一致

### 本地运行

在仓库根目录执行：

```bash
./gradlew assembleDebug
```

如需运行单元测试：

```bash
./gradlew testDebugUnitTest
```

安装并启动后，推荐按以下顺序使用：

1. 进入“我的”页
2. 点击账号卡片，生成并扫码登录二维码
3. 登录成功后返回“收藏夹”页读取收藏内容
4. 点击收藏项开始播放，或在“首页”手动输入 BV/av 号添加内容
5. 在播放页使用进度、分 P、倍速和书签功能

### 后台播放说明

1. 应用已经接入基于 `MediaSessionService` 的后台播放基础能力
2. “我的”页可控制离开播放页后是否继续播放
3. 后台播放通知当前服务于 ListenBi 自身播放器体验，不代表任何官方能力

## 技术栈

项目当前主要使用：

1. Kotlin
2. Jetpack Compose
3. Material 3
4. Navigation Compose
5. ViewModel + StateFlow
6. Hilt
7. Retrofit + OkHttp + Kotlinx Serialization
8. Room + DataStore
9. Media3 + ExoPlayer + MediaSessionService

## 文档索引

更多项目说明见：

1. [docs/README.md](/Users/huan/Project/ListenBi/docs/README.md)
2. [docs/project-overview.md](/Users/huan/Project/ListenBi/docs/project-overview.md)
3. [docs/product-requirements.md](/Users/huan/Project/ListenBi/docs/product-requirements.md)
4. [docs/architecture.md](/Users/huan/Project/ListenBi/docs/architecture.md)
5. [docs/technical-selection.md](/Users/huan/Project/ListenBi/docs/technical-selection.md)
6. [docs/development-rules.md](/Users/huan/Project/ListenBi/docs/development-rules.md)
7. [docs/future-work.md](/Users/huan/Project/ListenBi/docs/future-work.md)
