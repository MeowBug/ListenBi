# ListenBi

ListenBi is a third-party Android app for listening to audio from your Bilibili favorites.

当前版本已经接入最小可用的真实 Bilibili API 流程：

1. 手动配置 Bilibili Cookie 并检查登录态
2. 读取用户收藏夹与收藏夹内容
3. 解析视频详情、分 P 与 DASH 音频流
4. 使用 Media3/ExoPlayer 播放真实音频
5. 本地保存播放进度与书签

当前界面与播放能力状态：

1. 首页采用单一“书架”列表，所有已加入听书库和被播放过的条目都在此展示，最近播放优先排序
2. 首页条目支持长按展开编辑操作，可删除本地听书条目及关联进度、书签
3. 首页条目右侧播放按钮可直接播放或暂停，不进入播放页；点击条目本体才进入播放页
4. 播放页采用音频优先布局，支持实体返回键、进度拖动、前后 30 秒、上一/下一分 P、目录弹窗、倍速弹窗和书签操作
5. Bilibili 封面地址会规范化为 `https`，缺失封面时显示占位信息

本项目不是 Bilibili 官方产品。Cookie 只应保存在本机，不要提交到仓库。
