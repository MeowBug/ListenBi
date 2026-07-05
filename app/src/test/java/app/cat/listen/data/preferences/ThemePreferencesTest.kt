package app.cat.listen.data.preferences

import org.junit.Assert.assertEquals
import org.junit.Test

class ThemePreferencesTest {

    @Test
    fun fromStorageValue_returnsDefaultForBlankOrUnknownValue() {
        assertEquals(AppThemeMode.DEFAULT, AppThemeMode.fromStorageValue(""))
        assertEquals(AppThemeMode.DEFAULT, AppThemeMode.fromStorageValue("unknown"))
    }

    @Test
    fun fromStorageValue_restoresNightMode() {
        assertEquals(AppThemeMode.NIGHT, AppThemeMode.fromStorageValue("night"))
    }

    @Test
    fun label_describesCurrentSetting() {
        assertEquals("默认方案", AppThemeMode.DEFAULT.label)
        assertEquals("黑夜模式", AppThemeMode.NIGHT.label)
    }
}
