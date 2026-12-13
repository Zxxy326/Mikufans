package dev.frost819.newbv.biliapi.repositories

import dev.frost819.newbv.biliapi.entity.rank.RankEntry
import dev.frost819.newbv.biliapi.entity.rank.RankTab
import dev.frost819.newbv.biliapi.entity.ugc.UgcItem
import dev.frost819.newbv.biliapi.http.BiliHttpApi
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive

/**
 * 排行榜数据仓库。
 *
 * 分区口径与 PiliPlus 的 `ZoneController` 一致：
 * - 有 `rid` 的分区 → UGC 榜 `/x/web-interface/ranking/v2`
 * - 有 `seasonType` 且为 1（番剧）→ `/pgc/web/rank/list`
 * - 其余 `seasonType` → `/pgc/season/rank/web/list`
 */
class RankRepository {

    suspend fun getRankEntries(tab: RankTab): List<RankEntry> =
        when {
            tab.rid != null -> getUgcRank(tab.rid)
            tab.seasonType != null -> getPgcRank(tab.seasonType)
            else -> emptyList()
        }

    private suspend fun getUgcRank(rid: Int): List<RankEntry> =
        BiliHttpApi
            .getRankVideoData(rid)
            .getResponseData()
            .list
            .map { UgcItem.fromVideoInfo(it) }
            .map { it.toRankEntry() }

    private suspend fun getPgcRank(seasonType: Int): List<RankEntry> {
        val data =
            if (seasonType == 1) {
                BiliHttpApi.getPgcRankData(seasonType).getResponseData()
            } else {
                BiliHttpApi.getPgcSeasonRankData(seasonType).getResponseData()
            }
        return data.list.map { item ->
            RankEntry(
                title = item.title,
                cover = item.cover,
                subtitle = item.newEp?.indexShow ?: "番剧",
                // rating 形如 "8.8分"，rank 可能是数字或字符串，按原始文本展示即可
                score = item.rating.asText() ?: item.rank.asText()?.let { "TOP $it" } ?: "",
                seasonId = item.seasonId,
            )
        }
    }

    private fun UgcItem.toRankEntry() =
        RankEntry(
            title = title,
            cover = cover,
            subtitle = author,
            score = if (play >= 0) "${play.toLong()} 播放" else "—",
            aid = aid,
            bvid = bvid,
            authorMid = authorMid,
        )
}

/** 榜单字段在数字/字符串之间摇摆，统一取原始文本。 */
private fun JsonElement?.asText(): String? =
    (this as? JsonPrimitive)?.content?.takeIf { it.isNotBlank() }
