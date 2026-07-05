package app.cat.listen.player

import org.junit.Assert.assertEquals
import org.junit.Test

class FakePlayerControllerTest {

    @Test
    fun setPlaybackSpeed_updatesPlayerState() {
        val controller = FakePlayerController()

        controller.setPlaybackSpeed(1.5f)

        assertEquals(1.5f, controller.state.value.playbackSpeed, 0.001f)
    }
}
