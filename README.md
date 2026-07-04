# ListenBi

ListenBi is a third-party Android app for listening to audio from your Bilibili favorites.

当前版本已经接入最小可用的真实 Bilibili API 流程：

1. 手动配置 Bilibili Cookie 并检查登录态
2. 读取用户收藏夹与收藏夹内容
3. 解析视频详情、分 P 与 DASH 音频流
4. 使用 Media3/ExoPlayer 播放真实音频
5. 本地保存播放进度与书签

本项目不是 Bilibili 官方产品。Cookie 只应保存在本机，不要提交到仓库。
