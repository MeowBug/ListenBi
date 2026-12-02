package app.cat.listen.testing

import android.provider.Settings
import androidx.compose.ui.MotionDurationScale
import androidx.test.platform.app.InstrumentationRegistry

internal fun deviceMotionScale(): MotionDurationScale = object : MotionDurationScale {
    override val scaleFactor: Float = Settings.Global.getFloat(
        InstrumentationRegistry.getInstrumentation().targetContext.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f
    )
}
