# Material You 主题迁移方案

本文记录 ListenBi 的主题改造计划。当前已使用 Compose Material 3，Android 12 及以上支持壁纸动态色，低版本使用内置浅色与深色色板。以下页面改造和验收项目处于计划阶段。

## 实施顺序

| 阶段 | 工作 | 验收 |
| --- | --- | --- |
| 1. 统一主题 | 在 `ui/theme` 梳理语义颜色、文字层级和形状。用主题色角色统一页面背景、操作按钮、选中状态和错误反馈。记录首页、收藏夹和播放器的现有截图 | 浅色、深色及动态色下文字和图标清晰。Android 12 以下能正确回退，应用的主题偏好可正常切换 |
| 2. 从播放器试点 | 将播放／暂停和快退／快进放到单手容易触及的区域。倍速、分 P 和书签保留独立弹层，完善加载、空态和错误反馈 | 小屏和大字号下可操作主控。验证分 P 切换、调速、书签跳转、锁屏控制和返回应用后续播 |
| 3. 推广到其他页面 | 首页突出「继续收听」，收藏夹统一列表、筛选和重试入口，个人页统一设置项与状态反馈 | 能快速找到上次收听的条目。收藏夹的加载、空结果和失败状态可以明确区分 |

## 代码组织

保留 Kotlin、Compose 和单模块 `:app`。播放器先拆分页面接入、主控制区和各弹层，再单独提交视觉调整，方便核对行为。

- 页面接入层负责订阅 ViewModel 状态和对接导航。页面内容接收状态与事件回调，可用固定数据独立预览。
- 播放器专属组件放在 `ui/player`。出现跨页面复用后再提取公共 UI 组件。
- 全局主题由 `ui/theme` 维护。播放会话与后台生命周期由 `player` 管理，进度和书签继续通过本地数据层读写。

## 工具与验证

- 用 Material Theme Builder 比较内置浅色和深色色板。 [Android 主题设计指南](https://developer.android.com/design/ui/mobile/guides/styles/themes)
- 用 Compose Preview 覆盖默认、加载、空态、错误态、小屏与大字号，记录关键页面改造前后的截图。 [Compose Preview 指南](https://developer.android.com/develop/ui/compose/tooling/previews)
- 用真机检查动态色、锁屏、通知栏、耳机控制与 TalkBack。涉及播放或状态变更时，运行相关 ViewModel 和播放协调器单测。

## 技术栈决策

ListenBi 按 Android 原生应用维护，采用 Kotlin、Jetpack Compose、Material 3 和 Media3。主题改造在现有单模块内推进。
