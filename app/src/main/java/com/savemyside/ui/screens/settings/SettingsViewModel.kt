package com.savemyside.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.savemyside.data.backup.RecordBackup
import com.savemyside.data.encryption.EncryptionManager
import com.savemyside.data.webdav.WebDavClient
import com.savemyside.data.webdav.WebDavConfig
import com.savemyside.domain.model.AnatomyModules
import com.savemyside.domain.model.DayThemePalette
import com.savemyside.domain.model.GenderPreset
import com.savemyside.domain.model.TagCategory
import com.savemyside.domain.model.ThemeMode
import com.savemyside.domain.model.UserSettings
import com.savemyside.domain.repository.RecordRepository
import com.savemyside.domain.repository.UserSettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class SettingsUiState(
    val lockEnabled: Boolean = false,
    val privacyDisguiseEnabled: Boolean = false,
    val dayThemePalette: DayThemePalette = DayThemePalette.PINK,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val genderPreset: GenderPreset = GenderPreset.UNIVERSAL,
    val anatomyModules: AnatomyModules = AnatomyModules(),
    val customTags: Map<String, List<String>> = emptyMap(),
    val webDavUrl: String = "",
    val webDavUsername: String = "",
    val webDavDirectory: String = "",
    val webDavPasswordSaved: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userSettingsRepository: UserSettingsRepository,
    private val recordRepository: RecordRepository,
    private val encryptionManager: EncryptionManager,
    private val webDavClient: WebDavClient
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            userSettingsRepository.observeSettings().collect { settings ->
                _uiState.value = SettingsUiState(
                    lockEnabled = settings.lockEnabled,
                    privacyDisguiseEnabled = settings.privacyDisguiseEnabled,
                    dayThemePalette = settings.dayThemePalette,
                    themeMode = settings.themeMode,
                    genderPreset = settings.genderPreset,
                    anatomyModules = settings.anatomyModules,
                    customTags = settings.customTags,
                    webDavUrl = settings.webDavUrl,
                    webDavUsername = settings.webDavUsername,
                    webDavDirectory = settings.webDavDirectory,
                    webDavPasswordSaved = settings.webDavPassword.isNotBlank()
                )
            }
        }
    }

    private fun updateSettings(transform: (UserSettings) -> UserSettings) {
        viewModelScope.launch(Dispatchers.IO) {
            val current = userSettingsRepository.getSettings() ?: UserSettings()
            userSettingsRepository.saveSettings(transform(current))
        }
    }

    fun toggleLock(enabled: Boolean) = updateSettings { it.copy(lockEnabled = enabled) }

    fun togglePrivacyDisguise(enabled: Boolean) = updateSettings { it.copy(privacyDisguiseEnabled = enabled) }

    fun selectDayThemePalette(palette: DayThemePalette) = updateSettings { it.copy(dayThemePalette = palette) }

    fun selectThemeMode(mode: ThemeMode) = updateSettings { it.copy(themeMode = mode) }

    fun selectGenderPreset(preset: GenderPreset) = updateSettings {
        it.copy(
            genderPreset = preset,
            anatomyModules = AnatomyModules.defaultFor(preset)
        )
    }

    fun updateAnatomyModules(modules: AnatomyModules) = updateSettings {
        it.copy(anatomyModules = modules)
    }

    fun addCustomTag(category: TagCategory, tag: String) {
        val clean = tag.trim()
        if (clean.isEmpty()) return
        updateSettings { current ->
            val updated = current.customTags.toMutableMap()
            val list = updated[category.key].orEmpty().toMutableList()
            if (clean !in list) list.add(clean)
            updated[category.key] = list
            current.copy(customTags = updated)
        }
    }

    fun removeCustomTag(category: TagCategory, tag: String) {
        updateSettings { current ->
            val updated = current.customTags.toMutableMap()
            val list = updated[category.key].orEmpty().filterNot { it == tag }
            if (list.isEmpty()) updated.remove(category.key) else updated[category.key] = list
            current.copy(customTags = updated)
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            recordRepository.clearAll()
        }
    }

    suspend fun getAllRecordsJson(): String = withContext(Dispatchers.IO) {
        createBackupJson()
    }

    suspend fun restoreData(json: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val records = RecordBackup.decode(json)
            recordRepository.replaceAllRecords(records)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun saveWebDavConfig(
        url: String,
        username: String,
        password: String,
        directory: String
    ): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            val current = userSettingsRepository.getSettings() ?: UserSettings()
            val encryptedPassword = when {
                password.isNotBlank() -> encryptionManager.encryptData(password)
                current.webDavPassword.isNotBlank() -> current.webDavPassword
                else -> ""
            }
            userSettingsRepository.saveSettings(
                current.copy(
                    webDavUrl = url.trim(),
                    webDavUsername = username.trim(),
                    webDavPassword = encryptedPassword,
                    webDavDirectory = directory.trim().trim('/')
                )
            )
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun testWebDavConnection(): Boolean = withContext(Dispatchers.IO) {
        return@withContext runWebDavAction { webDavClient.testConnection(it) }
    }

    suspend fun backupToWebDav(): Boolean = withContext(Dispatchers.IO) {
        return@withContext runWebDavAction { config ->
            webDavClient.uploadLatest(config, createBackupJson())
        }
    }

    suspend fun restoreFromWebDav(): Boolean = withContext(Dispatchers.IO) {
        return@withContext runWebDavAction { config ->
            val json = webDavClient.downloadLatest(config)
            val records = RecordBackup.decode(json)
            recordRepository.replaceAllRecords(records)
        }
    }

    private suspend fun createBackupJson(): String = RecordBackup.encode(recordRepository.getAllRecords())

    private suspend fun runWebDavAction(action: suspend (WebDavConfig) -> Unit): Boolean {
        return try {
            action(requireWebDavConfig())
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private suspend fun requireWebDavConfig(): WebDavConfig {
        val settings = userSettingsRepository.getSettings() ?: throw IllegalStateException("Missing settings")
        if (settings.webDavUrl.isBlank()) throw IllegalStateException("Missing WebDAV URL")
        return WebDavConfig(
            url = settings.webDavUrl,
            username = settings.webDavUsername,
            password = settings.webDavPassword.takeIf { it.isNotBlank() }?.let { encryptionManager.decryptData(it) }.orEmpty(),
            directory = settings.webDavDirectory
        )
    }
}
