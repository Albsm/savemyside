package com.savemyside.ui.screens.statistics

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.savemyside.domain.model.Record
import com.savemyside.ui.components.CuteCard
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.max

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalScreen(
    viewModel: StatisticsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var viewMode by rememberSaveable { mutableIntStateOf(0) } // 0: 时间流, 1: 月历
    var editingRecord by remember { mutableStateOf<Record?>(null) }
    var addingDate by remember { mutableStateOf<LocalDate?>(null) }
    var prefilledDuration by remember { mutableStateOf<Int?>(null) }
    var deletingRecord by remember { mutableStateOf<Record?>(null) }
    var showTimerDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    prefilledDuration = null
                    addingDate = uiState.selectedDate ?: LocalDate.now()
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "记一笔")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 顶部栏：品牌标题 + 时间流/月历切换 + 低调秒表
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Side",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (uiState.totalCount == 0) "温柔记录属于自己的每一刻" else "已珍藏 ${uiState.totalCount} 段回忆",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SingleChoiceSegmentedButtonRow {
                        listOf("时间流", "月历").forEachIndexed { index, label ->
                            SegmentedButton(
                                selected = viewMode == index,
                                onClick = { viewMode = index },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = 2),
                                icon = {}
                            ) {
                                Text(label, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    IconButton(onClick = { showTimerDialog = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = "开始计时",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (viewMode == 0) {
                TimelineView(
                    records = uiState.allRecords,
                    onEdit = { editingRecord = it },
                    onDelete = { deletingRecord = it },
                    onAddToday = {
                        prefilledDuration = null
                        addingDate = LocalDate.now()
                    }
                )
            } else {
                CalendarMonthView(
                    state = uiState,
                    onPreviousMonth = viewModel::showPreviousMonth,
                    onNextMonth = viewModel::showNextMonth,
                    onCurrentMonth = viewModel::showCurrentMonth,
                    onDateClick = viewModel::selectDate
                )
            }
        }
    }

    val selectedDate = uiState.selectedDate
    if (selectedDate != null && addingDate == null && editingRecord == null) {
        ModalBottomSheet(
            onDismissRequest = viewModel::clearSelectedDate,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            DayRecordsSheet(
                date = selectedDate,
                records = uiState.selectedDateRecords,
                onAdd = {
                    prefilledDuration = null
                    addingDate = selectedDate
                },
                onEdit = { editingRecord = it },
                onDelete = { deletingRecord = it },
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 32.dp)
            )
        }
    }

    val dateForAdd = addingDate
    val recordForEdit = editingRecord
    if (dateForAdd != null || recordForEdit != null) {
        val zone = remember { ZoneId.systemDefault() }
        val draftKey = remember(dateForAdd, recordForEdit) {
            recordForEdit?.let { "edit_${it.id}" } ?: "add_${checkNotNull(dateForAdd)}"
        }
        val baseDraft = remember(dateForAdd, recordForEdit, prefilledDuration) {
            recordForEdit?.let { RecordDraft.fromRecord(it, zone) }
                ?: RecordDraft(
                    date = checkNotNull(dateForAdd).toString(),
                    time = LocalTime.now(zone).format(recordTimeFormat),
                    duration = prefilledDuration?.toString().orEmpty()
                )
        }
        val savedDraft = remember(draftKey) { viewModel.getSavedDraft(draftKey) }
        val initialDraft = remember(baseDraft, savedDraft, prefilledDuration) {
            when {
                savedDraft != null && prefilledDuration != null -> savedDraft.copy(duration = prefilledDuration.toString())
                savedDraft != null -> savedDraft
                else -> baseDraft
            }
        }
        RecordEditorDialog(
            initialDraft = initialDraft,
            baseDraft = baseDraft,
            hasRestoredDraft = savedDraft != null,
            original = recordForEdit,
            zone = zone,
            anatomyModules = uiState.anatomyModules,
            customTags = uiState.customTags,
            onAddCustomTag = viewModel::addCustomTag,
            onSaveDraft = { viewModel.saveDraft(draftKey, it) },
            onDiscardDraft = { viewModel.clearDraft(draftKey) },
            onDismiss = {
                addingDate = null
                editingRecord = null
                prefilledDuration = null
            },
            onSave = viewModel::saveRecord
        )
    }

    if (showTimerDialog) {
        QuietTimerDialog(
            onDismiss = { showTimerDialog = false },
            onFinish = { minutes ->
                showTimerDialog = false
                prefilledDuration = max(1, minutes)
                addingDate = LocalDate.now()
            }
        )
    }

    val recordForDelete = deletingRecord
    if (recordForDelete != null) {
        AlertDialog(
            onDismissRequest = { deletingRecord = null },
            shape = RoundedCornerShape(24.dp),
            title = { Text("删除这条记录吗？") },
            text = { Text("删除后无法撤销。") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteRecord(recordForDelete.id)
                        deletingRecord = null
                    }
                ) { Text("删除") }
            },
            dismissButton = {
                TextButton(onClick = { deletingRecord = null }) { Text("取消") }
            }
        )
    }
}

@Composable
private fun TimelineView(
    records: List<Record>,
    onEdit: (Record) -> Unit,
    onDelete: (Record) -> Unit,
    onAddToday: () -> Unit
) {
    if (records.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            CuteCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("✨", fontSize = 36.sp)
                    Text(
                        text = "还没有记录哦",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "点下方按钮或切换到月历，随手记下开心的瞬间与感受吧",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(onClick = onAddToday) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("写下第一条")
                    }
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(records, key = { it.id }) { record ->
            RecordTimelineCard(
                record = record,
                showDate = true,
                onEdit = onEdit,
                onDelete = onDelete
            )
        }
    }
}

@Composable
private fun CalendarMonthView(
    state: StatisticsUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onCurrentMonth: () -> Unit,
    onDateClick: (LocalDate) -> Unit
) {
    val visibleMonth = state.visibleMonth
    val today = LocalDate.now()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        CuteCard {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onPreviousMonth) {
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = "上个月")
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${visibleMonth.year}年${visibleMonth.monthValue}月",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "本月共记录 ${state.monthCount} 次",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onNextMonth) {
                        Icon(Icons.Rounded.ChevronRight, contentDescription = "下个月")
                    }
                }

                if (visibleMonth.year != today.year || visibleMonth.month != today.month) {
                    TextButton(
                        onClick = onCurrentMonth,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) { Text("回到本月") }
                }

                Spacer(modifier = Modifier.height(10.dp))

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

                val firstWeekday = visibleMonth.dayOfWeek.value - 1
                val calendarDates = List(firstWeekday) { null } +
                    (1..visibleMonth.lengthOfMonth()).map(visibleMonth::withDayOfMonth)

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    calendarDates.chunked(7).forEach { week ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            repeat(7) { index ->
                                val date = week.getOrNull(index)
                                val cellModifier = Modifier.weight(1f).aspectRatio(1f)
                                if (date == null) {
                                    Spacer(cellModifier)
                                } else {
                                    val summary = state.monthSummaries[date]
                                    val isToday = date == today
                                    val isSelected = date == state.selectedDate
                                    Box(
                                        modifier = cellModifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                when {
                                                    isToday -> MaterialTheme.colorScheme.primaryContainer
                                                    summary != null -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                                                }
                                            )
                                            .then(
                                                if (isToday || isSelected) {
                                                    Modifier.border(
                                                        width = if (isSelected) 2.dp else 1.5.dp,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        shape = RoundedCornerShape(14.dp)
                                                    )
                                                } else Modifier
                                            )
                                            .clickable { onDateClick(date) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (summary != null) {
                                            Text(text = summary.emoji, fontSize = 18.sp)
                                            if (summary.count > 1) {
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(2.dp)
                                                        .size(16.dp)
                                                        .clip(CircleShape)
                                                        .background(MaterialTheme.colorScheme.primary),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = summary.count.toString(),
                                                        fontSize = 9.sp,
                                                        color = MaterialTheme.colorScheme.onPrimary,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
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

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "点选日期查看回忆或补录；同日多条记录默认显示体验最高的表情并带角标",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.height(88.dp))
    }
}

@Composable
private fun DayRecordsSheet(
    date: LocalDate,
    records: List<Record>,
    onAdd: () -> Unit,
    onEdit: (Record) -> Unit,
    onDelete: (Record) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = date.format(DateTimeFormatter.ofPattern("yyyy年M月d日")),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
        )
        Text(
            text = if (records.isEmpty()) "这一天还没有记录" else "共 ${records.size} 条记录",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(onClick = onAdd, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Rounded.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("在这一天记一笔")
        }
        if (records.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(records, key = { it.id }) { record ->
                    RecordTimelineCard(
                        record = record,
                        showDate = false,
                        onEdit = onEdit,
                        onDelete = onDelete
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun RecordTimelineCard(
    record: Record,
    showDate: Boolean,
    onEdit: ((Record) -> Unit)? = null,
    onDelete: ((Record) -> Unit)? = null
) {
    val details = record.details
    var expanded by remember(record.id) { mutableStateOf(false) }

    val detailPairs = remember(record) {
        listOfNotNull(
            details?.preparation?.let { "事前准备" to it },
            details?.environment?.let { "环境" to it },
            details?.energyThirst?.let { "体力 / 口渴" to it },
            details?.outfit?.let { "服装" to it },
            details?.position?.let { "体位" to it },
            details?.tools?.let { "道具 / 工具" to it },
            details?.lubricant?.let { "润滑剂" to it },
            details?.lubricantEffect?.let { "润滑效果" to it },
            details?.process?.let { "流程" to it },
            details?.releaseFeeling?.let { "释放 / 高潮感" to it },
            details?.mood?.let { "氛围 / 心情" to it },
            details?.discomfort?.let { "不适感" to it },
            details?.discomfortSource?.let { "不适感来源" to it },
            record.note?.takeIf { it.isNotBlank() }?.let { "备注" to it }
        )
    }

    val previewChips = remember(record) {
        listOfNotNull(
            details?.tools,
            details?.outfit,
            details?.mood,
            details?.releaseFeeling
        ).flatMap { it.split("、", ",", "，") }
            .map(String::trim)
            .filter(String::isNotEmpty)
            .distinct()
            .take(4)
    }

    CuteCard(onClick = if (detailPairs.isNotEmpty()) ({ expanded = !expanded }) else null) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = details?.displayEmoji() ?: "✨", fontSize = 24.sp)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (showDate) "${record.date}  ${record.timeLabel()}" else record.timeLabel(),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val score = details?.effectiveSatisfaction()
                        if (score != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                repeat(score) {
                                    Icon(
                                        imageVector = Icons.Rounded.Favorite,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                        details?.durationMinutes?.let { min ->
                            Text(
                                text = "$min 分钟",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (onEdit != null) {
                    IconButton(onClick = { onEdit(record) }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "编辑", modifier = Modifier.size(20.dp))
                    }
                }
                if (onDelete != null) {
                    IconButton(onClick = { onDelete(record) }) {
                        Icon(
                            Icons.Rounded.Delete,
                            contentDescription = "删除",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            if (!expanded && previewChips.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    previewChips.forEach { chip ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = chip,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            if (expanded && detailPairs.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    detailPairs.forEach { (label, value) ->
                        Column {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = value,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            } else if (detailPairs.isNotEmpty()) {
                Text(
                    text = "轻点展开完整回忆 (${detailPairs.size} 项)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun QuietTimerDialog(
    onDismiss: () -> Unit,
    onFinish: (minutes: Int) -> Unit
) {
    var running by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableLongStateOf(0L) }

    LaunchedEffect(running) {
        while (running) {
            delay(1000L)
            elapsedSeconds++
        }
    }

    val mins = elapsedSeconds / 60
    val secs = elapsedSeconds % 60

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text("轻计时") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = String.format("%02d:%02d", mins, secs),
                    style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    IconButton(onClick = { running = !running }) {
                        Icon(
                            imageVector = if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (running) "暂停" else "开始",
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    IconButton(onClick = {
                        running = false
                        elapsedSeconds = 0L
                    }) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = "重置", modifier = Modifier.size(28.dp))
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = elapsedSeconds > 0,
                onClick = {
                    val roundedMinutes = ((elapsedSeconds + 30) / 60).toInt().coerceAtLeast(1)
                    onFinish(roundedMinutes)
                }
            ) { Text("填入记录") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("关闭") }
        }
    )
}
