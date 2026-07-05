package app.cat.listen.data.preferences

import org.junit.Assert.assertEquals
import org.junit.Test

class PlaybackSpeedPreferencesTest {

    @Test
    fun sanitizePlaybackSpeed_clampsToSupportedRange() {
        assertEquals(0.5f, PlaybackSpeedPreferences.sanitizePlaybackSpeed(0.1f), 0.001f)
        assertEquals(1.8f, PlaybackSpeedPreferences.sanitizePlaybackSpeed(1.76f), 0.001f)
        assertEquals(1.7f, PlaybackSpeedPreferences.sanitizePlaybackSpeed(1.74f), 0.001f)
        assertEquals(3f, PlaybackSpeedPreferences.sanitizePlaybackSpeed(4f), 0.001f)
    }

    @Test
    fun resolvePlaybackSpeed_prefersBookSpecificSpeedWhenPresent() {
        val speed = PlaybackSpeedPreferences.resolvePlaybackSpeed(
            listenItemId = "listen-1",
            globalSpeed = 1.25f,
            bookSpeeds = mapOf("listen-1" to 2f)
        )

        assertEquals(2f, speed, 0.001f)
    }

    @Test
    fun resolvePlaybackSpeed_usesGlobalSpeedWhenBookSpecificSpeedMissing() {
        val speed = PlaybackSpeedPreferences.resolvePlaybackSpeed(
            listenItemId = "listen-2",
            globalSpeed = 1.25f,
            bookSpeeds = mapOf("listen-1" to 2f)
        )

        assertEquals(1.3f, speed, 0.001f)
    }

    @Test
    fun encodeAndDecodeBookSpeeds_roundTripsValues() {
        val encoded = PlaybackSpeedPreferences.encodeBookSpeeds(
            mapOf("listen-1" to 1.5f, "listen-2" to 3f)
        )

        val decoded = PlaybackSpeedPreferences.decodeBookSpeeds(encoded)

        assertEquals(1.5f, decoded["listen-1"] ?: 0f, 0.001f)
        assertEquals(3f, decoded["listen-2"] ?: 0f, 0.001f)
    }
}
