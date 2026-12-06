package com.savemyside.data.repository

import com.google.gson.Gson
import com.google.gson.JsonParser
import com.savemyside.data.local.dao.UserSettingsDao
import com.savemyside.data.local.entity.UserSettingsEntity
import com.savemyside.domain.model.AnatomyModules
import com.savemyside.domain.model.DayThemePalette
import com.savemyside.domain.model.GenderPreset
import com.savemyside.domain.model.ThemeMode
import com.savemyside.domain.model.UserSettings
import com.savemyside.domain.repository.UserSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class UserSettingsRepositoryImpl @Inject constructor(
    private val dao: UserSettingsDao,
    private val gson: Gson
) : UserSettingsRepository {

    override suspend fun getSettings(): UserSettings? {
        return dao.getSettings()?.toDomain()
    }

    override fun observeSettings(): Flow<UserSettings> {
        return dao.observeSettings().map { it?.toDomain() ?: UserSettings() }
    }

    override suspend fun saveSettings(settings: UserSettings) {
        dao.saveSettings(settings.toEntity())
    }

    private fun UserSettingsEntity.toDomain(): UserSettings {
        return UserSettings(
            age = this.age,
            lockEnabled = this.lockEnabled,
            webDavUrl = this.webDavUrl,
            webDavUsername = this.webDavUsername,
            webDavPassword = this.webDavPassword,
            webDavDirectory = this.webDavDirectory,
            dayThemePalette = DayThemePalette.fromKey(this.dayThemePalette),
            themeMode = ThemeMode.fromKey(this.themeMode),
            privacyDisguiseEnabled = this.privacyDisguiseEnabled,
            genderPreset = GenderPreset.fromKey(this.genderPreset),
            anatomyModules = AnatomyModules(
                penis = this.anatomyPenis,
                clitoris = this.anatomyClitoris,
                vagina = this.anatomyVagina,
                analProstate = this.anatomyAnalProstate
            ),
            customTags = decodeCustomTags(this.customTagsJson)
        )
    }

    private fun UserSettings.toEntity(): UserSettingsEntity {
        return UserSettingsEntity(
            age = this.age,
            lockEnabled = this.lockEnabled,
            webDavUrl = this.webDavUrl,
            webDavUsername = this.webDavUsername,
            webDavPassword = this.webDavPassword,
            webDavDirectory = this.webDavDirectory,
            dayThemePalette = this.dayThemePalette.key,
            themeMode = this.themeMode.key,
            privacyDisguiseEnabled = this.privacyDisguiseEnabled,
            genderPreset = this.genderPreset.key,
            anatomyPenis = this.anatomyModules.penis,
            anatomyClitoris = this.anatomyModules.clitoris,
            anatomyVagina = this.anatomyModules.vagina,
            anatomyAnalProstate = this.anatomyModules.analProstate,
            customTagsJson = gson.toJson(this.customTags)
        )
    }

    private fun decodeCustomTags(raw: String): Map<String, List<String>> {
        if (raw.isBlank()) return emptyMap()
        return try {
            val obj = JsonParser.parseString(raw).asJsonObject
            buildMap {
                obj.entrySet().forEach { (key, value) ->
                    if (value.isJsonArray) {
                        val tags = value.asJsonArray
                            .filter { it.isJsonPrimitive && it.asJsonPrimitive.isString }
                            .map { it.asString.trim() }
                            .filter { it.isNotEmpty() }
                            .distinct()
                        if (tags.isNotEmpty()) put(key, tags)
                    }
                }
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }
}
