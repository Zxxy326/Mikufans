package dev.frost819.newbv.biliapi.http.entity.user

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * UP 主状态数（`x/space/upstat`）。
 *
 * 个人资料卡只需要其中的 [likes]（获赞次数）；播放/阅读量保留在结构中，
 * 便于以后接入真实统计而不必再改接口层。
 */
@Serializable
data class UpStatData(
    val likes: Long = 0,
    @SerialName("archive")
    val archive: ViewStat = ViewStat(),
    @SerialName("article")
    val article: ViewStat = ViewStat(),
) {
    @Serializable
    data class ViewStat(
        val view: Long = 0,
    )
}
