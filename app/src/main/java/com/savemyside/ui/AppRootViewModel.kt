package com.savemyside.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.savemyside.domain.model.DayThemePalette
import com.savemyside.domain.model.Record
import com.savemyside.domain.model.ThemeMode
import com.savemyside.domain.repository.RecordRepository
import com.savemyside.domain.repository.UserSettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AppRootUiState(
    val loading: Boolean = true,
    val lockEnabled: Boolean = false,
    val dayThemePalette: DayThemePalette = DayThemePalette.PINK,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val privacyDisguiseEnabled: Boolean = false,
    val disguised: Boolean = false,
    val allRecords: List<Record> = emptyList()
)

@HiltViewModel
class AppRootViewModel @Inject constructor(
    private val userSettingsRepository: UserSettingsRepository,
    private val recordRepository: RecordRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppRootUiState())
    val uiState: StateFlow<AppRootUiState> = _uiState.asStateFlow()

    private var disguiseUnlockedInSession = false
    private var initialCheckDone = false

    init {
        viewModelScope.launch {
            combine(
                userSettingsRepository.observeSettings(),
                recordRepository.observeAllRecords()
            ) { settings, records ->
                settings to records
            }.collect { (settings, records) ->
                if (!initialCheckDone) {
                    initialCheckDone = true
                    disguiseUnlockedInSession = !settings.privacyDisguiseEnabled
                } else if (!settings.privacyDisguiseEnabled) {
                    disguiseUnlockedInSession = true
                }
                _uiState.value = AppRootUiState(
                    loading = false,
                    lockEnabled = settings.lockEnabled,
                    dayThemePalette = settings.dayThemePalette,
                    themeMode = settings.themeMode,
                    privacyDisguiseEnabled = settings.privacyDisguiseEnabled,
                    disguised = settings.privacyDisguiseEnabled && !disguiseUnlockedInSession,
                    allRecords = records
                )
            }
        }
    }

    fun unlockDisguise() {
        disguiseUnlockedInSession = true
        _uiState.value = _uiState.value.copy(disguised = false)
    }

    fun relockDisguiseIfEnabled() {
        if (_uiState.value.privacyDisguiseEnabled) {
            disguiseUnlockedInSession = false
            _uiState.value = _uiState.value.copy(disguised = true)
        }
    }
}
