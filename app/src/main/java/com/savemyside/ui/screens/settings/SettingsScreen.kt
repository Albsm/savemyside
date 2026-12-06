package com.savemyside.ui.screens.settings

import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.savemyside.BuildConfig
import com.savemyside.domain.model.DayThemePalette
import com.savemyside.domain.model.GenderPreset
import com.savemyside.domain.model.TagCategory
import com.savemyside.domain.model.ThemeMode
import com.savemyside.ui.auth.SystemAuth
import com.savemyside.ui.components.CuteSwitch
import com.savemyside.ui.components.SettingGroup
import com.savemyside.ui.components.SettingItem
import com.savemyside.ui.theme.dayColorSchemeFor
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showClearDialog by remember { mutableStateOf(false) }
    var showWebDavDialog by remember { mutableStateOf(false) }
    var showWebDavRestoreDialog by remember { mutableStateOf(false) }
    var showPrivacyGuideDialog by remember { mutableStateOf(false) }
    var showTagManagerDialog by remember { mutableStateOf(false) }
    var genderDropdownExpanded by remember { mutableStateOf(false) }
    var dataManagementExpanded by remember { mutableStateOf(false) }
    var webDavBusy by remember { mutableStateOf(false) }

    fun toggleSystemLock(enabled: Boolean) {
        if (enabled && !SystemAuth.canAuthenticate(context)) {
            Toast.makeText(context, "请先在系统设置中启用锁屏密码或生物识别", Toast.LENGTH_SHORT).show()
            context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
            return
        }
        viewModel.toggleLock(enabled)
    }

    fun onTogglePrivacyDisguise(enabled: Boolean) {
        if (enabled) {
            showPrivacyGuideDialog = true
        } else {
            viewModel.togglePrivacyDisguise(false)
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let {
            scope.launch {
                try {
                    val json = viewModel.getAllRecordsJson()
                    context.contentResolver.openOutputStream(it)?.use { stream ->
                        stream.write(json.toByteArray(Charsets.UTF_8))
                    } ?: throw IllegalStateException("Unable to open backup file")
                    Toast.makeText(context, "数据导出成功 ✨", Toast.LENGTH_SHORT).show()
                } catch (_: Exception) {
                    Toast.makeText(context, "导出失败了 😣", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            scope.launch {
                try {
                    context.contentResolver.openInputStream(it)?.use { stream ->
                        val json = stream.bufferedReader(Charsets.UTF_8).use { reader -> reader.readText() }
                        if (viewModel.restoreData(json)) {
                            Toast.makeText(context, "数据恢复成功 ✨", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "数据格式不对哦 😣", Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (_: Exception) {
                    Toast.makeText(context, "恢复失败了 😣", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    if (showPrivacyGuideDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyGuideDialog = false },
            shape = RoundedCornerShape(24.dp),
            title = { Text("开启隐私伪装模式") },
            text = {
                Text(
                    "开启后，每次打开 App 或从后台切回时，界面将只显示普通日历和每日表情，隐藏所有导航与文字详情。\n\n" +
                        "进入真实页面方法：\n连续点击界面右上角的 😍 表情 5 次即可进入正常页面。"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.togglePrivacyDisguise(true)
                        showPrivacyGuideDialog = false
                        Toast.makeText(context, "隐私模式已开启，下次打开或切回后台生效", Toast.LENGTH_SHORT).show()
                    }
                ) { Text("记住了，开启") }
            },
            dismissButton = {
                TextButton(onClick = { showPrivacyGuideDialog = false }) { Text("取消") }
            }
        )
    }

    if (showTagManagerDialog) {
        CustomTagManagerDialog(
            customTags = uiState.customTags,
            onAddTag = viewModel::addCustomTag,
            onRemoveTag = viewModel::removeCustomTag,
            onDismiss = { showTagManagerDialog = false }
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("要清空所有数据吗？") },
            text = { Text("这个操作不能撤销哦，所有记录都会消失。") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearAllData()
                        showClearDialog = false
                        Toast.makeText(context, "数据已清空", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("确认清空") }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("再想想") }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

    if (showWebDavDialog) {
        var url by remember(showWebDavDialog, uiState.webDavUrl) { mutableStateOf(uiState.webDavUrl) }
        var username by remember(showWebDavDialog, uiState.webDavUsername) { mutableStateOf(uiState.webDavUsername) }
        var password by remember(showWebDavDialog) { mutableStateOf("") }
        var directory by remember(showWebDavDialog, uiState.webDavDirectory) { mutableStateOf(uiState.webDavDirectory) }

        AlertDialog(
            onDismissRequest = { if (!webDavBusy) showWebDavDialog = false },
            title = { Text("WebDAV 配置") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = url,
                        onValueChange = { url = it },
                        label = { Text("服务器地址") },
                        placeholder = { Text("https://example.com/dav") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("用户名") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(if (uiState.webDavPasswordSaved) "密码 / 应用密码（留空保持不变）" else "密码 / 应用密码") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = directory,
                        onValueChange = { directory = it },
                        label = { Text("备份目录（可选）") },
                        placeholder = { Text("side-backup") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "备份包含详细记录，将以未加密的 JSON 格式上传。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = !webDavBusy,
                    onClick = {
                        scope.launch {
                            webDavBusy = true
                            val saved = viewModel.saveWebDavConfig(url, username, password, directory)
                            webDavBusy = false
                            Toast.makeText(
                                context,
                                if (saved) "WebDAV 配置已保存" else "WebDAV 配置保存失败",
                                Toast.LENGTH_SHORT
                            ).show()
                            if (saved) showWebDavDialog = false
                        }
                    }
                ) { Text("保存") }
            },
            dismissButton = {
                TextButton(enabled = !webDavBusy, onClick = { showWebDavDialog = false }) { Text("取消") }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

    if (showWebDavRestoreDialog) {
        AlertDialog(
            onDismissRequest = { if (!webDavBusy) showWebDavRestoreDialog = false },
            title = { Text("从 WebDAV 恢复？") },
            text = { Text("恢复会用云端最新备份替换本地记录，请确认已经选对备份来源。") },
            confirmButton = {
                Button(
                    enabled = !webDavBusy,
                    onClick = {
                        scope.launch {
                            webDavBusy = true
                            val restored = viewModel.restoreFromWebDav()
                            webDavBusy = false
                            showWebDavRestoreDialog = false
                            Toast.makeText(
                                context,
                                if (restored) "WebDAV 恢复成功 ✨" else "WebDAV 恢复失败",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                ) { Text("确认恢复") }
            },
            dismissButton = {
                TextButton(enabled = !webDavBusy, onClick = { showWebDavRestoreDialog = false }) { Text("取消") }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Column {
                Text(
                    text = "我的",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "把 Side 调整成最合你心意的样子",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 1. 主题外观
        item {
            SettingGroup(title = "主题外观") {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("显示模式", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    }
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        ThemeMode.entries.forEachIndexed { idx, mode ->
                            SegmentedButton(
                                selected = uiState.themeMode == mode,
                                onClick = { viewModel.selectThemeMode(mode) },
                                shape = SegmentedButtonDefaults.itemShape(index = idx, count = ThemeMode.entries.size),
                                icon = {}
                            ) {
                                Text(mode.label, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))
                    Text("日间配色", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DayThemePalette.entries.forEach { palette ->
                            val preview = remember(palette) { dayColorSchemeFor(palette) }
                            val selected = uiState.dayThemePalette == palette
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(preview.background)
                                    .then(
                                        if (selected) {
                                            Modifier.innerDiffusionHighlight(
                                                glowColor = preview.primary,
                                                cornerRadius = 14.dp
                                            )
                                        } else {
                                            Modifier.border(
                                                1.dp,
                                                MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                                                RoundedCornerShape(14.dp)
                                            )
                                        }
                                    )
                                    .clickable { viewModel.selectDayThemePalette(palette) }
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        listOf(preview.primary, preview.secondary, preview.tertiary).forEach { color ->
                                            Box(
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .clip(CircleShape)
                                                    .background(color)
                                            )
                                        }
                                    }
                                    Text(
                                        text = palette.shortLabel,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = preview.onBackground,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. 性别与身体偏好（整体下拉菜单：未展开显示标题、描述与已选性别；展开后选择性别与部位模块）
        item {
            val modules = uiState.anatomyModules

            SettingGroup(title = "性别与备选项偏好") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { genderDropdownExpanded = !genderDropdownExpanded }
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.PersonOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "性别预设",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            Text(
                                text = "只影响填表时的快捷候选标签，不影响历史记录与自定义标签",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "已选：${uiState.genderPreset.label}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Icon(
                            imageVector = if (genderDropdownExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (genderDropdownExpanded) "收起" else "展开",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    AnimatedVisibility(visible = genderDropdownExpanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                            Text("性别选择", style = MaterialTheme.typography.labelLarge)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                GenderPreset.entries.forEach { preset ->
                                    GlowSelectableChip(
                                        label = preset.label,
                                        selected = uiState.genderPreset == preset,
                                        onClick = { viewModel.selectGenderPreset(preset) }
                                    )
                                }
                            }

                            Text("部位备选模块", style = MaterialTheme.typography.labelLarge)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                GlowSelectableChip(
                                    label = "阴茎",
                                    selected = modules.penis,
                                    onClick = { viewModel.updateAnatomyModules(modules.copy(penis = !modules.penis)) }
                                )
                                GlowSelectableChip(
                                    label = "阴蒂",
                                    selected = modules.clitoris,
                                    onClick = { viewModel.updateAnatomyModules(modules.copy(clitoris = !modules.clitoris)) }
                                )
                                GlowSelectableChip(
                                    label = "阴道",
                                    selected = modules.vagina,
                                    onClick = { viewModel.updateAnatomyModules(modules.copy(vagina = !modules.vagina)) }
                                )
                                GlowSelectableChip(
                                    label = if (modules.penis) "后庭 / 前列腺" else "后庭",
                                    selected = modules.analProstate,
                                    onClick = { viewModel.updateAnatomyModules(modules.copy(analProstate = !modules.analProstate)) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. 自定义标签管理
        item {
            val totalCustomCount = uiState.customTags.values.sumOf { it.size }
            SettingGroup(title = "记录习惯") {
                SettingItem(
                    icon = Icons.Rounded.Style,
                    title = "管理自定义标签",
                    subtitle = if (totalCustomCount == 0) "在表单中或这里添加专属标签" else "已自定义 $totalCustomCount 个标签",
                    iconTint = MaterialTheme.colorScheme.primary,
                    onClick = { showTagManagerDialog = true }
                )
            }
        }

        // 4. 安全与隐私
        item {
            SettingGroup(title = "安全与隐私") {
                SettingItem(
                    icon = Icons.Rounded.VisibilityOff,
                    title = "隐私伪装模式",
                    subtitle = "开启后仅展示日历与 emoji；连点界面右上角 😍 五次即可进入真实页面",
                    iconTint = MaterialTheme.colorScheme.primary,
                    trailingContent = {
                        CuteSwitch(
                            checked = uiState.privacyDisguiseEnabled,
                            onCheckedChange = { onTogglePrivacyDisguise(it) }
                        )
                    },
                    onClick = { onTogglePrivacyDisguise(!uiState.privacyDisguiseEnabled) }
                )

                SettingItem(
                    icon = Icons.Rounded.Lock,
                    title = "系统应用锁",
                    subtitle = "使用系统锁屏密码或生物识别",
                    iconTint = MaterialTheme.colorScheme.secondary,
                    trailingContent = {
                        CuteSwitch(
                            checked = uiState.lockEnabled,
                            onCheckedChange = { toggleSystemLock(it) }
                        )
                    },
                    onClick = { toggleSystemLock(!uiState.lockEnabled) }
                )
            }
        }

        // 5. 数据管理（下拉菜单，包含备份、恢复、清空及 WebDAV）
        item {
            SettingGroup(title = "数据管理") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { dataManagementExpanded = !dataManagementExpanded }
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Storage,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "数据管理",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            Text(
                                text = if (uiState.webDavUrl.isBlank()) {
                                    "本地备份、恢复、清空及 WebDAV 云备份"
                                } else {
                                    "本地备份、恢复、清空 · WebDAV 已配置"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = if (dataManagementExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (dataManagementExpanded) "收起" else "展开",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    AnimatedVisibility(visible = dataManagementExpanded) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                            SettingItem(
                                icon = Icons.Rounded.Download,
                                title = "备份数据",
                                subtitle = "导出未加密的 JSON 文件",
                                iconTint = MaterialTheme.colorScheme.secondary,
                                onClick = { exportLauncher.launch("side_backup.json") }
                            )
                            SettingItem(
                                icon = Icons.Rounded.Upload,
                                title = "恢复数据",
                                subtitle = "从 JSON 文件导入（兼容旧版备份）",
                                iconTint = MaterialTheme.colorScheme.primary,
                                onClick = { importLauncher.launch(arrayOf("application/json", "text/json", "text/plain")) }
                            )
                            SettingItem(
                                icon = Icons.Rounded.Delete,
                                title = "清空所有数据",
                                subtitle = "慎重操作",
                                iconTint = MaterialTheme.colorScheme.error,
                                onClick = { showClearDialog = true }
                            )

                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )

                            SettingItem(
                                icon = Icons.Rounded.Lock,
                                title = "WebDAV 配置",
                                subtitle = if (uiState.webDavUrl.isBlank()) "未配置" else uiState.webDavUrl,
                                iconTint = MaterialTheme.colorScheme.primary,
                                onClick = { showWebDavDialog = true }
                            )
                            SettingItem(
                                icon = Icons.Rounded.Upload,
                                title = "测试 WebDAV 连接",
                                subtitle = "验证服务器地址和账号密码",
                                iconTint = MaterialTheme.colorScheme.secondary,
                                onClick = {
                                    if (!webDavBusy) {
                                        scope.launch {
                                            webDavBusy = true
                                            val ok = viewModel.testWebDavConnection()
                                            webDavBusy = false
                                            Toast.makeText(
                                                context,
                                                if (ok) "WebDAV 连接正常" else "WebDAV 连接失败",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                }
                            )
                            SettingItem(
                                icon = Icons.Rounded.Upload,
                                title = "备份到 WebDAV",
                                subtitle = "上传最新备份到云端",
                                iconTint = MaterialTheme.colorScheme.primary,
                                onClick = {
                                    if (!webDavBusy) {
                                        scope.launch {
                                            webDavBusy = true
                                            val ok = viewModel.backupToWebDav()
                                            webDavBusy = false
                                            Toast.makeText(
                                                context,
                                                if (ok) "WebDAV 备份成功 ✨" else "WebDAV 备份失败",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                }
                            )
                            SettingItem(
                                icon = Icons.Rounded.Download,
                                title = "从 WebDAV 恢复",
                                subtitle = "下载云端最新备份并替换本地记录",
                                iconTint = MaterialTheme.colorScheme.secondary,
                                onClick = { if (!webDavBusy) showWebDavRestoreDialog = true }
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Side v${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 24.dp),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun GlowSelectableChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    val primary = MaterialTheme.colorScheme.primary
    Box(
        modifier = Modifier
            .clip(shape)
            .then(
                if (selected) {
                    Modifier.innerDiffusionHighlight(glowColor = primary, cornerRadius = 12.dp)
                } else {
                    Modifier
                        .background(Color.Transparent)
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), shape)
                }
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            ),
            color = if (selected) primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * 内扩散高光：从边缘向内部柔和扩散的发光层 + 清晰高亮描边，与背景一致的未选项形成明确区分。
 */
private fun Modifier.innerDiffusionHighlight(
    glowColor: Color,
    cornerRadius: Dp
): Modifier = this.drawWithContent {
    val radiusPx = cornerRadius.toPx()
    val maxDim = maxOf(size.width, size.height).coerceAtLeast(1f)

    // 柔和内扩散底光（边缘亮、向内渐柔）
    drawRoundRect(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.0f to glowColor.copy(alpha = 0.06f),
                0.62f to glowColor.copy(alpha = 0.16f),
                1.0f to glowColor.copy(alpha = 0.36f)
            ),
            center = Offset(size.width / 2f, size.height / 2f),
            radius = maxDim * 0.72f
        ),
        cornerRadius = CornerRadius(radiusPx, radiusPx)
    )

    // 多层向内扩散的内发光描边
    val layers = listOf(
        1.5.dp.toPx() to 0.85f,
        4.dp.toPx() to 0.28f,
        7.dp.toPx() to 0.12f
    )
    layers.forEach { (strokePx, alpha) ->
        val inset = strokePx / 2f
        if (size.width > strokePx && size.height > strokePx) {
            drawRoundRect(
                color = glowColor.copy(alpha = alpha),
                topLeft = Offset(inset, inset),
                size = Size(size.width - strokePx, size.height - strokePx),
                cornerRadius = CornerRadius((radiusPx - inset).coerceAtLeast(0f), (radiusPx - inset).coerceAtLeast(0f)),
                style = Stroke(width = strokePx)
            )
        }
    }

    drawContent()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomTagManagerDialog(
    customTags: Map<String, List<String>>,
    onAddTag: (TagCategory, String) -> Unit,
    onRemoveTag: (TagCategory, String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf(TagCategory.TOOLS) }
    var newTag by remember { mutableStateOf("") }
    val currentList = customTags[selectedCategory.key].orEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text("自定义常用标签") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TagCategory.entries.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = newTag,
                        onValueChange = { newTag = it },
                        singleLine = true,
                        placeholder = { Text("添加「${selectedCategory.label}」标签") },
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        enabled = newTag.trim().isNotEmpty(),
                        onClick = {
                            onAddTag(selectedCategory, newTag.trim())
                            newTag = ""
                        }
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "添加")
                    }
                }

                if (currentList.isEmpty()) {
                    Text(
                        text = "该分类下暂无自定义标签",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        currentList.forEach { tag ->
                            InputChip(
                                selected = false,
                                onClick = { onRemoveTag(selectedCategory, tag) },
                                label = { Text(tag) },
                                trailingIcon = {
                                    Icon(Icons.Rounded.Close, contentDescription = "删除", modifier = Modifier.size(16.dp))
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("完成") }
        }
    )
}
