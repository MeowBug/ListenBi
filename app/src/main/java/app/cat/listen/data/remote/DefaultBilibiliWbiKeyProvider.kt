package app.cat.listen.data.remote

import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultBilibiliWbiKeyProvider @Inject constructor(
    private val apiService: BilibiliApiService
) : BilibiliWbiKeyProvider {
    @Volatile
    private var cachedKeys: Pair<String, String>? = null

    override val imgKey: String
        get() = loadKeys().first

    override val subKey: String
        get() = loadKeys().second

    private fun loadKeys(): Pair<String, String> {
        cachedKeys?.let { return it }
        return runBlocking {
            val nav = apiService.getNav().data
            val keys = Pair(
                extractKey(nav?.wbiImage?.imgUrl),
                extractKey(nav?.wbiImage?.subUrl)
            )
            cachedKeys = keys
            keys
        }
    }

    private fun extractKey(url: String?): String {
        return url
            ?.substringAfterLast("/")
            ?.substringBefore(".")
            .orEmpty()
    }
}
