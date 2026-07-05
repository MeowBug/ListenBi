package app.cat.listen.ui.home

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BilibiliVideoInputParserTest {

    @Test
    fun parse_acceptsBvid() {
        val result = BilibiliVideoInputParser.parse("BV1xx411c7mD")

        assertEquals(BilibiliVideoInput.Bvid("BV1xx411c7mD"), result)
    }

    @Test
    fun parse_acceptsAvPrefixIgnoringCase() {
        val result = BilibiliVideoInputParser.parse("AV170001")

        assertEquals(BilibiliVideoInput.Aid(170001L), result)
    }

    @Test
    fun parse_acceptsPlainAid() {
        val result = BilibiliVideoInputParser.parse("170001")

        assertEquals(BilibiliVideoInput.Aid(170001L), result)
    }

    @Test
    fun parse_rejectsInvalidInput() {
        val result = BilibiliVideoInputParser.parse("hello")

        assertTrue(result is BilibiliVideoInput.Invalid)
    }
}
