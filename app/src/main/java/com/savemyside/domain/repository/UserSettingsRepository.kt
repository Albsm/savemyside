package com.savemyside.domain.repository

import com.savemyside.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow

interface UserSettingsRepository {
    suspend fun getSettings(): UserSettings?
    fun observeSettings(): Flow<UserSettings>
    suspend fun saveSettings(settings: UserSettings)
}
