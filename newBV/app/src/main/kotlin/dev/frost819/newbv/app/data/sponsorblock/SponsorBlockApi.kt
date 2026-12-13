package dev.frost819.newbv.app.data.sponsorblock

import dev.frost819.newbv.core.log.Loggers
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.BrowserUserAgent
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/**
 * 空降助手的片段数据源。
 *
 * 走 BilibiliSponsorBlock 的公共协议（PiliPlus 用的也是这套）：
 *
 * ```
 * GET {server}/api/skipSegments?videoID={bvid}&cid={cid}
 * -> [{ "segment": [起, 止]（毫秒）, "category": "sponsor", "UUID": "...", ... }]
 * ```
 *
 * 服务器地址可由用户配置（默认公共实例），因此这里是唯一需要关心 host 的地方。
 * 请求失败一律返回空列表：跳过功能属于增强，不该因为它报错干扰播放。
 */
object SponsorBlockApi {
    private val logger = Loggers.get("SponsorBlock")

    private val json =
        Json {
            ignoreUnknownKeys = true
            isLenient = true
        }

    private val client: HttpClient by lazy {
        HttpClient(OkHttp) {
            BrowserUserAgent()
            install(HttpTimeout) {
                connectTimeoutMillis = CONNECT_TIMEOUT_MS
                socketTimeoutMillis = SOCKET_TIMEOUT_MS
                requestTimeoutMillis = REQUEST_TIMEOUT_MS
            }
        }
    }

    private const val CONNECT_TIMEOUT_MS = 5_000L
    private const val SOCKET_TIMEOUT_MS = 8_000L
    private const val REQUEST_TIMEOUT_MS = 8_000L

    suspend fun fetchSegments(
        server: String,
        bvid: String,
        cid: Long,
    ): List<SkipSegment> {
        val base = server.trim().trimEnd('/')
        if (base.isEmpty() || bvid.isEmpty() || cid <= 0L) return emptyList()
        return runCatching {
            val body =
                client
                    .get("$base/api/skipSegments") {
                        parameter("videoID", bvid)
                        parameter("cid", cid)
                    }.bodyAsText()
            parseSegments(body)
        }.onFailure { error ->
            // 服务器不可达/返回非 JSON 都走这里，属于可预期情况，只记 debug 级别。
            logger.error(error) { "fetch skipSegments failed, server=$base" }
        }.getOrElse { emptyList() }
    }

    /**
     * 解析片段数组。
     *
     * 逐条容错：单条结构异常只丢弃该条，不影响其余片段；未知类别同样丢弃。
     */
    internal fun parseSegments(body: String): List<SkipSegment> {
        val root = runCatching { json.parseToJsonElement(body) }.getOrNull() as? JsonArray ?: return emptyList()
        return root.mapNotNull { element ->
            val obj = element as? JsonObject ?: return@mapNotNull null
            val pair = obj["segment"] as? JsonArray ?: return@mapNotNull null
            if (pair.size < 2) return@mapNotNull null
            // 注意单位：上游 segment 给的是【秒】（如 53.653），本项目内部统一用毫秒，
            // PiliPlus 的 SegmentModel 同样在解析时乘 1000。漏乘会得到 53ms，
            // 表现为"永远不触发跳过"。
            val startSeconds =
                (pair[0] as? JsonPrimitive)
                    ?.contentOrNull
                    ?.toDoubleOrNull()
                    ?: return@mapNotNull null
            val endSeconds =
                (pair[1] as? JsonPrimitive)
                    ?.contentOrNull
                    ?.toDoubleOrNull()
                    ?: return@mapNotNull null
            val start = (startSeconds * 1000.0).toLong()
            val end = (endSeconds * 1000.0).toLong()
            if (end <= start || start < 0L) return@mapNotNull null
            val category =
                SkipCategory.fromApi((obj["category"] as? JsonPrimitive)?.contentOrNull)
                    ?: return@mapNotNull null
            SkipSegment(
                startMs = start,
                endMs = end,
                category = category,
                uuid = (obj["UUID"] as? JsonPrimitive)?.contentOrNull.orEmpty(),
            )
        }
    }
}
