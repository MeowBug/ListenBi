package app.cat.listen.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackServiceIntentFactoryTest {

    @Test
    fun shouldOpenPlayer_acceptsOpenPlayerAction() {
        val shouldOpenPlayer = PlaybackServiceIntentFactory.shouldOpenPlayer(
            action = PlaybackServiceIntentFactory.ACTION_OPEN_PLAYER,
            hasOpenPlayerExtra = false
        )

        assertTrue(shouldOpenPlayer)
    }

    @Test
    fun shouldOpenPlayer_acceptsOpenPlayerExtra() {
        val shouldOpenPlayer = PlaybackServiceIntentFactory.shouldOpenPlayer(
            action = null,
            hasOpenPlayerExtra = true
        )

        assertTrue(shouldOpenPlayer)
    }
}
