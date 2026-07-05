package app.cat.listen.player

import android.content.Context
import android.content.Intent
import app.cat.listen.MainActivity

object PlaybackServiceIntentFactory {
    const val ACTION_OPEN_PLAYER = "app.cat.listen.action.OPEN_PLAYER"
    const val EXTRA_OPEN_PLAYER = "app.cat.listen.extra.OPEN_PLAYER"

    fun createOpenPlayerIntent(context: Context? = null): Intent {
        val intent = if (context != null) {
            Intent(context, MainActivity::class.java)
        } else {
            Intent()
        }
        return intent
            .setAction(ACTION_OPEN_PLAYER)
            .putExtra(EXTRA_OPEN_PLAYER, true)
            .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
    }

    fun shouldOpenPlayer(intent: Intent?): Boolean {
        return shouldOpenPlayer(
            action = intent?.action,
            hasOpenPlayerExtra = intent?.getBooleanExtra(EXTRA_OPEN_PLAYER, false) == true
        )
    }

    fun shouldOpenPlayer(action: String?, hasOpenPlayerExtra: Boolean): Boolean {
        return action == ACTION_OPEN_PLAYER || hasOpenPlayerExtra
    }
}
