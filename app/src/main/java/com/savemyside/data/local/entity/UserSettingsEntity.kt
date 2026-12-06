package com.savemyside.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_settings")
data class UserSettingsEntity(
    @PrimaryKey
    val id: Int = 1,

    @ColumnInfo(name = "age")
    val age: Int,

    @ColumnInfo(name = "lock_enabled")
    val lockEnabled: Boolean = false,

    @ColumnInfo(name = "webdav_url")
    val webDavUrl: String = "",

    @ColumnInfo(name = "webdav_username")
    val webDavUsername: String = "",

    @ColumnInfo(name = "webdav_password")
    val webDavPassword: String = "",

    @ColumnInfo(name = "webdav_directory")
    val webDavDirectory: String = "",

    @ColumnInfo(name = "day_theme_palette")
    val dayThemePalette: String = "pink",

    @ColumnInfo(name = "theme_mode")
    val themeMode: String = "system",

    @ColumnInfo(name = "privacy_disguise_enabled")
    val privacyDisguiseEnabled: Boolean = false,

    @ColumnInfo(name = "gender_preset")
    val genderPreset: String = "universal",

    @ColumnInfo(name = "anatomy_penis")
    val anatomyPenis: Boolean = false,

    @ColumnInfo(name = "anatomy_clitoris")
    val anatomyClitoris: Boolean = false,

    @ColumnInfo(name = "anatomy_vagina")
    val anatomyVagina: Boolean = false,

    @ColumnInfo(name = "anatomy_anal_prostate")
    val anatomyAnalProstate: Boolean = false,

    @ColumnInfo(name = "custom_tags_json")
    val customTagsJson: String = "{}"
)
