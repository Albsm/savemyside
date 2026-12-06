package com.savemyside.ui.screens.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.savemyside.domain.model.AnatomyModules
import com.savemyside.domain.model.Record
import com.savemyside.domain.model.TagCategory
import com.savemyside.domain.model.TagOptionCatalog
import com.savemyside.domain.model.UserSettings
import com.savemyside.domain.repository.RecordRepository
import com.savemyside.domain.repository.UserSettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import javax.inject.Inject

data class TagScoreStat(
    val tag: String,
    val count: Int,
    val averageSatisfaction: Float?
)

data class MonthlyTrendStat(
    val month: YearMonth,
    val count: Int,
    val averageSatisfaction: Float?,
    val averageDuration: Int?
)

data class InsightsSummary(
    val highlightRecords: List<Record> = emptyList(),
    val toolStats: List<TagScoreStat> = emptyList(),
    val positionStats: List<TagScoreStat> = emptyList(),
    val lubricantStats: List<TagScoreStat> = emptyList(),
    val outfitStats: List<TagScoreStat> = emptyList(),
    val durationBuckets: List<TagScoreStat> = emptyList(),
    val discomfortRecords: List<Record> = emptyList(),
    val discomfortReasons: List<TagScoreStat> = emptyList(),
    val discomfortTypes: List<TagScoreStat> = emptyList(),
    val monthlyTrends: List<MonthlyTrendStat> = emptyList(),
    val timeOfDayStats: List<TagScoreStat> = emptyList(),
    val averageSatisfaction: Float? = null,
    val averageDurationMinutes: Int? = null
)

data class StatisticsUiState(
    val allRecords: List<Record> = emptyList(),
    val monthSummaries: Map<LocalDate, DayCellSummary> = emptyMap(),
    val visibleMonth: LocalDate = LocalDate.now().withDayOfMonth(1),
    val selectedDate: LocalDate? = null,
    val selectedDateRecords: List<Record> = emptyList(),
    val totalCount: Int = 0,
    val monthCount: Int = 0,
    val anatomyModules: AnatomyModules = AnatomyModules(),
    val customTags: Map<String, List<String>> = emptyMap(),
    val insights: InsightsSummary = InsightsSummary(),
    val loading: Boolean = false
)

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val recordRepository: RecordRepository,
    private val userSettingsRepository: UserSettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatisticsUiState(loading = true))
    val uiState: StateFlow<StatisticsUiState> = _uiState.asStateFlow()

    private val visibleMonth = MutableStateFlow(LocalDate.now().withDayOfMonth(1))
    private val selectedDate = MutableStateFlow<LocalDate?>(null)
    private val savedDrafts = mutableMapOf<String, RecordDraft>()

    internal fun getSavedDraft(key: String): RecordDraft? = savedDrafts[key]

    internal fun saveDraft(key: String, draft: RecordDraft) {
        savedDrafts[key] = draft
    }

    internal fun clearDraft(key: String) {
        savedDrafts.remove(key)
    }

    init {
        observeData()
    }

    private fun observeData() {
        viewModelScope.launch {
            combine(
                recordRepository.observeAllRecords(),
                userSettingsRepository.observeSettings(),
                visibleMonth,
                selectedDate
            ) { records, settings, month, selected ->
                val monthPrefix = "${month.year}-${month.monthValue.toString().padStart(2, '0')}-"
                val monthRecords = records.filter { it.date.startsWith(monthPrefix) }
                val monthSummaries = monthRecords
                    .groupBy { LocalDate.parse(it.date) }
                    .mapValues { (_, list) -> summarizeDayRecords(list) }
                val selectedRecords = selected?.let { date ->
                    val key = date.toString()
                    records.filter { it.date == key }.sortedBy { it.timestamp }
                }.orEmpty()

                StatisticsUiState(
                    allRecords = records,
                    monthSummaries = monthSummaries,
                    visibleMonth = month,
                    selectedDate = selected,
                    selectedDateRecords = selectedRecords,
                    totalCount = records.size,
                    monthCount = monthRecords.size,
                    anatomyModules = settings.anatomyModules,
                    customTags = settings.customTags,
                    insights = computeInsights(records),
                    loading = false
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun showPreviousMonth() {
        visibleMonth.value = visibleMonth.value.minusMonths(1)
    }

    fun showNextMonth() {
        visibleMonth.value = visibleMonth.value.plusMonths(1)
    }

    fun showCurrentMonth() {
        visibleMonth.value = LocalDate.now().withDayOfMonth(1)
    }

    fun selectDate(date: LocalDate) {
        selectedDate.value = date
    }

    fun clearSelectedDate() {
        selectedDate.value = null
    }

    suspend fun saveRecord(record: Record) {
        withContext(Dispatchers.IO) {
            if (record.id == 0L) {
                recordRepository.addRecord(record)
            } else {
                recordRepository.updateRecord(record)
            }
        }
        val date = LocalDate.parse(record.date)
        visibleMonth.value = date.withDayOfMonth(1)
    }

    fun deleteRecord(id: Long) {
        viewModelScope.launch {
            recordRepository.deleteRecord(id)
        }
    }

    fun addCustomTag(category: TagCategory, tag: String) {
        val clean = tag.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            val current = userSettingsRepository.getSettings() ?: UserSettings()
            val updatedMap = current.customTags.toMutableMap()
            val list = updatedMap[category.key].orEmpty().toMutableList()
            if (clean !in list) {
                list.add(clean)
                updatedMap[category.key] = list
                userSettingsRepository.saveSettings(current.copy(customTags = updatedMap))
            }
        }
    }
}

internal fun computeInsights(
    records: List<Record>,
    zone: ZoneId = ZoneId.systemDefault()
): InsightsSummary {
    if (records.isEmpty()) return InsightsSummary()

    val scores = records.mapNotNull { it.details?.effectiveSatisfaction() }
    val durations = records.mapNotNull { it.details?.durationMinutes }

    val highlightRecords = records
        .filter { (it.details?.effectiveSatisfaction() ?: 0) >= 4 }
        .sortedWith(
            compareByDescending<Record> { it.details?.effectiveSatisfaction() ?: 0 }
                .thenByDescending { it.timestamp }
        )

    fun aggregateTokens(selector: (Record) -> String?): List<TagScoreStat> {
        val grouped = linkedMapOf<String, MutableList<Record>>()
        records.forEach { record ->
            TagOptionCatalog.splitTokens(selector(record)).forEach { token ->
                grouped.getOrPut(token) { mutableListOf() }.add(record)
            }
        }
        return grouped.map { (tag, list) ->
            val tagScores = list.mapNotNull { it.details?.effectiveSatisfaction() }
            TagScoreStat(
                tag = tag,
                count = list.size,
                averageSatisfaction = tagScores.takeIf { it.isNotEmpty() }?.average()?.toFloat()
            )
        }.sortedWith(
            compareByDescending<TagScoreStat> { it.averageSatisfaction ?: -1f }
                .thenByDescending { it.count }
        )
    }

    val durationBuckets = records
        .filter { it.details?.durationMinutes != null }
        .groupBy { record ->
            val min = record.details?.durationMinutes ?: 0
            when {
                min < 10 -> "10 分钟以内"
                min < 25 -> "10–25 分钟"
                min < 45 -> "25–45 分钟"
                else -> "45 分钟以上"
            }
        }
        .map { (bucket, list) ->
            val bucketScores = list.mapNotNull { it.details?.effectiveSatisfaction() }
            TagScoreStat(
                tag = bucket,
                count = list.size,
                averageSatisfaction = bucketScores.takeIf { it.isNotEmpty() }?.average()?.toFloat()
            )
        }
        .sortedByDescending { it.averageSatisfaction ?: -1f }

    val discomfortRecords = records.filter { record ->
        val discomfortTokens = TagOptionCatalog.splitTokens(record.details?.discomfort)
            .filterNot { it == "无不适" }
        val sourceTokens = TagOptionCatalog.splitTokens(record.details?.discomfortSource)
        discomfortTokens.isNotEmpty() || sourceTokens.isNotEmpty()
    }

    val discomfortTypes = run {
        val grouped = linkedMapOf<String, Int>()
        discomfortRecords.forEach { record ->
            TagOptionCatalog.splitTokens(record.details?.discomfort)
                .filterNot { it == "无不适" }
                .forEach { token -> grouped[token] = (grouped[token] ?: 0) + 1 }
        }
        grouped.entries
            .map { TagScoreStat(it.key, it.value, null) }
            .sortedByDescending { it.count }
    }

    val discomfortReasons = run {
        val grouped = linkedMapOf<String, Int>()
        discomfortRecords.forEach { record ->
            TagOptionCatalog.splitTokens(record.details?.discomfortSource)
                .forEach { token -> grouped[token] = (grouped[token] ?: 0) + 1 }
        }
        grouped.entries
            .map { TagScoreStat(it.key, it.value, null) }
            .sortedByDescending { it.count }
    }

    val monthlyTrends = records
        .groupBy { YearMonth.from(LocalDate.parse(it.date)) }
        .map { (ym, list) ->
            val monthScores = list.mapNotNull { it.details?.effectiveSatisfaction() }
            val monthDurations = list.mapNotNull { it.details?.durationMinutes }
            MonthlyTrendStat(
                month = ym,
                count = list.size,
                averageSatisfaction = monthScores.takeIf { it.isNotEmpty() }?.average()?.toFloat(),
                averageDuration = monthDurations.takeIf { it.isNotEmpty() }?.average()?.toInt()
            )
        }
        .sortedByDescending { it.month }
        .take(6)

    val timeOfDayStats = records
        .groupBy { record ->
            val hour = Instant.ofEpochMilli(record.timestamp).atZone(zone).hour
            when (hour) {
                in 5..10 -> "清晨 / 上午"
                in 11..13 -> "午间"
                in 14..18 -> "下午"
                in 19..22 -> "晚间"
                else -> "深夜 / 凌晨"
            }
        }
        .map { (slot, list) ->
            val slotScores = list.mapNotNull { it.details?.effectiveSatisfaction() }
            TagScoreStat(
                tag = slot,
                count = list.size,
                averageSatisfaction = slotScores.takeIf { it.isNotEmpty() }?.average()?.toFloat()
            )
        }
        .sortedByDescending { it.count }

    return InsightsSummary(
        highlightRecords = highlightRecords,
        toolStats = aggregateTokens { it.details?.tools },
        positionStats = aggregateTokens { it.details?.position },
        lubricantStats = aggregateTokens { it.details?.lubricant },
        outfitStats = aggregateTokens { it.details?.outfit },
        durationBuckets = durationBuckets,
        discomfortRecords = discomfortRecords,
        discomfortReasons = discomfortReasons,
        discomfortTypes = discomfortTypes,
        monthlyTrends = monthlyTrends,
        timeOfDayStats = timeOfDayStats,
        averageSatisfaction = scores.takeIf { it.isNotEmpty() }?.average()?.toFloat(),
        averageDurationMinutes = durations.takeIf { it.isNotEmpty() }?.average()?.toInt()
    )
}
