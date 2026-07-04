package app.cat.listen.data.remote

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Test

class BilibiliRemoteDataSourceTest {

    @Test
    fun parseNavForLoginCheck_keepsAnonymousNavDataWhenApiReturnsNotLoggedIn() = runTest {
        val response = BilibiliResponse(
            code = -101,
            message = "账号未登录",
            data = BilibiliNavDto(isLogin = false)
        )

        val nav = response.requireNavForLoginCheck()

        assertFalse(nav.isLogin)
    }
}
