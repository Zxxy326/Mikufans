package dev.frost819.newbv.biliapi.http.entity.pgc

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/**
 * PGC 榜条目。
 *
 * `/pgc/web/rank/list` 的响应在 result.list，`/pgc/season/rank/web/list` 在 data.list；
 * BiliResponse 同时声明了 data 与 result，因此两者都能映射到同一个 DTO。
 *
 * `rank` / `rating` 在不同接口上可能是数字或字符串，统一收成 JsonElement，
 * 由仓库层解析成展示文案，避免反序列化失败拖垮整个分区。
 */
@Serializable
data class PgcRankListData(
    val list: List<PgcRankItem> = emptyList(),
)

@Serializable
data class PgcRankItem(
    val title: String,
    val cover: String,
    @SerialName("season_id")
    val seasonId: Long,
    val rank: JsonElement? = null,
    val rating: JsonElement? = null,
    val url: String? = null,
    @SerialName("new_ep")
    val newEp: PgcRankNewEp? = null,
)

@Serializable
data class PgcRankNewEp(
    @SerialName("index_show")
    val indexShow: String? = null,
)
