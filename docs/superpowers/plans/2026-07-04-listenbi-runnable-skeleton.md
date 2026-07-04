# ListenBi Runnable Skeleton Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 构建一个可编译运行的 ListenBi 功能骨架版，包含导航、页面、状态流、假数据仓库、最小本地持久化和后续待实现文档。

**Architecture:** 保持 `UI -> ViewModel -> Repository/Player -> state -> UI`，使用假数据与最小本地实现打通页面，不接真实远端与真实播放器。通过稳定接口和目录边界为后续 Room、Media3、远端接口与登录态接入预留空间。

**Tech Stack:** Kotlin, Jetpack Compose, Material 3, Navigation Compose, Lifecycle ViewModel, StateFlow, DataStore

---

### Task 1: 工程依赖与应用入口骨架

**Files:**
- Modify: `gradle/libs.versions.toml`
- Modify: `app/build.gradle.kts`
- Modify: `app/src/main/AndroidManifest.xml`
- Create: `app/src/main/java/app/cat/listen/ListenBiApplication.kt`
- Create: `app/src/main/java/app/cat/listen/ui/navigation/ListenBiApp.kt`
- Create: `app/src/main/java/app/cat/listen/ui/navigation/ListenBiDestination.kt`
- Modify: `app/src/main/java/app/cat/listen/MainActivity.kt`

- [ ] 添加 Navigation、Lifecycle、DataStore 等当前骨架所需依赖
- [ ] 建立应用入口 `ListenBiApplication` 与 `MainActivity` 的真实 Compose 入口
- [ ] 建立底部导航和 5 个页面路由框架
- [ ] 运行 `./gradlew assembleDebug`

### Task 2: 领域模型、仓库接口与假实现

**Files:**
- Create: `app/src/main/java/app/cat/listen/data/model/FavoriteCollection.kt`
- Create: `app/src/main/java/app/cat/listen/data/model/FavoriteItem.kt`
- Create: `app/src/main/java/app/cat/listen/data/model/ListenItem.kt`
- Create: `app/src/main/java/app/cat/listen/data/model/PlaybackProgress.kt`
- Create: `app/src/main/java/app/cat/listen/data/model/PlaybackBookmark.kt`
- Create: `app/src/main/java/app/cat/listen/data/model/NowPlayingItem.kt`
- Create: `app/src/main/java/app/cat/listen/data/repository/FavoritesRepository.kt`
- Create: `app/src/main/java/app/cat/listen/data/repository/LibraryRepository.kt`
- Create: `app/src/main/java/app/cat/listen/data/repository/PlaybackProgressRepository.kt`
- Create: `app/src/main/java/app/cat/listen/data/repository/BookmarkRepository.kt`
- Create: `app/src/main/java/app/cat/listen/data/fake/FakeFavoritesRepository.kt`
- Create: `app/src/main/java/app/cat/listen/data/fake/FakeLibraryRepository.kt`

- [ ] 定义本轮冻结的业务模型
- [ ] 定义仓库接口，避免 UI 直连具体实现
- [ ] 提供可驱动页面的假数据实现
- [ ] 为假实现补最小单元测试

### Task 3: 本地持久化与假播放器

**Files:**
- Create: `app/src/main/java/app/cat/listen/data/local/PlaybackLocalStore.kt`
- Create: `app/src/main/java/app/cat/listen/data/local/DataStorePlaybackLocalStore.kt`
- Create: `app/src/main/java/app/cat/listen/data/local/LocalPlaybackRepositories.kt`
- Create: `app/src/main/java/app/cat/listen/player/PlayerController.kt`
- Create: `app/src/main/java/app/cat/listen/player/FakePlayerController.kt`
- Create: `app/src/test/java/app/cat/listen/data/local/PlaybackLocalStoreTest.kt`

- [ ] 使用 DataStore 完成进度与书签的最小本地持久化
- [ ] 提供 `PlaybackProgressRepository` 和 `BookmarkRepository` 的本地实现
- [ ] 提供 `PlayerController` 与假播放器状态流实现
- [ ] 为本地存取逻辑补最小单元测试

### Task 4: 页面、ViewModel 与集成

**Files:**
- Create: `app/src/main/java/app/cat/listen/ui/home/HomeViewModel.kt`
- Create: `app/src/main/java/app/cat/listen/ui/home/HomeScreen.kt`
- Create: `app/src/main/java/app/cat/listen/ui/favorites/FavoritesViewModel.kt`
- Create: `app/src/main/java/app/cat/listen/ui/favorites/FavoritesScreen.kt`
- Create: `app/src/main/java/app/cat/listen/ui/library/LibraryViewModel.kt`
- Create: `app/src/main/java/app/cat/listen/ui/library/LibraryScreen.kt`
- Create: `app/src/main/java/app/cat/listen/ui/player/PlayerViewModel.kt`
- Create: `app/src/main/java/app/cat/listen/ui/player/PlayerScreen.kt`
- Create: `app/src/main/java/app/cat/listen/ui/settings/SettingsScreen.kt`
- Create: `app/src/main/java/app/cat/listen/ui/AppContainer.kt`

- [ ] 为 5 个页面建立页面状态与 ViewModel
- [ ] 使用仓库接口和播放器接口注入页面依赖
- [ ] 完成假数据和本地实现的主控集成
- [ ] 确保设置页明确标示第三方工具与后续待实现说明

### Task 5: 文档回写与整体验证

**Files:**
- Modify: `docs/architecture.md`
- Modify: `docs/development-rules.md`
- Create: `docs/future-work.md`

- [ ] 将本轮冻结的骨架边界和后续待实现清单回写文档
- [ ] 运行 `./gradlew testDebugUnitTest`
- [ ] 运行 `./gradlew assembleDebug`
- [ ] 核对本轮成果与设计文档一致
