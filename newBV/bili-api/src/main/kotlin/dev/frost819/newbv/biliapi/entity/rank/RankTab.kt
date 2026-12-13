package dev.frost819.newbv.biliapi.entity.rank

/**
 * 排行榜分区。
 *
 * 与 PiliPlus 的 `RankType` 对齐：
 * - `rid != null` 的走 UGC 分区榜 `/x/web-interface/ranking/v2`
 * - `seasonType != null` 的走 PGC 榜 `/pgc/web/rank/list`（seasonType=1 另有 season 榜）
 *
 * 完整分区列表见 [entries]。
 */
enum class RankTab(
    val label: String,
    val rid: Int? = null,
    val seasonType: Int? = null,
) {
    All("全站", rid = 0),
    Anime("番剧", seasonType = 1),
    Guochuang("国创", seasonType = 4),
    Douga("动画", rid = 1005),
    Music("音乐", rid = 1003),
    Dance("舞蹈", rid = 1004),
    Game("游戏", rid = 1008),
    Knowledge("知识", rid = 1010),
    Tech("科技", rid = 1012),
    Sport("运动", rid = 1018),
    Car("汽车", rid = 1013),
    Food("美食", rid = 1020),
    Animal("动物", rid = 1024),
    Kichiku("鬼畜", rid = 1007),
    Fashion("时尚", rid = 1014),
    Ent("娱乐", rid = 1002),
    Cinephile("影视", rid = 1001),
    Documentary("记录", seasonType = 3),
    Movie("电影", seasonType = 2),
    Tv("剧集", seasonType = 5),
    Variety("综艺", seasonType = 7),
    ;

    companion object {
        val entries: List<RankTab> = values().toList()
    }
}

/**
 * 排行榜条目统一展示模型。
 *
 * UGC 与 PGC 两个榜单接口返回结构不同，统一成这一层供 UI 共用；
 * 点击时按 [isPgc] 分派到番剧详情或 UGC 详情。
 */
data class RankEntry(
    val title: String,
    val cover: String,
    /** 作者名 / 番剧副标题，用于卡片第二行。 */
    val subtitle: String,
    /** 热度描述（播放量或评分），用于列表右侧。 */
    val score: String,
    val aid: Long? = null,
    val bvid: String? = null,
    val authorMid: Long? = null,
    val seasonId: Long? = null,
) {
    val isPgc: Boolean get() = seasonId != null
}
