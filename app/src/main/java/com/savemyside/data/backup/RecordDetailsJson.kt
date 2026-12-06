package com.savemyside.data.backup

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.savemyside.domain.model.ExperienceRating
import com.savemyside.domain.model.RecordDetails

// Stable field names for both encrypted storage and portable backups.
internal object RecordDetailsJson {
    fun encode(details: RecordDetails): JsonObject = JsonObject().apply {
        details.rating?.let { addProperty("rating", it.value) }
        details.emoji?.let { addProperty("emoji", it) }
        details.satisfaction?.let { addProperty("satisfaction", it) }
        details.durationMinutes?.let { addProperty("durationMinutes", it) }
        details.preparation?.let { addProperty("preparation", it) }
        details.environment?.let { addProperty("environment", it) }
        details.energyThirst?.let { addProperty("energyThirst", it) }
        details.outfit?.let { addProperty("outfit", it) }
        details.position?.let { addProperty("position", it) }
        details.tools?.let { addProperty("tools", it) }
        details.lubricant?.let { addProperty("lubricant", it) }
        details.lubricantEffect?.let { addProperty("lubricantEffect", it) }
        details.process?.let { addProperty("process", it) }
        details.releaseFeeling?.let { addProperty("releaseFeeling", it) }
        details.mood?.let { addProperty("mood", it) }
        details.discomfort?.let { addProperty("discomfort", it) }
        details.discomfortSource?.let { addProperty("discomfortSource", it) }
    }

    fun decode(element: JsonElement?): RecordDetails? {
        if (element == null || element.isJsonNull) return null
        require(element.isJsonObject)
        val obj = element.asJsonObject
        val rating = obj.optionalInteger("rating")?.let { value ->
            requireNotNull(ExperienceRating.entries.firstOrNull { it.value == value })
        }
        val satisfaction = obj.optionalInteger("satisfaction")?.also { require(it in 1..5) }
        return RecordDetails(
            rating = rating,
            emoji = obj.optionalString("emoji")?.takeIf { it.isNotBlank() },
            satisfaction = satisfaction,
            durationMinutes = obj.optionalInteger("durationMinutes")?.also { require(it > 0) },
            preparation = obj.optionalString("preparation"),
            environment = obj.optionalString("environment"),
            energyThirst = obj.optionalString("energyThirst"),
            outfit = obj.optionalString("outfit"),
            position = obj.optionalString("position"),
            tools = obj.optionalString("tools"),
            lubricant = obj.optionalString("lubricant"),
            lubricantEffect = obj.optionalString("lubricantEffect"),
            process = obj.optionalString("process"),
            releaseFeeling = obj.optionalString("releaseFeeling"),
            mood = obj.optionalString("mood"),
            discomfort = obj.optionalString("discomfort"),
            discomfortSource = obj.optionalString("discomfortSource")
        ).takeUnlessEmpty()
    }

    private fun JsonObject.optionalInteger(name: String): Int? {
        val element = get(name) ?: return null
        if (element.isJsonNull) return null
        require(element.isJsonPrimitive && element.asJsonPrimitive.isNumber)
        return requireNotNull(element.asString.toIntOrNull())
    }
}

internal fun JsonObject.optionalString(name: String): String? {
    val element = get(name) ?: return null
    if (element.isJsonNull) return null
    require(element.isJsonPrimitive && element.asJsonPrimitive.isString)
    return element.asString
}
