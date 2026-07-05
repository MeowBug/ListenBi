package app.cat.listen.player

import android.os.Build

object NotificationPermissionPolicy {
    fun shouldRequestPostNotificationsPermission(
        sdkInt: Int = Build.VERSION.SDK_INT,
        permissionGranted: Boolean
    ): Boolean {
        return sdkInt >= Build.VERSION_CODES.TIRAMISU && !permissionGranted
    }
}
