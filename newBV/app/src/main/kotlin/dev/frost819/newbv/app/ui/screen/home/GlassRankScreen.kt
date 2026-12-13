package dev.frost819.newbv.app.ui.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import dev.frost819.newbv.app.ui.component.FocusSaver
import dev.frost819.newbv.app.ui.component.focusSaverItem
import dev.frost819.newbv.app.ui.component.videocard.VideoCardData
import dev.frost819.newbv.app.ui.glass.GlassChipRow
import dev.frost819.newbv.app.ui.glass.GlassPageHead
import dev.frost819.newbv.app.ui.glass.GlassSectionTitle
import dev.frost819.newbv.app.ui.glass.GlassTheme
import dev.frost819.newbv.app.ui.glass.aerialFocus
import dev.frost819.newbv.app.ui.glass.glassSurface
import dev.frost819.newbv.app.ui.navigation.PgcFeatureRoute
import dev.frost819.newbv.app.ui.navigation.navigateFromVideoCard
import dev.frost819.newbv.app.viewmodel.home.RankViewModel
import dev.frost819.newbv.biliapi.entity.rank.RankEntry
import dev.frost819.newbv.core.focus.touchClickable

/**
 * 排行榜栏目（Liquid Glass 版）。
 *
 * 分区口径与数据来自 PiliPlus 的 `RankType` / `ZoneController`：
 * 21 个分区，UGC 走 ranking/v2，PGC 走 pgc/web/rank/list。
 * 旧实现用热门流按 tab 轮转伪造榜单，已废除。
 */
@Composable
fun GlassRankScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    focusSaver: FocusSaver,
    onFocusUp: () -> Unit,
    viewModel: RankViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(start = 36.dp, end = 36.dp, top = 10.dp),
    ) {
        GlassPageHead(
            title = "排行榜",
            subtitle = "分区榜单 · 每日更新 · 发现正在被观看的内容",
        )

        GlassChipRow(
            items = state.tabs.map { it.label },
            selectedIndex = state.selectedIndex,
            onSelect = viewModel::selectTab,
            modifier = Modifier.padding(bottom = 11.dp),
            onFocusUp = onFocusUp,
        )

        when {
            state.loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "榜单加载中…",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.6f),
                    )
                }
                return
            }

            state.errorMessage != null -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = state.errorMessage!!,
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.75f),
                        )
                        Text(
                            text = "按确定键重试",
                            fontSize = 10.sp,
                            color = GlassTheme.FocusPink,
                            modifier =
                                Modifier
                                    .padding(top = 10.dp)
                                    .focusable()
                                    .touchClickable(onClick = viewModel::retry),
                        )
                    }
                }
                return
            }

            state.entries.isEmpty() -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "该分区暂无榜单数据",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.6f),
                    )
                }
                return
            }
        }

        val podium = state.entries.take(3)
        val rest = state.entries.drop(3)

        Row(
            modifier = Modifier.fillMaxWidth().height(162.dp),
            horizontalArrangement = Arrangement.spacedBy(11.dp),
        ) {
            podium.forEachIndexed { index, item ->
                PodiumCard(
                    modifier = Modifier.weight(1f),
                    item = item,
                    rank = index + 1,
                    onClick = { item.navigate(navController) },
                )
            }
        }

        GlassSectionTitle(
            title = "更多榜单 · MORE",
            modifier = Modifier.padding(top = 16.dp),
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(4.5.dp),
        ) {
            itemsIndexed(
                items = rest,
                key = { index, _ -> "rank_${state.selectedIndex}_$index" },
            ) { index, item ->
                RankRow(
                    modifier =
                        Modifier.focusSaverItem(
                            focusSaver,
                            "rank_${state.selectedIndex}_row_$index",
                        ),
                    item = item,
                    rank = index + 4,
                    onClick = { item.navigate(navController) },
                )
            }
        }
    }
}

/** 三强领奖台卡片：真实封面 + 金银铜徽章 + 暗色渐变。 */
@Composable
private fun PodiumCard(
    modifier: Modifier = Modifier,
    item: RankEntry,
    rank: Int,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val badgeColor =
        when (rank) {
            1 -> Color(0xFFD9A400)
            2 -> Color(0xFFB8C4D4)
            else -> Color(0xFFB98A5E)
        }
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(11.dp))
                .glassSurface(cornerRadius = 11.dp, focused = focused)
                .aerialFocus(focused = focused, cornerRadius = 11.dp, scaleTarget = 1.04f)
                .onFocusChanged { focused = it.isFocused }
                .focusable()
                .touchClickable(onClick = onClick),
    ) {
        AsyncImage(
            model = item.cover,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f)),
                        ),
                    ),
        )
        Box(
            modifier =
                Modifier
                    .padding(9.dp)
                    .align(Alignment.TopStart)
                    .clip(RoundedCornerShape(5.dp))
                    .background(badgeColor)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
            Text(
                text = "NO.$rank",
                fontSize = 8.sp,
                color = if (rank == 1) Color(0xFF2A1B00) else Color(0xFF1A2030),
            )
        }
        Column(
            modifier =
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 10.dp, end = 10.dp, bottom = 9.dp),
        ) {
            Text(
                text = item.title,
                fontSize = 10.5.sp,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${item.subtitle}  ·  ${item.score}",
                fontSize = 7.sp,
                color = Color.White.copy(alpha = 0.72f),
                modifier = Modifier.padding(top = 3.dp),
            )
        }
    }
}

/** 榜单行：序号 + 小封面 + 标题/副标题 + 热度。 */
@Composable
private fun RankRow(
    modifier: Modifier = Modifier,
    item: RankEntry,
    rank: Int,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .height(33.dp)
                .clip(RoundedCornerShape(8.dp))
                .glassSurface(cornerRadius = 8.dp, focused = focused)
                .aerialFocus(focused = focused, cornerRadius = 8.dp, scaleTarget = 1.02f)
                .onFocusChanged { focused = it.isFocused }
                .focusable()
                .touchClickable(onClick = onClick)
                .padding(horizontal = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = rank.toString(),
            fontSize = 12.sp,
            color = GlassTheme.FocusPink,
            modifier = Modifier.width(19.dp),
        )
        AsyncImage(
            model = item.cover,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier =
                Modifier
                    .width(39.dp)
                    .height(23.dp)
                    .clip(RoundedCornerShape(4.5.dp)),
        )
        Column(
            modifier =
                Modifier
                    .weight(1f)
                    .padding(start = 10.dp),
        ) {
            Text(
                text = item.title,
                fontSize = 9.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = item.subtitle,
                fontSize = 6.5.sp,
                color = Color.White.copy(alpha = 0.46f),
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        Text(
            text = item.score,
            fontSize = 9.sp,
            color = GlassTheme.FocusPink,
            modifier = Modifier.padding(start = 8.dp),
        )
    }
}

/** UGC 走通用视频跳转；PGC 走番剧详情页。 */
private fun RankEntry.navigate(navController: NavController) {
    if (isPgc) {
        seasonId?.let { navController.navigate(PgcFeatureRoute(seasonId = it)) }
        return
    }
    val data =
        VideoCardData(
            avid = aid ?: 0L,
            bvid = bvid.orEmpty(),
            title = title,
            cover = cover,
            playString = score,
            upName = subtitle,
            upMid = authorMid,
        )
    navController.navigateFromVideoCard(data)
}
