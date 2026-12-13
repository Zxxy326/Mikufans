package dev.frost819.newbv.app.ui.screen.live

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
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import dev.frost819.newbv.app.ui.component.FocusSaver
import dev.frost819.newbv.app.ui.component.ListFooterTip
import dev.frost819.newbv.app.ui.component.focusSaverItem
import dev.frost819.newbv.app.ui.component.livecard.LiveRoomCardData
import dev.frost819.newbv.app.ui.glass.GlassChip
import dev.frost819.newbv.app.ui.glass.GlassPageHead
import dev.frost819.newbv.app.ui.glass.GlassSectionTitle
import dev.frost819.newbv.app.ui.glass.GlassTheme
import dev.frost819.newbv.app.ui.glass.aerialFocus
import dev.frost819.newbv.app.ui.glass.glassSurface
import dev.frost819.newbv.app.ui.navigation.LivePlayerRoute
import dev.frost819.newbv.app.viewmodel.live.LiveHomeViewModel
import dev.frost819.newbv.core.focus.touchClickable
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * 直播栏目（Liquid Glass 版）。
 *
 * 设计稿 .live-wrap：分区胶囊 + live-feature（60% 主图 + 2 张小图）+ 4 列直播网格。
 * 去掉 newBV 原生二级结构与"我的关注/推荐分区"段落，改为设计稿的推荐主视觉。
 * 尺寸按 1px = 0.5dp 换算。
 */
@Composable
fun GlassLiveContent(
    modifier: Modifier = Modifier,
    navController: NavController,
    focusSaver: FocusSaver,
    onFocusUp: () -> Unit,
    viewModel: LiveHomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val gridState = rememberLazyGridState()
    // tab 用真实分区目录；目录未到时只有"推荐"，到达后自动补齐。
    val tabs = remember(state.areaList) { listOf("推荐") + state.areaList.map { it.name } }
    val isAreaTab = state.selectedTabIndex > 0

    // 切换分区后回到列表顶部，避免沿用上一个分区的滚动位置。
    LaunchedEffect(state.selectedTabIndex) {
        gridState.scrollToItem(0)
    }

    LaunchedEffect(gridState, state.selectedTabIndex) {
        snapshotFlow {
            gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }.distinctUntilChanged().collect { index ->
            if (index == null) return@collect
            if (isAreaTab) {
                if (index >= state.areaItems.size - 4 &&
                    state.areaHasMore &&
                    !state.areaLoading
                ) {
                    viewModel.loadMoreArea()
                }
            } else if (index >= state.recommendItems.size - 4 &&
                state.recommendHasMore &&
                !state.recommendLoading
            ) {
                viewModel.loadMoreRecommend()
            }
        }
    }

    // 当前 tab 的数据源：推荐 tab 用推荐流，分区 tab 用对应分区列表。
    val rooms = if (isAreaTab) state.areaItems else state.recommendItems
    val isLoading = if (isAreaTab) state.areaLoading else state.recommendLoading
    val isError = if (isAreaTab) state.areaError else state.recommendError
    val hasMore = if (isAreaTab) state.areaHasMore else state.recommendHasMore
    val feature = rooms.take(3)
    val grid = rooms.drop(3)

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(start = 36.dp, end = 36.dp, top = 10.dp),
    ) {
        GlassPageHead(
            title = "直播",
            subtitle = "正在直播的 UP 主 · 实时互动",
        )

        // 真实分区目录有 12 个 + 推荐共 13 个，固定 Row 会挤出屏幕，
        // 用 LazyRow 保证每个分区都能通过遥控器横移到达。
        LazyRow(
            modifier = Modifier.padding(bottom = 11.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            itemsIndexed(tabs) { index, text ->
                GlassChip(
                    text = text,
                    selected = index == state.selectedTabIndex,
                    onClick = { viewModel.selectTab(index) },
                    accent = GlassTheme.FocusPink,
                    onFocusUp = onFocusUp,
                )
            }
        }

        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Fixed(4),
            contentPadding = PaddingValues(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            // feature：主图 60% + 右侧两张小图，高度 150dp（设计稿 300px）。
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                    horizontalArrangement = Arrangement.spacedBy(11.dp),
                ) {
                    if (feature.isNotEmpty()) {
                        LiveFeatureMain(
                            modifier = Modifier.weight(1.5f),
                            room = feature[0],
                            focusSaver = focusSaver,
                            onClick = { feature[0].open(navController) },
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        feature.drop(1).take(2).forEachIndexed { index, room ->
                            LiveFeatureSmall(
                                modifier = Modifier.weight(1f),
                                room = room,
                                focusSaver = focusSaver,
                                key = "live_feature_$index",
                                onClick = { room.open(navController) },
                            )
                        }
                        if (feature.size < 3) {
                            repeat(3 - feature.size) {
                                Box(modifier = Modifier.weight(1f).glassSurface(cornerRadius = 9.dp))
                            }
                        }
                    }
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                GlassSectionTitle(title = "更多直播 · MORE")
            }

            itemsIndexed(
                items = grid,
                key = { _, room -> "live_${room.roomId}" },
            ) { index, room ->
                LiveGridCard(
                    modifier = Modifier.focusSaverItem(focusSaver, "live_grid_$index"),
                    room = room,
                    onClick = { room.open(navController) },
                )
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                ListFooterTip(
                    isLoading = isLoading,
                    isError = isError,
                    hasMore = hasMore,
                    itemsIsEmpty = grid.isEmpty(),
                    onRetry = {
                        if (isAreaTab) viewModel.loadMoreArea() else viewModel.loadMoreRecommend()
                    },
                )
            }
        }
    }
}

@Composable
private fun LiveFeatureMain(
    modifier: Modifier = Modifier,
    room: LiveRoomCardData,
    focusSaver: FocusSaver,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    Box(
        modifier =
            modifier
                .clip(RoundedCornerShape(11.dp))
                .glassSurface(cornerRadius = 11.dp, focused = focused)
                .aerialFocus(focused = focused, cornerRadius = 11.dp, scaleTarget = 1.03f)
                .onFocusChanged { focused = it.isFocused }
                .focusable()
                .touchClickable(onClick = onClick),
    ) {
        AsyncImage(
            model = room.cover,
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
                    .clip(RoundedCornerShape(4.5.dp))
                    .background(Color(244, 63, 94))
                    .padding(horizontal = 7.dp, vertical = 3.5.dp),
        ) {
            Text(text = "● 直播中", fontSize = 7.sp, color = Color.White)
        }
        Column(modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)) {
            Text(
                text = room.title,
                fontSize = 16.sp,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${room.uname}  ·  ${room.onlineString}人观看",
                fontSize = 8.sp,
                color = Color.White.copy(alpha = 0.72f),
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun LiveFeatureSmall(
    modifier: Modifier = Modifier,
    room: LiveRoomCardData,
    focusSaver: FocusSaver,
    key: String,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    Box(
        modifier =
            modifier
                .clip(RoundedCornerShape(9.dp))
                .glassSurface(cornerRadius = 9.dp, focused = focused)
                .aerialFocus(focused = focused, cornerRadius = 9.dp, scaleTarget = 1.03f)
                .onFocusChanged { focused = it.isFocused }
                .focusable()
                .touchClickable(onClick = onClick),
    ) {
        AsyncImage(
            model = room.cover,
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
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f)),
                        ),
                    ),
        )
        Column(modifier = Modifier.align(Alignment.BottomStart).padding(8.dp)) {
            Text(
                text = room.title,
                fontSize = 9.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${room.uname} · ${room.onlineString}观看",
                fontSize = 6.5.sp,
                color = Color.White.copy(alpha = 0.72f),
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}

@Composable
private fun LiveGridCard(
    modifier: Modifier = Modifier,
    room: LiveRoomCardData,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    Column(
        modifier =
            modifier
                .clip(RoundedCornerShape(9.dp))
                .glassSurface(cornerRadius = 9.dp, focused = focused)
                .aerialFocus(focused = focused, cornerRadius = 9.dp, scaleTarget = 1.04f)
                .onFocusChanged { focused = it.isFocused }
                .focusable()
                .touchClickable(onClick = onClick)
                .padding(4.5.dp),
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(66.dp)) {
            AsyncImage(
                model = room.cover,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(6.dp)),
            )
            Box(
                modifier =
                    Modifier
                        .padding(4.dp)
                        .align(Alignment.TopStart)
                        .clip(RoundedCornerShape(3.5.dp))
                        .background(Color(244, 63, 94).copy(alpha = 0.9f))
                        .padding(horizontal = 4.5.dp, vertical = 2.dp),
            ) {
                Text(text = "${room.onlineString}观看", fontSize = 6.sp, color = Color.White)
            }
        }
        Text(
            text = room.title,
            fontSize = 7.5.sp,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 5.5.dp),
        )
        Text(
            text = room.uname,
            fontSize = 6.sp,
            color = Color.White.copy(alpha = 0.46f),
            modifier = Modifier.padding(top = 2.5.dp),
        )
    }
}

private fun LiveRoomCardData.open(navController: NavController) {
    navController.navigate(
        LivePlayerRoute(
            roomId = roomId,
            title = title,
            cover = cover,
        ),
    )
}
