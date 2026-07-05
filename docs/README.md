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

当前实现状态：

1. 已具备真实 Bilibili 收藏夹读取、扫码登录和音频流播放的一期能力。
2. 播放进度、书签、听书库条目继续以本地 Room 数据为准。
3. Cookie 通过设置页扫码登录获取并保存在本机 DataStore，禁止写入仓库或日志。
4. 首页当前为单一书架，不再拆分“正在听、近期听、可继续”等多个区域，并支持输入 BV/av 号添加条目。
5. 播放页当前为音频优先布局，支持目录、倍速、书签、前后跳转和多 P 切换。
6. 设置页支持账号资料展示、收藏夹筛选、后台播放开关和 GitHub 项目入口。
7. 过时的早期多 Agent 拆分和主控交接文档已删除，当前状态以本目录保留文档和代码为准。

维护规则：

1. 当产品范围、技术方向或协作约定变化时，更新对应文档。
