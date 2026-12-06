package com.savemyside.ui.screens.statistics

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.savemyside.domain.model.AnatomyModules
import com.savemyside.domain.model.Record
import com.savemyside.domain.model.SideEmojiCatalog
import com.savemyside.domain.model.TagCategory
import com.savemyside.domain.model.TagOptionCatalog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.time.ZoneId

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun RecordEditorDialog(
    initialDraft: RecordDraft,
    baseDraft: RecordDraft,
    hasRestoredDraft: Boolean,
    original: Record?,
    zone: ZoneId,
    anatomyModules: AnatomyModules,
    customTags: Map<String, List<String>>,
    onAddCustomTag: (TagCategory, String) -> Unit,
    onSaveDraft: (RecordDraft) -> Unit,
    onDiscardDraft: () -> Unit,
    onDismiss: () -> Unit,
    onSave: suspend (Record) -> Unit
) {
    var draft by remember(initialDraft) { mutableStateOf(initialDraft) }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    var showExitConfirm by remember { mutableStateOf(false) }
    var showMoreEmoji by remember { mutableStateOf(false) }
    var showPrepSection by remember {
        mutableStateOf(
            initialDraft.preparation.isNotBlank() ||
                initialDraft.environment.isNotBlank() ||
                initialDraft.energyThirst.isNotBlank() ||
                initialDraft.outfit.isNotBlank()
        )
    }
    var showProcessSection by remember {
        mutableStateOf(
            initialDraft.position.isNotBlank() ||
                initialDraft.tools.isNotBlank() ||
                initialDraft.lubricant.isNotBlank() ||
                initialDraft.lubricantEffect.isNotBlank() ||
                initialDraft.process.isNotBlank()
        )
    }
    var showReviewSection by remember {
        mutableStateOf(
            initialDraft.releaseFeeling.isNotBlank() ||
                initialDraft.mood.isNotBlank() ||
                initialDraft.discomfort.isNotBlank() ||
                initialDraft.discomfortSource.isNotBlank() ||
                initialDraft.note.isNotBlank()
        )
    }
    var customTagDialogCategory by remember { mutableStateOf<TagCategory?>(null) }
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    val hasChanges = draft != baseDraft

    fun change(value: RecordDraft) {
        draft = value
        error = null
        onSaveDraft(value)
    }

    fun requestClose() {
        if (saving) return
        if (hasChanges) {
            showExitConfirm = true
        } else {
            onDiscardDraft()
            onDismiss()
        }
    }

    fun submitSave() {
        val record = draft.toRecord(zone, original)
        if (record == null) {
            error = "请输入有效日期和时间（YYYY-MM-DD、HH:mm）"
            return
        }
        saving = true
        scope.launch {
            try {
                onSave(record)
                onDiscardDraft()
                onDismiss()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                error = "保存失败，请重试"
            } finally {
                saving = false
            }
        }
    }

    Dialog(
        onDismissRequest = { requestClose() },
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                // 顶部固定栏：关闭 / 标题 / 保存
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { requestClose() }, enabled = !saving) {
                        Icon(Icons.Rounded.Close, contentDescription = "关闭")
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (original == null) "记一笔" else "编辑记录",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = if (hasRestoredDraft) "已恢复上次未保存的草稿" else "全部选填，内容会自动暂存",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (hasRestoredDraft) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Button(
                        enabled = !saving && !draft.hasInvalidDuration,
                        onClick = { submitSave() }
                    ) {
                        Text(if (saving) "保存中…" else "保存")
                    }
                }

                error?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                // 中间可流畅上下滑动的表单主体（配合 imePadding 自动避让输入法）
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RecordField(
                            label = "日期",
                            value = draft.date,
                            onChange = { change(draft.copy(date = it)) },
                            enabled = !saving,
                            hint = "YYYY-MM-DD",
                            modifier = Modifier.weight(1.3f)
                        )
                        RecordField(
                            label = "时间",
                            value = draft.time,
                            onChange = { change(draft.copy(time = it)) },
                            enabled = !saving,
                            hint = "HH:mm",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // 主感受黄豆（常用 + 扩展）
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (draft.emoji.isBlank()) "此刻感受" else "此刻感受 · ${draft.emoji}",
                                style = MaterialTheme.typography.labelLarge
                            )
                            TextButton(onClick = { showMoreEmoji = !showMoreEmoji }) {
                                Text(if (showMoreEmoji) "收起更多" else "更多黄豆")
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SideEmojiCatalog.common.forEach { item ->
                                val selected = draft.emoji == item
                                FilterChip(
                                    selected = selected,
                                    enabled = !saving,
                                    onClick = { change(draft.selectEmoji(if (selected) null else item)) },
                                    label = { Text(item, fontSize = 18.sp) }
                                )
                            }
                        }

                        AnimatedVisibility(visible = showMoreEmoji) {
                            Column(
                                modifier = Modifier.padding(top = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SideEmojiCatalog.groups.forEach { (groupTitle, emojis) ->
                                    Text(
                                        text = groupTitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        emojis.forEach { item ->
                                            val selected = draft.emoji == item
                                            FilterChip(
                                                selected = selected,
                                                enabled = !saving,
                                                onClick = { change(draft.selectEmoji(if (selected) null else item)) },
                                                label = { Text(item, fontSize = 18.sp) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 幸福感 / 满足度（1-5 颗小爱心）
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = draft.satisfaction?.let { "幸福感 / 满足度 · $it / 5" } ?: "幸福感 / 满足度",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            (1..5).forEach { score ->
                                val active = (draft.satisfaction ?: 0) >= score
                                IconButton(
                                    enabled = !saving,
                                    onClick = {
                                        change(draft.copy(satisfaction = if (draft.satisfaction == score) null else score))
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (active) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = "$score 分",
                                        tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }
                    }

                    RecordField(
                        label = "时长（分钟）",
                        value = draft.duration,
                        onChange = { change(draft.copy(duration = it)) },
                        enabled = !saving,
                        keyboardType = KeyboardType.Number,
                        invalid = draft.hasInvalidDuration,
                        hint = "输入大于 0 的整数，可留空"
                    )

                    CollapsibleSection(
                        title = "准备与环境",
                        subtitle = "事前准备、环境、体力/口渴、服装",
                        expanded = showPrepSection,
                        onToggle = { showPrepSection = !showPrepSection }
                    ) {
                        TagTextField(
                            category = TagCategory.PREPARATION,
                            value = draft.preparation,
                            onChange = { change(draft.copy(preparation = it)) },
                            enabled = !saving,
                            anatomyModules = anatomyModules,
                            customTags = customTags,
                            onRequestCustomTag = { customTagDialogCategory = it }
                        )
                        TagTextField(
                            category = TagCategory.ENVIRONMENT,
                            value = draft.environment,
                            onChange = { change(draft.copy(environment = it)) },
                            enabled = !saving,
                            anatomyModules = anatomyModules,
                            customTags = customTags,
                            onRequestCustomTag = { customTagDialogCategory = it }
                        )
                        TagTextField(
                            category = TagCategory.ENERGY_THIRST,
                            value = draft.energyThirst,
                            onChange = { change(draft.copy(energyThirst = it)) },
                            enabled = !saving,
                            anatomyModules = anatomyModules,
                            customTags = customTags,
                            onRequestCustomTag = { customTagDialogCategory = it }
                        )
                        TagTextField(
                            category = TagCategory.OUTFIT,
                            value = draft.outfit,
                            onChange = { change(draft.copy(outfit = it)) },
                            enabled = !saving,
                            anatomyModules = anatomyModules,
                            customTags = customTags,
                            onRequestCustomTag = { customTagDialogCategory = it }
                        )
                    }

                    CollapsibleSection(
                        title = "过程与道具",
                        subtitle = "体位、道具、润滑剂与效果、流程",
                        expanded = showProcessSection,
                        onToggle = { showProcessSection = !showProcessSection }
                    ) {
                        TagTextField(
                            category = TagCategory.POSITION,
                            value = draft.position,
                            onChange = { change(draft.copy(position = it)) },
                            enabled = !saving,
                            anatomyModules = anatomyModules,
                            customTags = customTags,
                            onRequestCustomTag = { customTagDialogCategory = it }
                        )
                        TagTextField(
                            category = TagCategory.TOOLS,
                            value = draft.tools,
                            onChange = { change(draft.copy(tools = it)) },
                            enabled = !saving,
                            anatomyModules = anatomyModules,
                            customTags = customTags,
                            onRequestCustomTag = { customTagDialogCategory = it }
                        )
                        TagTextField(
                            category = TagCategory.LUBRICANT,
                            value = draft.lubricant,
                            onChange = { change(draft.copy(lubricant = it)) },
                            enabled = !saving,
                            anatomyModules = anatomyModules,
                            customTags = customTags,
                            onRequestCustomTag = { customTagDialogCategory = it }
                        )
                        TagTextField(
                            category = TagCategory.LUBRICANT_EFFECT,
                            value = draft.lubricantEffect,
                            onChange = { change(draft.copy(lubricantEffect = it)) },
                            enabled = !saving,
                            anatomyModules = anatomyModules,
                            customTags = customTags,
                            onRequestCustomTag = { customTagDialogCategory = it }
                        )
                        TagTextField(
                            category = TagCategory.PROCESS,
                            value = draft.process,
                            onChange = { change(draft.copy(process = it)) },
                            enabled = !saving,
                            anatomyModules = anatomyModules,
                            customTags = customTags,
                            onRequestCustomTag = { customTagDialogCategory = it },
                            multiline = true
                        )
                    }

                    CollapsibleSection(
                        title = "感受与复盘",
                        subtitle = "释放/高潮、心情氛围、不适感与备注",
                        expanded = showReviewSection,
                        onToggle = { showReviewSection = !showReviewSection }
                    ) {
                        TagTextField(
                            category = TagCategory.RELEASE,
                            value = draft.releaseFeeling,
                            onChange = { change(draft.copy(releaseFeeling = it)) },
                            enabled = !saving,
                            anatomyModules = anatomyModules,
                            customTags = customTags,
                            onRequestCustomTag = { customTagDialogCategory = it }
                        )
                        TagTextField(
                            category = TagCategory.MOOD,
                            value = draft.mood,
                            onChange = { change(draft.copy(mood = it)) },
                            enabled = !saving,
                            anatomyModules = anatomyModules,
                            customTags = customTags,
                            onRequestCustomTag = { customTagDialogCategory = it }
                        )
                        TagTextField(
                            category = TagCategory.DISCOMFORT,
                            value = draft.discomfort,
                            onChange = { change(draft.copy(discomfort = it)) },
                            enabled = !saving,
                            anatomyModules = anatomyModules,
                            customTags = customTags,
                            onRequestCustomTag = { customTagDialogCategory = it }
                        )
                        TagTextField(
                            category = TagCategory.DISCOMFORT_SOURCE,
                            value = draft.discomfortSource,
                            onChange = { change(draft.copy(discomfortSource = it)) },
                            enabled = !saving,
                            anatomyModules = anatomyModules,
                            customTags = customTags,
                            onRequestCustomTag = { customTagDialogCategory = it }
                        )
                        RecordField(
                            label = "自由备注",
                            value = draft.note,
                            onChange = { change(draft.copy(note = it)) },
                            enabled = !saving,
                            multiline = true,
                            hint = "记录想留给自己回忆的小碎片"
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            modifier = Modifier.weight(1f),
                            enabled = !saving,
                            onClick = {
                                onSaveDraft(draft)
                                onDismiss()
                            }
                        ) { Text("存为草稿") }

                        Button(
                            modifier = Modifier.weight(1f),
                            enabled = !saving && !draft.hasInvalidDuration,
                            onClick = { submitSave() }
                        ) { Text(if (saving) "保存中…" else "保存记录") }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            shape = RoundedCornerShape(24.dp),
            title = { Text("有尚未保存的内容") },
            text = { Text("你可以直接保存记录，或先保留草稿以便下次继续编辑。") },
            confirmButton = {
                Button(
                    onClick = {
                        showExitConfirm = false
                        onSaveDraft(draft)
                        onDismiss()
                    }
                ) { Text("保留草稿退出") }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = {
                            showExitConfirm = false
                            onDiscardDraft()
                            onDismiss()
                        }
                    ) { Text("放弃修改") }
                    TextButton(onClick = { showExitConfirm = false }) { Text("继续编辑") }
                }
            }
        )
    }

    val pendingCategory = customTagDialogCategory
    if (pendingCategory != null) {
        var newTagText by remember(pendingCategory) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { customTagDialogCategory = null },
            shape = RoundedCornerShape(20.dp),
            title = { Text("添加「${pendingCategory.label}」常用标签") },
            text = {
                OutlinedTextField(
                    value = newTagText,
                    onValueChange = { newTagText = it },
                    singleLine = true,
                    placeholder = { Text("输入新标签名称") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    enabled = newTagText.trim().isNotEmpty(),
                    onClick = {
                        val trimmed = newTagText.trim()
                        onAddCustomTag(pendingCategory, trimmed)
                        val updated = when (pendingCategory) {
                            TagCategory.PREPARATION -> draft.copy(preparation = TagOptionCatalog.toggleTagInText(draft.preparation, trimmed))
                            TagCategory.ENVIRONMENT -> draft.copy(environment = TagOptionCatalog.toggleTagInText(draft.environment, trimmed))
                            TagCategory.ENERGY_THIRST -> draft.copy(energyThirst = TagOptionCatalog.toggleTagInText(draft.energyThirst, trimmed))
                            TagCategory.OUTFIT -> draft.copy(outfit = TagOptionCatalog.toggleTagInText(draft.outfit, trimmed))
                            TagCategory.POSITION -> draft.copy(position = TagOptionCatalog.toggleTagInText(draft.position, trimmed))
                            TagCategory.TOOLS -> draft.copy(tools = TagOptionCatalog.toggleTagInText(draft.tools, trimmed))
                            TagCategory.LUBRICANT -> draft.copy(lubricant = TagOptionCatalog.toggleTagInText(draft.lubricant, trimmed))
                            TagCategory.LUBRICANT_EFFECT -> draft.copy(lubricantEffect = TagOptionCatalog.toggleTagInText(draft.lubricantEffect, trimmed))
                            TagCategory.PROCESS -> draft.copy(process = TagOptionCatalog.toggleTagInText(draft.process, trimmed))
                            TagCategory.RELEASE -> draft.copy(releaseFeeling = TagOptionCatalog.toggleTagInText(draft.releaseFeeling, trimmed))
                            TagCategory.MOOD -> draft.copy(mood = TagOptionCatalog.toggleTagInText(draft.mood, trimmed))
                            TagCategory.DISCOMFORT -> draft.copy(discomfort = TagOptionCatalog.toggleTagInText(draft.discomfort, trimmed))
                            TagCategory.DISCOMFORT_SOURCE -> draft.copy(discomfortSource = TagOptionCatalog.toggleTagInText(draft.discomfortSource, trimmed))
                        }
                        change(updated)
                        customTagDialogCategory = null
                    }
                ) { Text("添加并选中") }
            },
            dismissButton = {
                TextButton(onClick = { customTagDialogCategory = null }) { Text("取消") }
            }
        )
    }
}

@Composable
private fun CollapsibleSection(
    title: String,
    subtitle: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    content()
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagTextField(
    category: TagCategory,
    value: String,
    onChange: (String) -> Unit,
    enabled: Boolean,
    anatomyModules: AnatomyModules,
    customTags: Map<String, List<String>>,
    onRequestCustomTag: (TagCategory) -> Unit,
    multiline: Boolean = false
) {
    val options = remember(category, anatomyModules, customTags) {
        TagOptionCatalog.optionsFor(category, anatomyModules, customTags)
    }
    val selectedTokens = remember(value) { TagOptionCatalog.splitTokens(value).toSet() }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = category.label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.primary
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEach { tag ->
                FilterChip(
                    selected = tag in selectedTokens,
                    enabled = enabled,
                    onClick = { onChange(TagOptionCatalog.toggleTagInText(value, tag)) },
                    label = { Text(tag, style = MaterialTheme.typography.labelSmall) }
                )
            }
            AssistChip(
                enabled = enabled,
                onClick = { onRequestCustomTag(category) },
                leadingIcon = { Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp)) },
                label = { Text("自定义", style = MaterialTheme.typography.labelSmall) }
            )
        }
        RecordField(
            label = "补充${category.label}",
            value = value,
            onChange = onChange,
            enabled = enabled,
            multiline = multiline,
            hint = "点选上方标签，或直接自由输入"
        )
    }
}

@Composable
private fun RecordField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    multiline: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    invalid: Boolean = false,
    hint: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        label = { Text(label) },
        placeholder = if (!invalid && hint != null) ({ Text(hint) }) else null,
        supportingText = if (invalid && hint != null) ({ Text(hint) }) else null,
        singleLine = !multiline,
        minLines = if (multiline) 2 else 1,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        isError = invalid
    )
}
