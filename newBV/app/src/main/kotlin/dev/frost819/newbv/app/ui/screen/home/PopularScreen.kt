package dev.frost819.newbv.app.ui.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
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
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import dev.frost819.newbv.app.ui.component.FocusSaver
import dev.frost819.newbv.app.ui.component.ListFooterTip
import dev.frost819.newbv.app.ui.component.TvLazyVerticalGrid
import dev.frost819.newbv.app.ui.component.focusSaverItem
import dev.frost819.newbv.app.ui.component.videocard.SmallVideoCard
import dev.frost819.newbv.app.ui.component.videocard.VideoCardData
import dev.frost819.newbv.app.ui.glass.GlassPageHead
import dev.frost819.newbv.app.ui.glass.GlassSectionTitle
import dev.frost819.newbv.app.ui.glass.GlassTheme
import dev.frost819.newbv.app.ui.glass.aerialFocus
import dev.frost819.newbv.app.ui.glass.glassSurface
import dev.frost819.newbv.app.ui.navigation.UserSpaceRoute
import dev.frost819.newbv.app.ui.navigation.navigateFromVideoCard
import dev.frost819.newbv.app.util.formatHourMinSec
import dev.frost819.newbv.app.util.toWanString
import dev.frost819.newbv.app.viewmodel.common.CollectWatchLaterEffects
import dev.frost819.newbv.app.viewmodel.common.WatchLaterViewModel
import dev.frost819.newbv.app.viewmodel.home.HomeViewModel
import dev.frost819.newbv.biliapi.entity.ugc.UgcItem
import dev.frost819.newbv.core.focus.touchClickable
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter

/**
 * 热门视频列表页（Liquid Glass 版）。
 *
 * 信息架构与排行榜保持一致：顶部是固定的 TOP3 榜单，下方是完整热门网格。
 *
 * 旧实现用了一个"固定大图 + 焦点联动"的 Top Shelf：大卡片停在页面顶端不随上下移动，
 * 但内容却跟着网格焦点跳变。焦点位置和视觉主体分裂，在电视上很难预测。
 * 现在 TOP3 是一组真实可聚焦的卡片，网格是独立列表，焦点从网格上键回到底部卡片，
 * 语义与页面结构一一对应。
 *
 * @param viewModel 首页 ViewModel，提供热门数据流。
 * @param navController 导航控制器。
 * @param focusSaver 焦点恢复器。
 */
@Composable
fun PopularScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel,
    navController: NavController,
    focusSaver: FocusSaver,
) {
    val state by viewModel.uiState.collectAsState()
    val gridState = rememberLazyGridState()
    val watchLaterViewModel: WatchLaterViewModel = hiltViewModel()

    CollectWatchLaterEffects(watchLaterViewModel)

    LaunchedEffect(gridState) {
        snapshotFlow {
            gridState.layoutInfo.visibleItemsInfo
                .lastOrNull()
                ?.index
        }.distinctUntilChanged()
            .filter { index ->
                index != null && index >= state.popularItems.size - 20
            }.collect {
                viewModel.loadPopular()
            }
    }

    // TV 默认 Typography 的 titleMedium/bodySmall 自带偏蓝的强调色，
    // 压在深色玻璃面板上会显得字体发灰发蓝。这里只在热门页统一成浅色字阶。
    val baseTypography = MaterialTheme.typography
    val glassTypography =
        baseTypography.copy(
            titleMedium = baseTypography.titleMedium.copy(color = Color.White),
            bodyMedium = baseTypography.bodyMedium.copy(color = Color.White.copy(alpha = 0.78f)),
            labelMedium = baseTypography.labelMedium.copy(color = Color.White.copy(alpha = 0.72f)),
            bodySmall = baseTypography.bodySmall.copy(color = Color.White.copy(alpha = 0.72f)),
        )

    MaterialTheme(typography = glassTypography) {
        Column(
            modifier =
                modifier
                    .fillMaxSize()
                    .padding(start = 36.dp, end = 36.dp, top = 10.dp),
        ) {
            GlassPageHead(
                title = "热门",
                subtitle = "全站实时热度 · 正在被观看的内容",
            )

            val top = state.popularItems.take(3)
            val rest = state.popularItems.drop(3)

            PopularPodiumRow(
                items = top,
                onClick = { item -> navController.navigateFromVideoCard(item.toCardData()) },
            )

            GlassSectionTitle(
                title = "更多热门",
                en = "TRENDING NOW",
                modifier = Modifier.padding(top = 4.dp, bottom = 9.dp),
            )

            TvLazyVerticalGrid(
                modifier = Modifier.fillMaxSize().weight(1f),
                state = gridState,
                columns = GridCells.Fixed(4),
                // 顶部留白让第一行的聚焦描边有空间，不被容器边裁切。
                contentPadding = PaddingValues(top = 6.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp),
                // 网格只在下半屏，默认 0.3f 会把焦点卡片压到视口底部、标题被切。
                // 调小到 0.12f，让焦点项停在偏上位置，下方标题信息完整显示。
                pivotFraction = 0.12f,
            ) {
                itemsIndexed(
                    items = rest,
                    // 用业务 ID 而非 index，保证分页追加时已有卡片复用而非重建。
                    key = { _, item -> item.aid },
                ) { index, item ->
                    val cardData = remember(item) { item.toCardData() }
                    SmallVideoCard(
                        modifier = Modifier.focusSaverItem(focusSaver, "popular_$index"),
                        data = cardData,
                        onClick = { navController.navigateFromVideoCard(cardData) },
                        onGoToDetailPage = {
                            navController.navigateFromVideoCard(cardData, forceDetail = true)
                        },
                        onGoToUpPage =
                            item.authorMid?.let { mid ->
                                { navController.navigate(UserSpaceRoute(mid = mid, name = item.author)) }
                            },
                        onAddWatchLater = { watchLaterViewModel.addToView(aid = item.aid) },
                    )
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    ListFooterTip(
                        isLoading = state.popularLoading,
                        isError = state.popularError,
                        hasMore = state.popularHasMore,
                        itemsIsEmpty = state.popularItems.isEmpty(),
                        onRetry = { viewModel.loadPopular() },
                    )
                }
            }
        }
    }
}

/** 顶部固定 TOP3：三张真实可聚焦的卡片，不再随网格焦点偷偷换内容。 */
@Composable
private fun PopularPodiumRow(
    items: List<UgcItem>,
    onClick: (UgcItem) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(120.dp),
        horizontalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        items.forEachIndexed { index, item ->
            PopularPodiumCard(
                modifier = Modifier.weight(1f),
                item = item,
                rank = index + 1,
                onClick = { onClick(item) },
            )
        }
        // 数据不足 3 条时补空位，避免已有卡片被拉宽变形。
        repeat((3 - items.size).coerceAtLeast(0)) {
            Box(modifier = Modifier.weight(1f))
        }
    }
}

/** TOP3 单卡：真实封面 + 名次徽章 + 标题/热度，焦点反馈用缩放和粉色描边。 */
@Composable
private fun PopularPodiumCard(
    modifier: Modifier = Modifier,
    item: UgcItem,
    rank: Int,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(120.dp)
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
                            colors =
                                listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.88f),
                                ),
                        ),
                    ),
        )
        Box(
            modifier =
                Modifier
                    .padding(9.dp)
                    .align(Alignment.TopStart)
                    .clip(RoundedCornerShape(5.dp))
                    .background(GlassTheme.FocusPink)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
        ) {
            Text(
                text = "TOP $rank",
                fontSize = 8.sp,
                color = Color.White,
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
                fontSize = 9.5.sp,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text =
                    buildString {
                        if (item.play >= 0) append("${item.play.toWanString()}播放")
                        if (item.danmaku >= 0) append("  ·  ${item.danmaku.toWanString()}弹幕")
                    },
                fontSize = 7.sp,
                color = Color.White.copy(alpha = 0.72f),
                modifier = Modifier.padding(top = 3.dp),
            )
        }
    }
}

/** UGC 榜单项 → 通用视频卡片数据， TOP3 与网格共用同一跳转口径。 */
private fun UgcItem.toCardData() =
    VideoCardData(
        avid = aid,
        bvid = bvid,
        title = title,
        cover = cover,
        playString = play.takeIf { it != -1 }.toWanString(),
        danmakuString = danmaku.takeIf { it != -1 }.toWanString(),
        timeString = (duration * 1000L).formatHourMinSec(),
        upName = author,
        upMid = authorMid,
        pubTime = pubTime,
    )
