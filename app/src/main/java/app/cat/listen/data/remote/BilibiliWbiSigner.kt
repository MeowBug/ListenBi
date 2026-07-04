package app.cat.listen.data.remote

import java.net.URLEncoder
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BilibiliWbiSigner @Inject constructor(
    private val keyProvider: BilibiliWbiKeyProvider
) {
    constructor(imgKey: String, subKey: String) : this(StaticBilibiliWbiKeyProvider(imgKey, subKey))

    fun signParams(
        params: Map<String, String>,
        timestampSeconds: Long = System.currentTimeMillis() / 1_000L
    ): Map<String, String> {
        val mixinKey = getMixinKey(keyProvider.imgKey + keyProvider.subKey)
        val sanitized = params
            .mapValues { (_, value) -> value.filterNot { it in "!'()*" } }
            .plus("wts" to timestampSeconds.toString())
            .toSortedMap()
        val query = sanitized.entries.joinToString("&") { (key, value) ->
            "${urlEncode(key)}=${urlEncode(value)}"
        }
        val signature = md5(query + mixinKey)
        return sanitized + ("w_rid" to signature)
    }

    private fun getMixinKey(origin: String): String {
        return MIXIN_KEY_ENC_TAB.asIterable().mapNotNull { index -> origin.getOrNull(index) }
            .joinToString("")
            .take(32)
    }

    private fun urlEncode(value: String): String {
        return URLEncoder.encode(value, Charsets.UTF_8.name()).replace("+", "%20")
    }

    private fun md5(value: String): String {
        val digest = MessageDigest.getInstance("MD5").digest(value.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }

    private companion object {
        val MIXIN_KEY_ENC_TAB = intArrayOf(
            46, 47, 18, 2, 53, 8, 23, 32,
            15, 50, 10, 31, 58, 3, 45, 35,
            27, 43, 5, 49, 33, 9, 42, 19,
            29, 28, 14, 39, 12, 38, 41, 13,
            37, 48, 7, 16, 24, 55, 40, 61,
            26, 17, 0, 1, 60, 51, 30, 4,
            22, 25, 54, 21, 56, 59, 6, 63,
            57, 62, 11, 36, 20, 34, 44, 52
        )
    }
}

interface BilibiliWbiKeyProvider {
    val imgKey: String
    val subKey: String
}

private class StaticBilibiliWbiKeyProvider(
    override val imgKey: String,
    override val subKey: String
) : BilibiliWbiKeyProvider
