package app.cat.listen.data.remote

open class BilibiliApiException(message: String) : Exception(message)

class BilibiliLoginRequiredException(message: String = "请先在设置页配置 Bilibili Cookie") :
    BilibiliApiException(message)

class BilibiliRemoteException(
    val code: Int,
    message: String
) : BilibiliApiException("Bilibili API 错误 $code: $message")
