# ListenBi

ListenBi 是一款面向 Android 的第三方听书工具。你可以把 Bilibili 收藏夹中的长视频、课程和故事加入本地书架，只听音频，并从上次的位置继续收听。

## 界面预览

以下截图使用固定示例数据。

| 书架 | 收藏夹 | 播放器 | 我的 |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/shelf.png" alt="ListenBi 书架与继续收听卡片" width="210"> | <img src="docs/screenshots/favorites.png" alt="收藏夹与迷你播放条" width="210"> | <img src="docs/screenshots/player.png" alt="波形进度与花瓣形播放控件" width="210"> | <img src="docs/screenshots/settings.png" alt="账号、主题及后台播放设置" width="210"> |

## 主要功能

- **添加与整理**：扫码登录后浏览 Bilibili 收藏夹，也可在书架手动输入 BV 号或 av 号。长按书架条目可以管理本地条目。
- **收听与续播**：支持播放、暂停、快退或快进 30 秒、拖动进度、分 P 切换和调速。进度与书签保存在设备上，书架会显示当前或最近收听的条目。
- **跨页控制**：收藏夹和「我的」在有播放会话时显示迷你播放条，可直接暂停、恢复或打开播放器。「我的」可以设置离开播放器后是否继续播放。
- **外观**：Material 3 界面支持动态色和独立黑夜模式。播放器提供波形进度，主控在小屏和大字号下会调整布局。操作动效跟随系统动画设置。

## 从源码运行

需要支持 AGP 9.2 的 Android Studio、JDK 17 或兼容的更新版本，以及 Android SDK Platform 36.1。应用支持 Android 7.0（API 24）及以上。 [Android Gradle 插件兼容说明](https://developer.android.com/build/releases/agp-9-2-0-release-notes)

在仓库根目录运行：

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

Debug APK 生成在 `app/build/outputs/apk/debug/app-debug.apk`。可通过 Android Studio 选择真机或模拟器运行，也可在 ADB 仅连接一台设备时安装：

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

安装后，在「我的」点击账号卡片扫码登录，或者在「书架」通过右上角的添加按钮输入 BV 号或 av 号。收藏夹读取和音频解析依赖 Bilibili 网络服务，可能受登录状态或接口响应影响。

## 开发与反馈

项目为单模块 `:app`，使用 Kotlin、Jetpack Compose、Material 3、Room、DataStore 和 Media3。开发时可在连接设备后运行 `./gradlew :app:connectedDebugAndroidTest`。

- [项目文档](docs/README.md)
- [架构说明](docs/architecture.md)
- [Material You 迁移与验证记录](docs/material-you-migration.md)
- [GitHub Issues](https://github.com/MeowBug/ListenBi/issues)

报告问题时请附上 Android 版本、应用版本、复现步骤和错误提示。分享日志或截图前，请移除 Cookie、Token 和账号隐私信息。

## 许可证

项目使用 [Apache License 2.0](LICENSE)。ListenBi 是第三方工具，与 Bilibili 官方无关联。
