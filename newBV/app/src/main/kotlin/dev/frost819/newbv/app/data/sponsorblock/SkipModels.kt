package dev.frost819.newbv.app.data.sponsorblock

/**
 * 片段处理策略。
 *
 * 与 BilibiliSponsorBlock / PiliPlus 的 SkipType 一一对应：
 * - [AlwaysSkip]：进入片段立即跳到片段末尾；
 * - [SkipOnce]：同一次播放中只自动跳一次，用户手动拖回后不再抢进度；
 * - [SkipManually]：只在界面上提示"发现了片段"，由用户自行决定（不自动跳）；
 * - [ShowOnly]：只在进度条上标出区间，不提示也不跳；
 * - [Disable]：完全忽略该类别。
 */
enum class SkipType(
    val label: String,
) {
    AlwaysSkip("总是跳过"),
    SkipOnce("跳过一次"),
    SkipManually("手动跳过"),
    ShowOnly("仅显示"),
    Disable("禁用"),
}

/**
 * 片段类别，[apiName] 对齐上游协议里的 `category` 字段。
 *
 * 类别会随上游协议增加，因此用字符串映射而不是序号，未知类别直接忽略。
 * [defaultSkipType] 是用户未配置时的默认策略：只对"明显与内容无关"的类别默认自动跳，
 * 其余默认仅显示，避免替用户做过于激进的决定。
 */
enum class SkipCategory(
    val apiName: String,
    val title: String,
    val shortTitle: String,
    /** 进度条标记颜色（ARGB），沿用上游配色，便于与其它客户端一致。 */
    val color: Long,
    val defaultSkipType: SkipType,
) {
    Sponsor("sponsor", "赞助/恰饭", "赞助", 0xFF00D400, SkipType.AlwaysSkip),
    SelfPromo("selfpromo", "无偿/自我推广", "推广", 0xFFFFFF00, SkipType.AlwaysSkip),
    ExclusiveAccess("exclusive_access", "独家访问/抢先体验", "品牌合作", 0xFF008A5C, SkipType.ShowOnly),
    Interaction("interaction", "三连/互动提醒", "三连提醒", 0xFFCC00FF, SkipType.ShowOnly),
    PoiHighlight("poi_highlight", "精彩时刻/重点", "精彩时刻", 0xFFFF1684, SkipType.ShowOnly),
    Intro("intro", "过场/开场动画", "开场动画", 0xFF00FFFF, SkipType.AlwaysSkip),
    Outro("outro", "鸣谢/结束画面", "片尾", 0xFF0202ED, SkipType.AlwaysSkip),
    Preview("preview", "回顾/概要", "预览", 0xFF008FD6, SkipType.ShowOnly),
    Padding("padding", "填充内容/前黑/后黑", "填充内容", 0xFF222222, SkipType.AlwaysSkip),
    Filler("filler", "离题闲聊/玩笑", "离题", 0xFF7300FF, SkipType.ShowOnly),
    MusicOffTopic("music_offtopic", "音乐:非音乐部分", "非音乐", 0xFFFF9900, SkipType.ShowOnly),
    Jumpscare("jumpscare", "惊吓片段", "惊吓", 0xFFE53935, SkipType.ShowOnly),
    ;

    companion object {
        /** 未知类别返回 null，由调用方忽略该片段。 */
        fun fromApi(name: String?): SkipCategory? = entries.firstOrNull { it.apiName == name }
    }
}

/** 空降助手的默认值。 */
object SkipHelperDefaults {
    /**
     * 默认服务器。
     *
     * 原版 BilibiliSponsorBlock 已于 2026-12 停止维护并关停官方服务端
     * （`bsbsb.top` 的 api 路径现已 404）。这里指向实测可用的社区实例
     * （继承原数据库；社区维护的 mirror 列表见
     * github.com/BilibiliSponsorBlock/server_list）。镜像会变动，用户可自行修改。
     */
    const val Server = "https://120-25-171-215.sslip.io"
}

/** 服务端返回的一条片段（毫秒区间）。 */
data class SkipSegment(
    val startMs: Long,
    val endMs: Long,
    val category: SkipCategory,
    val uuid: String = "",
)

/**
 * 空降片段的展示模型：进度条标记与播放器「空降片段」列表共用。
 *
 * 进度条只看 `startMs/endMs/color`；列表额外需要类别简称与策略文案。
 * 两处用同一个列表而不是各维护一份，避免"进度条上有、列表里却没有"。
 *
 * @property shortTitle 类别简称（如「赞助」「片尾」），列表行首展示
 * @property policyLabel 当前生效策略的显示名（如「总是跳过」）
 */
data class SkipMark(
    val startMs: Long,
    val endMs: Long,
    val color: Long,
    val shortTitle: String = "",
    val policyLabel: String = "",
)

/**
 * 类别策略的读写。
 *
 * 持久化格式为 `Category=ordinal;Category=ordinal`：类别增删不需要迁移脚本，
 * 解析失败的条目直接跳过、回落到 [SkipCategory.defaultSkipType]。
 */
object SkipPolicies {
    fun parse(raw: String): Map<SkipCategory, SkipType> {
        if (raw.isBlank()) return emptyMap()
        return raw
            .split(';')
            .mapNotNull { item ->
                val parts = item.split('=')
                if (parts.size != 2) return@mapNotNull null
                val category = SkipCategory.entries.firstOrNull { it.name == parts[0].trim() } ?: return@mapNotNull null
                val type = SkipType.entries.getOrNull(parts[1].trim().toIntOrNull() ?: -1) ?: return@mapNotNull null
                category to type
            }.toMap()
    }

    fun policyOf(
        category: SkipCategory,
        parsed: Map<SkipCategory, SkipType>,
    ): SkipType = parsed[category] ?: category.defaultSkipType

    /** 返回写入某类别策略后的序列化串。 */
    fun with(
        raw: String,
        category: SkipCategory,
        type: SkipType,
    ): String {
        val merged = parse(raw).toMutableMap().apply { this[category] = type }
        return merged.entries.joinToString(";") { "${it.key.name}=${it.value.ordinal}" }
    }
}
