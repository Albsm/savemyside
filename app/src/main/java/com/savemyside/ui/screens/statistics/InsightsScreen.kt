package com.savemyside.ui.screens.statistics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.savemyside.domain.model.Record
import com.savemyside.ui.components.CuteCard
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsightsScreen(
    viewModel: StatisticsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val tabs = listOf("高光回忆", "体验关联", "不适复盘", "温和趋势")
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = "回忆与评估",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "左右滑动切换统计维度，纵向滑动查看明细",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        PrimaryScrollableTabRow(
            selectedTabIndex = pagerState.currentPage,
            edgePadding = 16.dp,
            containerColor = MaterialTheme.colorScheme.background
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = pagerState.currentPage == index,
                    onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                    text = { Text(title) }
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { page ->
            when (page) {
                0 -> HighlightsPage(uiState.insights.highlightRecords)
                1 -> CorrelationPage(uiState.insights)
                2 -> DiscomfortReviewPage(uiState.insights)
                3 -> GentleTrendPage(uiState)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HighlightsPage(highlights: List<Record>) {
    var selectedEmoji by remember { mutableStateOf<String?>(null) }
    val availableEmojis = remember(highlights) {
        highlights.mapNotNull { it.details?.displayEmoji() }.distinct()
    }
    val filtered = remember(highlights, selectedEmoji) {
        if (selectedEmoji == null) highlights
        else highlights.filter { it.details?.displayEmoji() == selectedEmoji }
    }

    if (highlights.isEmpty()) {
        EmptyInsightPlaceholder("还没有 4 颗爱心以上的高光回忆哦，记录并点亮爱心就会出现在这里 ✨")
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (availableEmojis.isNotEmpty()) {
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = selectedEmoji == null,
                        onClick = { selectedEmoji = null },
                        label = { Text("全部高光 (${highlights.size})") }
                    )
                    availableEmojis.forEach { emoji ->
                        FilterChip(
                            selected = selectedEmoji == emoji,
                            onClick = { selectedEmoji = if (selectedEmoji == emoji) null else emoji },
                            label = { Text(emoji, fontSize = 16.sp) }
                        )
                    }
                }
            }
        }

        items(filtered, key = { it.id }) { record ->
            RecordTimelineCard(record = record, showDate = true)
        }
    }
}

@Composable
private fun CorrelationPage(insights: InsightsSummary) {
    val hasAny = insights.toolStats.isNotEmpty() ||
        insights.positionStats.isNotEmpty() ||
        insights.lubricantStats.isNotEmpty() ||
        insights.outfitStats.isNotEmpty() ||
        insights.durationBuckets.isNotEmpty()

    if (!hasAny) {
        EmptyInsightPlaceholder("记录一些道具、体位、润滑剂、服装或时长后，这里会帮你整理出最舒服的偏好组合 ✨")
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (insights.toolStats.isNotEmpty()) {
            item { StatRankingCard("道具 / 工具 · 平均幸福度", insights.toolStats) }
        }
        if (insights.positionStats.isNotEmpty()) {
            item { StatRankingCard("体位 · 平均幸福度", insights.positionStats) }
        }
        if (insights.lubricantStats.isNotEmpty()) {
            item { StatRankingCard("润滑剂 · 平均幸福度", insights.lubricantStats) }
        }
        if (insights.outfitStats.isNotEmpty()) {
            item { StatRankingCard("服装 · 平均幸福度", insights.outfitStats) }
        }
        if (insights.durationBuckets.isNotEmpty()) {
            item { StatRankingCard("时长区间 · 平均幸福度", insights.durationBuckets) }
        }
    }
}

@Composable
private fun DiscomfortReviewPage(insights: InsightsSummary) {
    if (insights.discomfortRecords.isEmpty()) {
        EmptyInsightPlaceholder("目前没有记录到不适感，继续按让自己舒服的节奏享受就好 💗")
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (insights.discomfortReasons.isNotEmpty()) {
            item { StatRankingCard("常见不适来源（方便以后避雷）", insights.discomfortReasons, showScore = false) }
        }
        if (insights.discomfortTypes.isNotEmpty()) {
            item { StatRankingCard("出现过的不适感", insights.discomfortTypes, showScore = false) }
        }
        item {
            Text(
                text = "相关记录明细 (${insights.discomfortRecords.size})",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        items(insights.discomfortRecords, key = { it.id }) { record ->
            RecordTimelineCard(record = record, showDate = true)
        }
    }
}

@Composable
private fun GentleTrendPage(state: StatisticsUiState) {
    val insights = state.insights
    if (state.totalCount == 0) {
        EmptyInsightPlaceholder("开始记录后，这里会安静地展示你的月度节奏、常用时段与平均体验")
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricTile(
                    title = "累计记录",
                    value = "${state.totalCount}",
                    unit = "次",
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    title = "平均幸福度",
                    value = insights.averageSatisfaction?.let { String.format("%.1f", it) } ?: "—",
                    unit = "/ 5",
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    title = "平均时长",
                    value = insights.averageDurationMinutes?.toString() ?: "—",
                    unit = "分钟",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (insights.monthlyTrends.isNotEmpty()) {
            item {
                val maxMonthCount = insights.monthlyTrends.maxOf { it.count }.coerceAtLeast(1)
                CuteCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "近月节奏",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        insights.monthlyTrends.forEach { trend ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${trend.month.year}年${trend.month.monthValue}月",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    val scorePart = trend.averageSatisfaction?.let { String.format(" · 均分 %.1f", it) }.orEmpty()
                                    Text(
                                        text = "${trend.count} 次$scorePart",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { trend.count.toFloat() / maxMonthCount },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (insights.timeOfDayStats.isNotEmpty()) {
            item { StatRankingCard("常用时段分布", insights.timeOfDayStats) }
        }
    }
}

@Composable
private fun MetricTile(
    title: String,
    value: String,
    unit: String,
    modifier: Modifier = Modifier
) {
    CuteCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = unit,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun StatRankingCard(
    title: String,
    stats: List<TagScoreStat>,
    showScore: Boolean = true
) {
    val maxCount = stats.maxOf { it.count }.coerceAtLeast(1)
    CuteCard {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            stats.take(8).forEach { stat ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stat.tag,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        val scoreText = if (showScore && stat.averageSatisfaction != null) {
                            String.format("💗 %.1f · ", stat.averageSatisfaction)
                        } else ""
                        Text(
                            text = "${scoreText}${stat.count} 次",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    LinearProgressIndicator(
                        progress = {
                            if (showScore && stat.averageSatisfaction != null) {
                                (stat.averageSatisfaction / 5f).coerceIn(0f, 1f)
                            } else {
                                stat.count.toFloat() / maxCount
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyInsightPlaceholder(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        CuteCard {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
