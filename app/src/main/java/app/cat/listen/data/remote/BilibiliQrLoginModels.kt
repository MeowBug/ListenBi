package app.cat.listen.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BilibiliQrCodeGenerateDto(
    val url: String,
    @SerialName("qrcode_key") val qrcodeKey: String
)

@Serializable
data class BilibiliQrCodePollDto(
    val code: Int,
    val message: String? = null,
    val url: String? = null
)

enum class QrLoginPollStatus {
    NotScanned,
    ScannedNotConfirmed,
    Expired,
    Success,
    Failed
}

fun BilibiliQrCodePollDto.toQrLoginPollStatus(): QrLoginPollStatus {
    return when (code) {
        86101 -> QrLoginPollStatus.NotScanned
        86090 -> QrLoginPollStatus.ScannedNotConfirmed
        86038 -> QrLoginPollStatus.Expired
        0 -> QrLoginPollStatus.Success
        else -> QrLoginPollStatus.Failed
    }
}

object BilibiliQrLoginCookieParser {
    fun parseSetCookieHeaders(headers: List<String>): String {
        return headers.mapNotNull { header ->
            header.substringBefore(";").trim().takeIf { it.contains("=") }
        }.joinToString(separator = "; ")
    }
}
