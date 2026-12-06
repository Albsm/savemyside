package com.savemyside.domain.model

enum class TagCategory(val key: String, val label: String) {
    PREPARATION("preparation", "事前准备"),
    ENVIRONMENT("environment", "环境"),
    ENERGY_THIRST("energyThirst", "体力 / 口渴"),
    OUTFIT("outfit", "服装使用"),
    POSITION("position", "体位"),
    TOOLS("tools", "道具 / 工具"),
    LUBRICANT("lubricant", "润滑剂"),
    LUBRICANT_EFFECT("lubricantEffect", "润滑效果"),
    PROCESS("process", "流程 / 部位"),
    RELEASE("releaseFeeling", "释放 / 高潮感"),
    MOOD("mood", "氛围 / 心情"),
    DISCOMFORT("discomfort", "不适感"),
    DISCOMFORT_SOURCE("discomfortSource", "不适感来源");

    companion object {
        fun fromKey(key: String): TagCategory? = entries.firstOrNull { it.key == key }
    }
}

object TagOptionCatalog {

    private val commonOptions: Map<TagCategory, List<String>> = mapOf(
        TagCategory.PREPARATION to listOf("洗澡清洁", "修剪整理", "调暗灯光/香薰", "看片/音频/图文", "放松拉伸", "提前补水"),
        TagCategory.ENVIRONMENT to listOf("卧室床上", "浴室淋浴", "沙发", "独处安静", "暖光氛围", "背景音乐/ASMR"),
        TagCategory.ENERGY_THIRST to listOf("精力充沛", "轻微疲惫", "睡前放松", "有点口渴", "运动后", "微醺"),
        TagCategory.OUTFIT to listOf("居家睡衣", "全裸", "贴身内衣", "丝袜/长筒袜", "裙装/女装", "Cosplay/情趣装", "运动服"),
        TagCategory.POSITION to listOf("仰卧", "侧卧", "俯卧", "坐姿", "跪姿", "站姿"),
        TagCategory.LUBRICANT to listOf("水基润滑液", "硅基润滑液", "温感/冰感", "自然分泌/未使用", "身体乳/按摩油"),
        TagCategory.LUBRICANT_EFFECT to listOf("顺滑持久", "前期顺滑后期偏干", "中途补涂", "偏黏腻", "润滑不足"),
        TagCategory.TOOLS to listOf("纯手动", "跳蛋", "震动棒", "乳夹/胸部刺激", "眼罩/轻度束缚", "恒温加热道具"),
        TagCategory.PROCESS to listOf("前戏铺垫", "循序渐进", "边缘控制/寸止", "快节奏直入", "多段交替", "温柔收尾/余韵"),
        TagCategory.RELEASE to listOf("未达到", "轻微舒缓", "明显释放", "强烈愉悦", "多次连续", "余韵很久"),
        TagCategory.MOOD to listOf("放松治愈", "压力释放", "睡前助眠", "撒娇/被宠感", "羞耻心动", "仪式感满满", "单纯解闷"),
        TagCategory.DISCOMFORT to listOf("无不适", "轻微酸胀", "摩擦/干涩感", "肌肉疲劳", "事后空虚/低落", "头晕乏力"),
        TagCategory.DISCOMFORT_SOURCE to listOf("润滑不足", "时长过长", "频率偏高", "力度/档位过大", "道具尺寸或材质不合", "事前放松不够", "环境被打断/紧张")
    )

    private val penisOptions: Map<TagCategory, List<String>> = mapOf(
        TagCategory.PROCESS to listOf("龟头/冠状沟刺激", "系带刺激", "茎身抚摸", "阴囊/会阴抚摸", "隔物磨蹭", "控射练习"),
        TagCategory.TOOLS to listOf("飞机杯/名器", "倒模", "震动环/锁精环", "贞操锁/笼子"),
        TagCategory.RELEASE to listOf("射精释放", "干性高潮（无射精）", "少量溢液"),
        TagCategory.DISCOMFORT to listOf("包皮/系带摩擦刺痛", "阴囊酸胀（充血过久）", "中途疲软/起勃困难", "锁具压迫感"),
        TagCategory.DISCOMFORT_SOURCE to listOf("包皮/系带摩擦", "充血时间过长", "锁具压迫")
    )

    private val clitorisOptions: Map<TagCategory, List<String>> = mapOf(
        TagCategory.PROCESS to listOf("阴蒂外围轻抚", "阴蒂直接震动", "脉冲吮吸", "夹腿刺激", "隔衣/隔枕磨蹭"),
        TagCategory.TOOLS to listOf("脉冲吮吸器", "阴蒂震动豆", "小仙女棒（AV棒）"),
        TagCategory.RELEASE to listOf("阴蒂高潮", "连续多次高潮", "敏感度过载"),
        TagCategory.DISCOMFORT to listOf("阴蒂过度敏感/刺痛", "高频震动致麻木", "表面摩擦发红"),
        TagCategory.DISCOMFORT_SOURCE to listOf("震动频率过高", "直接刺激过久")
    )

    private val vaginaOptions: Map<TagCategory, List<String>> = mapOf(
        TagCategory.PREPARATION to listOf("记录经期/排卵期状态", "手部与道具消毒"),
        TagCategory.POSITION to listOf("骑乘（吸盘固定）", "抬腿仰卧"),
        TagCategory.PROCESS to listOf("指入探索", "G点刺激", "深处/A点探索", "浅慢抽动", "内外双重刺激"),
        TagCategory.TOOLS to listOf("仿真阳具/假阴茎", "G点弯头棒", "内外双震道具", "缩阴球/聪明球", "吸盘固定道具"),
        TagCategory.RELEASE to listOf("阴道高潮", "内外混合高潮", "潮吹"),
        TagCategory.DISCOMFORT to listOf("阴道干涩/摩擦痛", "顶到深处/宫颈不适", "经期前后敏感", "异物感/轻微出血"),
        TagCategory.DISCOMFORT_SOURCE to listOf("插入过深", "经期前后敏感", "表面润滑不足")
    )

    private fun analOptions(includeProstate: Boolean): Map<TagCategory, List<String>> = mapOf(
        TagCategory.PREPARATION to listOf("肠道清洁/灌肠", "渐进扩张", "深呼吸放松", "道具戴套/消毒"),
        TagCategory.POSITION to listOf("跪趴/后入式", "侧卧蜷腿", "蹲姿/骑乘肛塞"),
        TagCategory.LUBRICANT to listOf("高黏度/后庭专用润滑液", "拉丝润滑液"),
        TagCategory.PROCESS to buildList {
            add("外口轻抚适应")
            add("指入扩张")
            if (includeProstate) add("前列腺定向按压")
            add("后庭深处刺激")
            add("前后联合刺激")
        },
        TagCategory.TOOLS to buildList {
            add("肛塞（小/中/大号、尾巴/宝石款）")
            if (includeProstate) add("前列腺按摩器")
            add("拉珠")
            add("后庭震动棒")
            add("灌肠器")
        },
        TagCategory.RELEASE to buildList {
            if (includeProstate) add("前列腺高潮（前高/干潮）")
            add("后庭痉挛/酥麻感")
            add("全身颤抖余韵")
        },
        TagCategory.DISCOMFORT to listOf("括约肌紧张/难进入", "轻微撕裂/火辣感", "肠道胀气/便意"),
        TagCategory.DISCOMFORT_SOURCE to listOf("扩张不足", "润滑吸收过快", "括约肌未放松")
    )

    fun optionsFor(
        category: TagCategory,
        modules: AnatomyModules,
        customTags: Map<String, List<String>> = emptyMap()
    ): List<String> {
        val result = LinkedHashSet<String>()
        result.addAll(commonOptions[category].orEmpty())
        if (modules.penis) result.addAll(penisOptions[category].orEmpty())
        if (modules.clitoris) result.addAll(clitorisOptions[category].orEmpty())
        if (modules.vagina) result.addAll(vaginaOptions[category].orEmpty())
        if (modules.analProstate) result.addAll(analOptions(includeProstate = modules.penis)[category].orEmpty())
        result.addAll(customTags[category.key].orEmpty().map(String::trim).filter(String::isNotEmpty))
        return result.toList()
    }

    fun splitTokens(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split("、", ",", "，", "\n")
            .map(String::trim)
            .filter(String::isNotEmpty)
            .distinct()
    }

    fun toggleTagInText(current: String, tag: String): String {
        val tokens = splitTokens(current).toMutableList()
        if (!tokens.remove(tag)) {
            tokens.add(tag)
        }
        return tokens.joinToString("、")
    }
}
