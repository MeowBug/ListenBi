# ListenBi 文档目录

该目录用于存放 ListenBi 项目的产品、技术与协作文档。

当前文档结构：

1. [project-overview.md](/Users/huan/Project/ListenBi/docs/project-overview.md)
   项目定位、目标用户与 MVP 范围。
2. [product-requirements.md](/Users/huan/Project/ListenBi/docs/product-requirements.md)
   Android 听书应用的一期产品需求。
3. [technical-selection.md](/Users/huan/Project/ListenBi/docs/technical-selection.md)
   Android 技术栈与关键库选型建议。
4. [architecture.md](/Users/huan/Project/ListenBi/docs/architecture.md)
   应用架构、模块边界与核心数据流说明。
5. [development-rules.md](/Users/huan/Project/ListenBi/docs/development-rules.md)
   项目级开发规范与实现约束。
6. [multi-agent-development.md](/Users/huan/Project/ListenBi/docs/multi-agent-development.md)
   基于当前仓库现状的多 Agent 并行开发拆分方案。
7. [master-agent-handoff.md](/Users/huan/Project/ListenBi/docs/master-agent-handoff.md)
   提供给新主控 Agent 的执行文档与子 Agent 派发模板。

当前实现状态：

1. 已具备真实 Bilibili 收藏夹读取、登录态检查和音频流播放的一期能力。
2. 播放进度、书签、听书库条目继续以本地 Room 数据为准。
3. Cookie 通过设置页手动配置并保存在本机 DataStore，禁止写入仓库。
4. `master-agent-handoff.md`、`multi-agent-development.md` 和 `docs/superpowers/` 下的计划文档保留为早期规划记录，不代表当前最新实现状态。

维护规则：

1. 当产品范围、技术方向或协作约定变化时，更新对应文档。
