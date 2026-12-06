package com.savemyside.domain.model

enum class DayThemePalette(val key: String, val shortLabel: String, val label: String, val subtitle: String) {
    PINK("pink", "粉色", "粉色系 · 樱花奶油", "温柔软糯的少女手帐感"),
    PINK_BLUE_WHITE("pink_blue_white", "粉蓝白", "粉蓝白色系 · 棉花糖", "奶白底搭配天蓝与樱粉"),
    DOPAMINE("dopamine", "多巴胺", "多巴胺色系 · 元气糖果", "明快跳色，记录开心更雀跃"),
    MINIMAL("minimal", "性冷淡", "性冷淡色系 · 极简灰白", "克制低饱和，安静低调");

    companion object {
        fun fromKey(key: String?): DayThemePalette =
            entries.firstOrNull { it.key == key } ?: PINK
    }
}

enum class ThemeMode(val key: String, val label: String) {
    SYSTEM("system", "跟随系统"),
    LIGHT("light", "日间模式"),
    DARK("dark", "夜间沉浸");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

enum class GenderPreset(val key: String, val label: String, val description: String) {
    UNIVERSAL("universal", "通用 / 不设定", "仅显示全性别通用备选项，界面最简洁"),
    MALE("male", "男性", "默认启用阴茎、后庭/前列腺模块"),
    FEMALE("female", "女性", "默认启用阴蒂、阴道模块"),
    DIVERSE("diverse", "多元 / 男娘 / 跨性别", "按自身生理状态自由勾选部位模块"),
    ALL("all", "全部显示", "展示所有生理部位的备选项");

    companion object {
        fun fromKey(key: String?): GenderPreset =
            entries.firstOrNull { it.key == key } ?: UNIVERSAL
    }
}

data class AnatomyModules(
    val penis: Boolean = false,
    val clitoris: Boolean = false,
    val vagina: Boolean = false,
    val analProstate: Boolean = false
) {
    companion object {
        fun defaultFor(preset: GenderPreset): AnatomyModules = when (preset) {
            GenderPreset.UNIVERSAL -> AnatomyModules()
            GenderPreset.MALE -> AnatomyModules(penis = true, analProstate = true)
            GenderPreset.FEMALE -> AnatomyModules(clitoris = true, vagina = true)
            GenderPreset.DIVERSE -> AnatomyModules(penis = true, analProstate = true)
            GenderPreset.ALL -> AnatomyModules(penis = true, clitoris = true, vagina = true, analProstate = true)
        }
    }
}

data class UserSettings(
    val age: Int = 25,
    val lockEnabled: Boolean = false,
    val webDavUrl: String = "",
    val webDavUsername: String = "",
    val webDavPassword: String = "",
    val webDavDirectory: String = "",
    val dayThemePalette: DayThemePalette = DayThemePalette.PINK,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val privacyDisguiseEnabled: Boolean = false,
    val genderPreset: GenderPreset = GenderPreset.UNIVERSAL,
    val anatomyModules: AnatomyModules = AnatomyModules(),
    val customTags: Map<String, List<String>> = emptyMap()
)
