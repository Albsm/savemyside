package com.savemyside.ui.screens.privacy

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.savemyside.domain.model.Record
import com.savemyside.ui.components.CuteCard
import com.savemyside.ui.screens.statistics.summarizeDayRecords
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun DisguiseCalendarScreen(
    records: List<Record>,
    onUnlock: () -> Unit
) {
    var visibleMonth by remember { mutableStateOf(YearMonth.now()) }
    var tapCount by remember { mutableIntStateOf(0) }
    var lastTapAt by remember { mutableLongStateOf(0L) }

    val daySummaries = remember(records, visibleMonth) {
        val prefix = "${visibleMonth.year}-${visibleMonth.monthValue.toString().padStart(2, '0')}-"
        records.filter { it.date.startsWith(prefix) }
            .groupBy { LocalDate.parse(it.date) }
            .mapValues { (_, list) -> summarizeDayRecords(list) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Side",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )

                // Secret trigger: tap 😍 5 times in a row to enter the real app.
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable {
                            val now = System.currentTimeMillis()
                            tapCount = if (now - lastTapAt <= 2500L) tapCount + 1 else 1
                            lastTapAt = now
                            if (tapCount >= 5) {
                                tapCount = 0
                                onUnlock()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "😍", fontSize = 24.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            CuteCard {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { visibleMonth = visibleMonth.minusMonths(1) }) {
                            Icon(Icons.Rounded.ChevronLeft, contentDescription = "上个月")
                        }
                        Text(
                            text = "${visibleMonth.year}年${visibleMonth.monthValue}月",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        IconButton(onClick = { visibleMonth = visibleMonth.plusMonths(1) }) {
                            Icon(Icons.Rounded.ChevronRight, contentDescription = "下个月")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("一", "二", "三", "四", "五", "六", "日").forEach { day ->
                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                Text(
                                    text = day,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val firstDay = visibleMonth.atDay(1)
                    val paddingDays = firstDay.dayOfWeek.value - 1
                    val cells = List(paddingDays) { null } +
                        (1..visibleMonth.lengthOfMonth()).map { visibleMonth.atDay(it) }
                    val today = LocalDate.now()

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        cells.chunked(7).forEach { week ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                repeat(7) { idx ->
                                    val date = week.getOrNull(idx)
                                    val cellModifier = Modifier.weight(1f).aspectRatio(1f)
                                    if (date == null) {
                                        Spacer(cellModifier)
                                    } else {
                                        val summary = daySummaries[date]
                                        val isToday = date == today
                                        Box(
                                            modifier = cellModifier
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(
                                                    when {
                                                        isToday -> MaterialTheme.colorScheme.primaryContainer
                                                        summary != null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                                                    }
                                                )
                                                .then(
                                                    if (isToday) {
                                                        Modifier.border(
                                                            1.5.dp,
                                                            MaterialTheme.colorScheme.primary,
                                                            RoundedCornerShape(14.dp)
                                                        )
                                                    } else Modifier
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (summary != null) {
                                                Text(text = summary.emoji, fontSize = 18.sp)
                                            } else {
                                                Text(
                                                    text = date.dayOfMonth.toString(),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (isToday) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
