package com.savemyside.domain.model

data class Record(
    val id: Long = 0,
    val uuid: String = "",
    val timestamp: Long,
    val date: String,
    val note: String? = null,
    val createdAt: Long = 0,
    val updatedAt: Long = 0,
    val details: RecordDetails? = null
)

data class RecordDetails(
    val rating: ExperienceRating? = null,
    val emoji: String? = null,
    val satisfaction: Int? = null, // 1..5 hearts
    val durationMinutes: Int? = null,
    val preparation: String? = null,
    val environment: String? = null,
    val energyThirst: String? = null,
    val outfit: String? = null,
    val position: String? = null,
    val tools: String? = null,
    val lubricant: String? = null,
    val lubricantEffect: String? = null,
    val process: String? = null,
    val releaseFeeling: String? = null,
    val mood: String? = null,
    val discomfort: String? = null,
    val discomfortSource: String? = null
) {
    fun displayEmoji(): String? = emoji?.takeIf { it.isNotBlank() } ?: rating?.emoji

    fun effectiveSatisfaction(): Int? = satisfaction?.takeIf { it in 1..5 } ?: rating?.value

    fun takeUnlessEmpty(): RecordDetails? = takeUnless { it == RecordDetails() }
}

enum class ExperienceRating(val value: Int, val emoji: String, val label: String) {
    VERY_POOR(1, "😖", "很差"),
    POOR(2, "😫", "较差"),
    NEUTRAL(3, "😐", "一般"),
    GOOD(4, "😄", "不错"),
    GREAT(5, "😍", "很好")
}

object SideEmojiCatalog {
    val common: List<String> = listOf("😍", "😋", "🤭", "😘", "😄", "😅", "😐", "😫")

    val groups: List<Pair<String, List<String>>> = listOf(
        "幸福 · 心动" to listOf("😍", "🥰", "😋", "😘", "🤤", "🥹", "😌", "😚", "🥳", "🫠", "😵‍💫"),
        "害羞 · 俏皮" to listOf("🤭", "😳", "🫣", "😏", "😜", "😝", "🤗", "😄"),
        "平淡 · 微妙" to listOf("😅", "😐", "🙃", "😶", "🥱", "😕", "😮‍💨"),
        "疲惫 · 不适" to listOf("😫", "😖", "😣", "😭", "🥺", "😩", "😵", "🤕")
    )

    fun suggestedSatisfaction(emoji: String): Int = when (emoji) {
        "😍", "🥰", "🤤", "🥳", "🫠", "😵‍💫" -> 5
        "😋", "😘", "🤭", "😄", "🥹", "😌", "😚", "😳", "🫣", "😏", "😜", "😝", "🤗" -> 4
        "😅", "😐", "🙃", "😶", "🥱", "😕", "😮‍💨" -> 3
        "😫", "🥺", "😩" -> 2
        "😖", "😣", "😭", "😵", "🤕" -> 1
        else -> 3
    }
}
