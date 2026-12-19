package dev.frost819.newbv.app.data.filter

import dev.frost819.newbv.core.log.Loggers
import dev.frost819.newbv.data.datastore.Prefs

/**
 * 本地内容过滤规则（不依赖账号，标题与弹幕共用一套）。
 *
 * 规则来源是设置里的三个多行文本框：关键词、正则、屏蔽 UP 的 UID。
 * 之所以做成一套共用：用户在"不想看某类内容"这件事上的判断是一致的，
 * 没有必要为推荐流和弹幕各维护一份词表。
 *
 * 性能约定：
 * - 总开关关闭时 [current] 直接返回空快照，不解析、不编译；
 * - 编译结果按"三份原始文本"缓存，文本不变时零开销；
 * - 调用方在列表/弹幕这类高频路径上只需承担字符串 contains 的开销。
 *
 * 线程：读取可能来自 IO（列表装载）与 Default（弹幕过滤），快照不可变；
 * 并发重建只会重复一次编译，不会读到半成品。
 */
object ContentFilter {
    private val logger = Loggers.get("ContentFilter")

    /** 规则条数上限，防止误粘贴超长文本拖慢匹配。 */
    private const val MAX_RULES = 500

    /** 单条规则长度上限。 */
    private const val MAX_RULE_LENGTH = 120

    private data class Snapshot(
        val keywords: List<String>,
        val regexes: List<Regex>,
        val mids: Set<Long>,
    ) {
        val isEmpty: Boolean
            get() = keywords.isEmpty() && regexes.isEmpty() && mids.isEmpty()

        companion object {
            val EMPTY = Snapshot(emptyList(), emptyList(), emptySet())
        }
    }

    @Volatile
    private var snapshot: Snapshot = Snapshot.EMPTY

    @Volatile
    private var snapshotKey: String = ""

    /** 是否有生效中的规则（总开关打开且至少一条规则）。 */
    fun hasRules(): Boolean = !current().isEmpty

    /**
     * 标题是否命中屏蔽规则（推荐流、相关推荐）。
     *
     * @param title 视频标题
     * @param upMid UP 主 UID，用于屏蔽指定 UP；未知时传 0
     */
    fun blockTitle(
        title: String,
        upMid: Long = 0L,
    ): Boolean {
        val rules = current()
        if (rules.isEmpty) return false
        if (upMid != 0L && upMid in rules.mids) return true
        return matchesText(rules, title)
    }

    /** 文本是否命中关键词/正则规则（弹幕内容）。 */
    fun blockText(content: String): Boolean {
        val rules = current()
        return if (rules.isEmpty) false else matchesText(rules, content)
    }

    /** 指定 UID 是否在屏蔽 UP 名单里（用户搜索结果只有 UID，没有标题）。 */
    fun blockUp(mid: Long): Boolean {
        if (mid == 0L) return false
        val rules = current()
        return rules.mids.isNotEmpty() && mid in rules.mids
    }

    private fun matchesText(
        rules: Snapshot,
        text: String,
    ): Boolean {
        if (text.isEmpty()) return false
        // 关键词用忽略大小写的子串匹配：中文场景等价于 contains，英文场景更符合直觉
        if (rules.keywords.isNotEmpty() && rules.keywords.any { text.contains(it, ignoreCase = true) }) {
            return true
        }
        if (rules.regexes.isNotEmpty() && rules.regexes.any { it.containsMatchIn(text) }) {
            return true
        }
        return false
    }

    /**
     * 取当前规则快照；三份原始文本未变时复用上次编译结果。
     */
    private fun current(): Snapshot {
        if (!Prefs.contentFilterEnabled) return Snapshot.EMPTY
        val rawKeywords = Prefs.contentFilterKeywords
        val rawRegexes = Prefs.contentFilterRegexes
        val rawMids = Prefs.contentFilterMids
        val key = rawKeywords + '\u0001' + rawRegexes + '\u0001' + rawMids
        if (key == snapshotKey) return snapshot
        val built = compile(rawKeywords, rawRegexes, rawMids)
        snapshot = built
        snapshotKey = key
        return built
    }

    private fun compile(
        rawKeywords: String,
        rawRegexes: String,
        rawMids: String,
    ): Snapshot {
        val keywords =
            splitLines(rawKeywords).map { it.trim() }.filter { it.isNotEmpty() }.take(MAX_RULES)
        val mids =
            splitLines(rawMids)
                .mapNotNull { it.trim().toLongOrNull() }
                .filter { it > 0L }
                .take(MAX_RULES)
                .toSet()
        val regexes = mutableListOf<Regex>()
        var invalid = 0
        for (line in splitLines(rawRegexes)) {
            val value = line.trim()
            if (value.isEmpty()) continue
            if (value.length > MAX_RULE_LENGTH) {
                invalid++
                continue
            }
            // 支持 /pattern/ 写法（与账号云端规则一致），也接受裸 pattern
            val pattern =
                if (value.length > 1 && value.startsWith("/") && value.endsWith("/")) {
                    value.substring(1, value.length - 1)
                } else {
                    value
                }
            runCatching { Regex(pattern, RegexOption.IGNORE_CASE) }
                .onSuccess { regexes += it }
                .onFailure { invalid++ }
            if (regexes.size >= MAX_RULES) break
        }
        if (invalid > 0) logger.warn { "content filter: $invalid invalid rule(s) skipped" }
        return Snapshot(keywords = keywords, regexes = regexes, mids = mids)
    }

    /** 同时兼容 CRLF 与 LF：TV 上文本可能来自粘贴或不同输入法。 */
    private fun splitLines(raw: String): List<String> =
        if (raw.isEmpty()) emptyList() else raw.split('\n').map { it.removeSuffix("\r") }
}
