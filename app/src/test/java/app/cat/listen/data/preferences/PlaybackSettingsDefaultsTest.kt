package app.cat.listen.data.preferences

import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackSettingsDefaultsTest {

    @Test
    fun backgroundPlaybackEnabledDefault_isEnabledForMusicPlayerBehavior() {
        assertTrue(PlaybackSettingsDefaults.BACKGROUND_PLAYBACK_ENABLED)
    }
}
