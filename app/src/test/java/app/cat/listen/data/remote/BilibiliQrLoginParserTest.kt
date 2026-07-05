package app.cat.listen.data.remote

import org.junit.Assert.assertEquals
import org.junit.Test

class BilibiliQrLoginParserTest {

    @Test
    fun toQrLoginPollStatus_mapsKnownStatusCodes() {
        assertEquals(QrLoginPollStatus.NotScanned, BilibiliQrCodePollDto(code = 86101).toQrLoginPollStatus())
        assertEquals(QrLoginPollStatus.ScannedNotConfirmed, BilibiliQrCodePollDto(code = 86090).toQrLoginPollStatus())
        assertEquals(QrLoginPollStatus.Expired, BilibiliQrCodePollDto(code = 86038).toQrLoginPollStatus())
        assertEquals(QrLoginPollStatus.Success, BilibiliQrCodePollDto(code = 0).toQrLoginPollStatus())
    }

    @Test
    fun parseSetCookieHeader_keepsCookiePairsOnly() {
        val cookies = listOf(
            "SESSDATA=abc; Path=/; Domain=.bilibili.com; HttpOnly",
            "bili_jct=csrf; Path=/; Domain=.bilibili.com",
            "DedeUserID=123; Path=/; Domain=.bilibili.com"
        )

        val parsed = BilibiliQrLoginCookieParser.parseSetCookieHeaders(cookies)

        assertEquals("SESSDATA=abc; bili_jct=csrf; DedeUserID=123", parsed)
    }
}
