package app.cat.listen.ui.home

sealed interface BilibiliVideoInput {
    data class Bvid(val value: String) : BilibiliVideoInput
    data class Aid(val value: Long) : BilibiliVideoInput
    data class Invalid(val message: String) : BilibiliVideoInput
}

object BilibiliVideoInputParser {
    private val bvidRegex = Regex("^BV[0-9A-Za-z]{8,}$")
    private val avRegex = Regex("^av(\\d+)$", RegexOption.IGNORE_CASE)

    fun parse(rawInput: String): BilibiliVideoInput {
        val input = rawInput.trim()
        if (input.matches(bvidRegex)) {
            return BilibiliVideoInput.Bvid(input)
        }
        avRegex.matchEntire(input)?.groupValues?.getOrNull(1)?.toLongOrNull()?.let {
            return BilibiliVideoInput.Aid(it)
        }
        input.toLongOrNull()?.takeIf { it > 0L }?.let {
            return BilibiliVideoInput.Aid(it)
        }
        return BilibiliVideoInput.Invalid("请输入有效的 BV 号或 av 号")
    }
}
