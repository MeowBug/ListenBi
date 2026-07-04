package app.cat.listen.data.remote

object BilibiliCookieNormalizer {
    fun normalize(input: String): String {
        val trimmed = input.trim()
        if (trimmed.isBlank()) return ""
        return if (trimmed.contains("=")) {
            trimmed
        } else {
            "SESSDATA=$trimmed"
        }
    }
}
