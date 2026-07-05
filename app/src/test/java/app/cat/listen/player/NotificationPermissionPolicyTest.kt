package app.cat.listen.player

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationPermissionPolicyTest {

    @Test
    fun shouldRequestPostNotificationsPermission_requiresAndroid13AndMissingPermission() {
        assertTrue(
            NotificationPermissionPolicy.shouldRequestPostNotificationsPermission(
                sdkInt = 33,
                permissionGranted = false
            )
        )
    }

    @Test
    fun shouldRequestPostNotificationsPermission_skipsOlderAndroidVersions() {
        assertFalse(
            NotificationPermissionPolicy.shouldRequestPostNotificationsPermission(
                sdkInt = 32,
                permissionGranted = false
            )
        )
    }

    @Test
    fun shouldRequestPostNotificationsPermission_skipsAlreadyGrantedPermission() {
        assertFalse(
            NotificationPermissionPolicy.shouldRequestPostNotificationsPermission(
                sdkInt = 33,
                permissionGranted = true
            )
        )
    }
}
