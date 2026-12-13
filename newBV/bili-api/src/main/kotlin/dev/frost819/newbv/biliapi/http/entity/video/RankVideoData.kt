package dev.frost819.newbv.biliapi.http.entity.video

import kotlinx.serialization.Serializable

/** `/x/web-interface/ranking/v2` 响应体：data.list。条目结构与热门 VideoInfo 一致。 */
@Serializable
data class RankVideoData(
    val list: List<VideoInfo> = emptyList(),
)
