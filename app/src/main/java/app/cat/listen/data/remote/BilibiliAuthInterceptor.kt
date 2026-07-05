package app.cat.listen.data.remote

import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

object BilibiliNetworkConstants {
    const val BASE_URL = "https://api.bilibili.com/"
    const val PASSPORT_BASE_URL = "https://passport.bilibili.com/"
    const val HEADER_USER_AGENT = "User-Agent"
    const val HEADER_REFERER = "Referer"
    const val HEADER_ORIGIN = "Origin"
    const val USER_AGENT =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"
    const val REFERER = "https://www.bilibili.com/"
    const val ORIGIN = "https://www.bilibili.com"
}

class BilibiliAuthInterceptor @Inject constructor(
    private val cookieStore: BilibiliCookieStore
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val cookie = runBlocking { cookieStore.getCookie() }
        val requestBuilder = chain.request().newBuilder()
            .header(BilibiliNetworkConstants.HEADER_USER_AGENT, BilibiliNetworkConstants.USER_AGENT)
            .header(BilibiliNetworkConstants.HEADER_REFERER, BilibiliNetworkConstants.REFERER)
            .header(BilibiliNetworkConstants.HEADER_ORIGIN, BilibiliNetworkConstants.ORIGIN)
        if (cookie.isNotBlank()) {
            requestBuilder.header("Cookie", cookie)
        }
        return chain.proceed(requestBuilder.build())
    }
}
