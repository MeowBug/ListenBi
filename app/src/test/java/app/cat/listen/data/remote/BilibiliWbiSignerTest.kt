package app.cat.listen.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BilibiliWbiSignerTest {

    @Test
    fun signParams_sortsParamsAndAddsTimestampAndSignature() {
        val signer = BilibiliWbiSigner(
            imgKey = "0123456789abcdef0123456789abcdef",
            subKey = "fedcba9876543210fedcba9876543210"
        )

        val signed = signer.signParams(
            params = mapOf(
                "pn" to "2",
                "media_id" to "123",
                "ps" to "20"
            ),
            timestampSeconds = 1_700_000_000L
        )

        assertEquals("123", signed["media_id"])
        assertEquals("2", signed["pn"])
        assertEquals("20", signed["ps"])
        assertEquals("1700000000", signed["wts"])
        assertEquals("04fd58d65be4d0c3cc388580fa748d04", signed["w_rid"])
    }

    @Test
    fun signParams_filtersUnsafeCharactersBeforeSigning() {
        val signer = BilibiliWbiSigner(
            imgKey = "0123456789abcdef0123456789abcdef",
            subKey = "fedcba9876543210fedcba9876543210"
        )

        val signed = signer.signParams(
            params = mapOf("keyword" to "a!b(c)d*e"),
            timestampSeconds = 1_700_000_000L
        )

        assertEquals("abcde", signed["keyword"])
        assertTrue(signed["w_rid"].orEmpty().matches(Regex("[0-9a-f]{32}")))
    }
}
