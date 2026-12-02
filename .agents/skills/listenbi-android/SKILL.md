---
name: listenbi-android
description: 在 ListenBi 中处理 Compose 状态、组件接口或 Android CLI 验证任务时，选择适用的上游 Skill。
---

# ListenBi Android 开发

从仓库根目录读取 `AGENTS.md`。按改动选择并读取与本 Skill 同级的上游入口。

| 任务 | 上游入口 |
| --- | --- |
| ViewModel、StateFlow、状态提升与副作用 | `../compose-state-and-effects/SKILL.md` |
| Composable 参数、Modifier 与插槽设计 | `../compose-component-design/SKILL.md` |
| 渲染 Preview、安装调试包、操作设备或截图 | `../android-cli/SKILL.md` |

- 设备验证前检查工具和目标设备。Android CLI 缺失时按任务使用现有 Gradle、Android Studio Preview 或 ADB。临时脚本、截图和日志存放在 `.agent-tmp/`。
- 按改动选择最小验证，报告实际执行的检查和仍需设备确认的场景。
