# ListenBi 文档目录

本目录存放 ListenBi 当前正式维护的项目文档。文档内容应与仓库当前代码状态保持一致，不再保留一次性设计过程或 agent 过程产物。

## 文档列表

1. [project-overview.md](/Users/huan/Project/ListenBi/docs/project-overview.md)
   项目定位、目标用户、产品边界和合规说明。
2. [product-requirements.md](/Users/huan/Project/ListenBi/docs/product-requirements.md)
   当前版本的核心功能、页面能力和交付优先级。
3. [architecture.md](/Users/huan/Project/ListenBi/docs/architecture.md)
   UI、数据、本地存储、远端接入和播放层边界。
4. [technical-selection.md](/Users/huan/Project/ListenBi/docs/technical-selection.md)
   当前技术栈与关键基础设施选型。
5. [development-rules.md](/Users/huan/Project/ListenBi/docs/development-rules.md)
   开发约束、数据安全规则与协作要求。
6. [future-work.md](/Users/huan/Project/ListenBi/docs/future-work.md)
   当前未完成但已确认需要继续推进的事项。
7. [material-you-migration.md](material-you-migration.md)
   Material You 主题现状、页面改造顺序、代码组织与验收标准。
8. [android-agent-skills.md](android-agent-skills.md)
   项目内 Android Agent Skills 的来源、调用和更新方式。

## 当前文档维护范围

当前文档描述的 ListenBi 版本基线包括：

1. 三栏底部导航：`首页`、`收藏夹`、`我的`
2. 播放页独立于底部导航，通过页面跳转进入
3. 设置页扫码登录、账号资料、收藏夹筛选、主题切换、后台播放开关
4. 收藏夹读取、收藏项导入、本地书架管理
5. 真实音频流解析、Media3 播放、进度与书签本地保存

## 清理约定

以下内容不再作为正式项目文档保留：

1. 一次性设计讨论稿
2. agent 过程文档
3. 已过时且不再服务当前实现状态的临时说明

如后续产品范围、架构边界或交互方式发生变化，应同步更新本目录中的正式文档。
