package app.cat.listen.data.remote

import org.junit.Assert.assertEquals
import org.junit.Test

class BilibiliCookieNormalizerTest {

    @Test
    fun normalize_keepsCompleteCookieHeader() {
        val normalized = BilibiliCookieNormalizer.normalize(
            "SESSDATA=session-value; DedeUserID=123; bili_jct=csrf"
        )

        assertEquals("SESSDATA=session-value; DedeUserID=123; bili_jct=csrf", normalized)
    }

    @Test
    fun normalize_wrapsRawSessdataValue() {
        val normalized = BilibiliCookieNormalizer.normalize("raw-session-value")

        assertEquals("SESSDATA=raw-session-value", normalized)
    }

    @Test
    fun normalize_trimsWhitespace() {
        val normalized = BilibiliCookieNormalizer.normalize("  SESSDATA=session-value  ")

        assertEquals("SESSDATA=session-value", normalized)
    }
}
