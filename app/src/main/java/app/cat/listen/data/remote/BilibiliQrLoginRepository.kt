package app.cat.listen.data.remote

import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

data class BilibiliQrLoginSession(
    val url: String,
    val qrcodeKey: String
)

data class BilibiliQrLoginPollResult(
    val status: QrLoginPollStatus,
    val message: String,
    val cookie: String? = null
)

@Singleton
class BilibiliQrLoginRepository @Inject constructor(
    private val passportApiService: BilibiliPassportApiService,
    private val cookieStore: BilibiliCookieStore,
    private val json: Json
) {
    suspend fun generateQrCode(): BilibiliQrLoginSession {
        val data = passportApiService.generateQrCode().requireData()
        return BilibiliQrLoginSession(url = data.url, qrcodeKey = data.qrcodeKey)
    }

    suspend fun poll(qrcodeKey: String): BilibiliQrLoginPollResult {
        val response = passportApiService.pollQrCode(qrcodeKey)
        val body = response.body()?.string().orEmpty()
        val dto = json.decodeFromString<BilibiliResponse<BilibiliQrCodePollDto>>(body).requireData()
        val status = dto.toQrLoginPollStatus()
        val cookie = if (status == QrLoginPollStatus.Success) {
            BilibiliQrLoginCookieParser.parseSetCookieHeaders(response.headers().values("Set-Cookie"))
        } else {
            null
        }
        if (!cookie.isNullOrBlank()) {
            cookieStore.saveCookie(cookie)
        }
        return BilibiliQrLoginPollResult(
            status = status,
            message = dto.message ?: status.defaultMessage(),
            cookie = cookie
        )
    }

    private fun <T> BilibiliResponse<T>.requireData(): T {
        if (code != 0) {
            throw BilibiliRemoteException(code = code, message = message ?: "二维码登录请求失败")
        }
        return data ?: throw BilibiliApiException("二维码登录返回空数据")
    }

    private fun QrLoginPollStatus.defaultMessage(): String {
        return when (this) {
            QrLoginPollStatus.NotScanned -> "等待扫码"
            QrLoginPollStatus.ScannedNotConfirmed -> "已扫码，等待确认"
            QrLoginPollStatus.Expired -> "二维码已过期"
            QrLoginPollStatus.Success -> "登录成功"
            QrLoginPollStatus.Failed -> "登录失败"
        }
    }
}
