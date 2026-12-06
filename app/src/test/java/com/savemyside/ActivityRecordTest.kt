package com.savemyside

import com.savemyside.data.backup.RecordBackup
import com.savemyside.domain.model.AnatomyModules
import com.savemyside.domain.model.ExperienceRating
import com.savemyside.domain.model.Record
import com.savemyside.domain.model.RecordDetails
import com.savemyside.domain.model.TagCategory
import com.savemyside.domain.model.TagOptionCatalog
import com.savemyside.ui.screens.statistics.RecordDraft
import com.savemyside.ui.screens.statistics.computeInsights
import com.savemyside.ui.screens.statistics.summarizeDayRecords
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

class ActivityRecordTest {
    private val shanghai = ZoneId.of("Asia/Shanghai")

    @Test
    fun selectedCalendarDateAndOptionalFieldsAreSaved() {
        val record = requireNotNull(RecordDraft(
            date = "2026-02-28",
            time = "23:30",
            emoji = "😍",
            satisfaction = 5,
            duration = " 25 ",
            preparation = " 洗澡清洁 ",
            environment = " 卧室床上 ",
            energyThirst = " 精力充沛 ",
            outfit = " 丝袜/长筒袜 ",
            position = " 侧卧 ",
            tools = " 跳蛋 ",
            lubricant = " 水基润滑液 ",
            lubricantEffect = " 顺滑持久 ",
            process = " 第一段\n第二段 ",
            releaseFeeling = " 余韵很久 ",
            mood = " 放松治愈 ",
            discomfort = " 轻微酸胀 ",
            discomfortSource = " 时长过长 ",
            note = " 备注 "
        ).toRecord(shanghai))

        assertEquals("2026-02-28", record.date)
        assertEquals(Instant.parse("2026-02-28T15:30:00Z").toEpochMilli(), record.timestamp)
        assertEquals("备注", record.note)
        assertEquals(
            RecordDetails(
                emoji = "😍",
                satisfaction = 5,
                durationMinutes = 25,
                preparation = "洗澡清洁",
                environment = "卧室床上",
                energyThirst = "精力充沛",
                outfit = "丝袜/长筒袜",
                position = "侧卧",
                tools = "跳蛋",
                lubricant = "水基润滑液",
                lubricantEffect = "顺滑持久",
                process = "第一段\n第二段",
                releaseFeeling = "余韵很久",
                mood = "放松治愈",
                discomfort = "轻微酸胀",
                discomfortSource = "时长过长"
            ),
            record.details
        )
    }

    @Test
    fun blankDetailsAreAllowedAndInvalidDateTimeAndDurationAreRejected() {
        val draft = RecordDraft(date = "2024-02-29", time = "08:05")
        assertNotNull(draft.toRecord(shanghai))
        assertNull(draft.toRecord(shanghai)?.details)
        assertNull(draft.copy(date = "2026-02-29").toRecord(shanghai))
        assertNull(draft.copy(time = "24:00").toRecord(shanghai))
        listOf("0", "-1", "3.5", "9999999999").forEach { duration ->
            assertNull(draft.copy(duration = duration).toRecord(shanghai))
        }
    }

    @Test
    fun editingExistingRecordCanClearDetailsAndPreservesIdentityAndTimestamp() {
        val original = Record(
            id = 9,
            uuid = "original",
            timestamp = Instant.parse("2026-02-28T23:20:45Z").toEpochMilli(),
            date = "2026-02-28",
            createdAt = 1,
            updatedAt = 2,
            details = RecordDetails(rating = ExperienceRating.POOR)
        )
        val draft = RecordDraft.fromRecord(original, shanghai)
        assertEquals("2026-02-28", draft.date)
        assertEquals(ExperienceRating.POOR, draft.rating)
        assertEquals(ExperienceRating.POOR.emoji, draft.emoji)
        assertEquals(2, draft.satisfaction)
        assertEquals(
            original.copy(details = null),
            draft.copy(rating = null, emoji = "", satisfaction = null).toRecord(shanghai, original)
        )
        assertEquals("2026-03-02", draft.copy(date = "2026-03-02").toRecord(shanghai, original)?.date)
    }

    @Test
    fun currentBackupRoundTripsAllDetailsAndStoredCalendarDate() {
        val record = Record(
            uuid = "sample",
            timestamp = Instant.parse("2026-02-28T23:20:00Z").toEpochMilli(),
            date = "2026-02-28",
            note = "原备注",
            createdAt = 1,
            updatedAt = 2,
            details = RecordDetails(
                rating = ExperienceRating.GREAT,
                emoji = "🥰",
                satisfaction = 5,
                durationMinutes = 30,
                preparation = "洗澡清洁",
                environment = "暖光氛围",
                energyThirst = "睡前放松",
                outfit = "裙装/女装",
                position = "体位",
                tools = "工具",
                lubricant = "水基润滑液",
                lubricantEffect = "顺滑持久",
                process = "流程\n第二行",
                releaseFeeling = "余韵很久",
                mood = "放松治愈",
                discomfort = "不适",
                discomfortSource = "来源"
            )
        )
        assertEquals(listOf(record), RecordBackup.decode(RecordBackup.encode(listOf(record), 10), shanghai))
    }

    @Test
    fun legacyBackupRestoresNoteWithNoDetails() {
        val json = """{"version":1,"exportedAt":10,"records":[{"uuid":"old","timestamp":1709253000000,"note":"旧备注","createdAt":1,"updatedAt":2}]}"""
        val record = RecordBackup.decode(json, shanghai).single()
        assertEquals("旧备注", record.note)
        assertEquals("2024-03-01", record.date)
        assertNull(record.details)
    }

    @Test
    fun backupRejectsMalformedDetailsBeforeReplacingRecords() {
        val json = """{"version":2,"records":[{"uuid":"bad","date":"2026-02-28","timestamp":1709253000000,"createdAt":1,"updatedAt":2,"details":{"durationMinutes":5.5}}]}"""
        assertThrows(IllegalArgumentException::class.java) { RecordBackup.decode(json, shanghai) }
    }

    @Test
    fun anatomyModulesControlTagVisibilityAndProstateWording() {
        val analWithoutPenis = TagOptionCatalog.optionsFor(
            category = TagCategory.TOOLS,
            modules = AnatomyModules(analProstate = true)
        )
        assertTrue("拉珠" in analWithoutPenis)
        assertFalse("前列腺按摩器" in analWithoutPenis)

        val analWithPenis = TagOptionCatalog.optionsFor(
            category = TagCategory.TOOLS,
            modules = AnatomyModules(penis = true, analProstate = true),
            customTags = mapOf(TagCategory.TOOLS.key to listOf("专属小道具"))
        )
        assertTrue("前列腺按摩器" in analWithPenis)
        assertTrue("飞机杯/名器" in analWithPenis)
        assertTrue("专属小道具" in analWithPenis)
    }

    @Test
    fun daySummaryPicksHighestSatisfactionEmojiAndCountsRecords() {
        val r1 = Record(
            id = 1,
            timestamp = 1000L,
            date = "2026-12-06",
            details = RecordDetails(emoji = "😐", satisfaction = 3)
        )
        val r2 = Record(
            id = 2,
            timestamp = 2000L,
            date = "2026-12-06",
            details = RecordDetails(emoji = "😍", satisfaction = 5)
        )
        val summary = summarizeDayRecords(listOf(r1, r2))
        assertEquals("😍", summary.emoji)
        assertEquals(2, summary.count)
        assertEquals(5, summary.bestSatisfaction)
    }

    @Test
    fun insightsComputeHighlightsCorrelationsAndDiscomfortExcludingNone() {
        val records = listOf(
            Record(
                id = 1,
                timestamp = Instant.parse("2026-12-01T14:00:00Z").toEpochMilli(),
                date = "2026-12-01",
                details = RecordDetails(
                    emoji = "😍",
                    satisfaction = 5,
                    durationMinutes = 20,
                    tools = "跳蛋、纯手动",
                    discomfort = "无不适"
                )
            ),
            Record(
                id = 2,
                timestamp = Instant.parse("2026-12-02T14:00:00Z").toEpochMilli(),
                date = "2026-12-02",
                details = RecordDetails(
                    emoji = "😫",
                    satisfaction = 2,
                    durationMinutes = 40,
                    tools = "跳蛋",
                    discomfort = "摩擦/干涩感",
                    discomfortSource = "润滑不足"
                )
            )
        )
        val summary = computeInsights(records, shanghai)
        assertEquals(1, summary.highlightRecords.size)
        assertEquals(1L, summary.highlightRecords.single().id)
        assertEquals(1, summary.discomfortRecords.size)
        assertEquals("润滑不足", summary.discomfortReasons.single().tag)
        assertEquals(3.5f, summary.averageSatisfaction)
        assertEquals(30, summary.averageDurationMinutes)
    }
}
