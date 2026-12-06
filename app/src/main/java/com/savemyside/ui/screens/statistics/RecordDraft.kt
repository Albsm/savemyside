package com.savemyside.ui.screens.statistics

import com.savemyside.domain.model.ExperienceRating
import com.savemyside.domain.model.Record
import com.savemyside.domain.model.RecordDetails
import com.savemyside.domain.model.SideEmojiCatalog
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle
import java.util.Locale

internal val recordTimeFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)
    .withResolverStyle(ResolverStyle.STRICT)

data class DayCellSummary(
    val emoji: String,
    val count: Int,
    val bestSatisfaction: Int?
)

internal fun summarizeDayRecords(records: List<Record>): DayCellSummary {
    val best = records.maxWith(
        compareBy<Record>(
            { it.details?.effectiveSatisfaction() ?: -1 },
            { it.timestamp }
        )
    )
    val emoji = best.details?.displayEmoji() ?: "✨"
    val bestScore = records.mapNotNull { it.details?.effectiveSatisfaction() }.maxOrNull()
    return DayCellSummary(
        emoji = emoji,
        count = records.size,
        bestSatisfaction = bestScore
    )
}

internal data class RecordDraft(
    val date: String,
    val time: String,
    val rating: ExperienceRating? = null,
    val emoji: String = "",
    val satisfaction: Int? = null,
    val duration: String = "",
    val preparation: String = "",
    val environment: String = "",
    val energyThirst: String = "",
    val outfit: String = "",
    val position: String = "",
    val tools: String = "",
    val lubricant: String = "",
    val lubricantEffect: String = "",
    val process: String = "",
    val releaseFeeling: String = "",
    val mood: String = "",
    val discomfort: String = "",
    val discomfortSource: String = "",
    val note: String = ""
) {
    private val minutes: Int?
        get() = duration.trim().toIntOrNull()?.takeIf { it > 0 }

    val hasInvalidDuration: Boolean
        get() = duration.isNotBlank() && minutes == null

    fun selectEmoji(selected: String?): RecordDraft {
        if (selected.isNullOrBlank()) {
            return copy(emoji = "", rating = null)
        }
        val nextSatisfaction = satisfaction ?: SideEmojiCatalog.suggestedSatisfaction(selected)
        return copy(emoji = selected, satisfaction = nextSatisfaction)
    }

    fun toRecord(zone: ZoneId, original: Record? = null): Record? {
        if (hasInvalidDuration) return null

        val dateTime = try {
            val calendarDate = LocalDate.parse(date.trim()).takeIf { it.year in 1..9999 } ?: return null
            LocalDateTime.of(calendarDate, LocalTime.parse(time.trim(), recordTimeFormat))
        } catch (_: DateTimeParseException) {
            return null
        }

        val dateKey = dateTime.toLocalDate().toString()
        val timestamp = if (original != null && dateKey == original.date && time.trim() == original.timeLabel(zone)) {
            original.timestamp
        } else {
            val offset = zone.rules.getValidOffsets(dateTime).firstOrNull() ?: return null
            dateTime.toInstant(offset).toEpochMilli().takeIf { it > 0 } ?: return null
        }

        val effectiveEmoji = emoji.optionalText()
        val validSatisfaction = satisfaction?.takeIf { it in 1..5 }
        val details = RecordDetails(
            rating = rating,
            emoji = effectiveEmoji,
            satisfaction = validSatisfaction,
            durationMinutes = minutes,
            preparation = preparation.optionalText(),
            environment = environment.optionalText(),
            energyThirst = energyThirst.optionalText(),
            outfit = outfit.optionalText(),
            position = position.optionalText(),
            tools = tools.optionalText(),
            lubricant = lubricant.optionalText(),
            lubricantEffect = lubricantEffect.optionalText(),
            process = process.optionalText(),
            releaseFeeling = releaseFeeling.optionalText(),
            mood = mood.optionalText(),
            discomfort = discomfort.optionalText(),
            discomfortSource = discomfortSource.optionalText()
        ).takeUnlessEmpty()

        return (original ?: Record(timestamp = timestamp, date = dateKey)).copy(
            timestamp = timestamp,
            date = dateKey,
            note = note.optionalText(),
            details = details
        )
    }

    companion object {
        fun fromRecord(record: Record, zone: ZoneId): RecordDraft {
            val details = record.details
            return RecordDraft(
                date = record.date,
                time = record.timeLabel(zone),
                rating = details?.rating,
                emoji = details?.displayEmoji().orEmpty(),
                satisfaction = details?.effectiveSatisfaction(),
                duration = details?.durationMinutes?.toString().orEmpty(),
                preparation = details?.preparation.orEmpty(),
                environment = details?.environment.orEmpty(),
                energyThirst = details?.energyThirst.orEmpty(),
                outfit = details?.outfit.orEmpty(),
                position = details?.position.orEmpty(),
                tools = details?.tools.orEmpty(),
                lubricant = details?.lubricant.orEmpty(),
                lubricantEffect = details?.lubricantEffect.orEmpty(),
                process = details?.process.orEmpty(),
                releaseFeeling = details?.releaseFeeling.orEmpty(),
                mood = details?.mood.orEmpty(),
                discomfort = details?.discomfort.orEmpty(),
                discomfortSource = details?.discomfortSource.orEmpty(),
                note = record.note.orEmpty()
            )
        }
    }
}

internal fun Record.timeLabel(zone: ZoneId = ZoneId.systemDefault()): String =
    Instant.ofEpochMilli(timestamp).atZone(zone).format(recordTimeFormat)

private fun String.optionalText(): String? = trim().takeIf { it.isNotEmpty() }
