# Android Agent Skills 使用指南

四个 Skill 安装在仓库根目录的 `.agents/skills/`，随项目管理。处理 ListenBi 的 Compose 页面、播放器布局或 Android 设备验证时，优先调用 `$listenbi-android`。如果当前会话未显示入口，可重新打开项目会话，或直接读取入口的 `SKILL.md`。

| Skill | 用途 | 来源 |
| --- | --- | --- |
| `listenbi-android` | 根据任务选择上游 Skill，并提供通用验证流程 | [项目入口](../.agents/skills/listenbi-android/SKILL.md) |
| `compose-state-and-effects` | Compose 状态归属、Flow 收集与副作用 | [Chris Banes](https://github.com/chrisbanes/skills/tree/main/skills/compose-state-and-effects) |
| `compose-component-design` | Composable 参数、布局、Modifier 与插槽设计 | [Chris Banes](https://github.com/chrisbanes/skills/tree/main/skills/compose-component-design) |
| `android-cli` | Preview、模拟器操作、应用安装与截图 | [Android 官方](https://github.com/android/skills/tree/main/devtools/android-cli) |

## 使用示例

```text
$listenbi-android 检查当前页面的 Compose 状态归属，并说明可以执行哪些验证。
```

`android-cli` 是操作指南。执行其命令需要本机已有 `android` CLI，可用 `command -v android` 检查。设备操作按任务使用模拟器或已连接的真机。临时脚本、截图和日志放在 `.agent-tmp/`。

更新时从表中的上游路径获取对应 Skill，保留同目录的参考文件和许可证，检查变更后再提交。项目修改方向统一记录在对应的计划文档中。
