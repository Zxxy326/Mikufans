package dev.frost819.newbv.app.ui.screen.pgc

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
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
import dev.frost819.newbv.app.ui.glass.GlassChipRow
import dev.frost819.newbv.app.ui.glass.GlassPageHead
import dev.frost819.newbv.app.ui.glass.GlassSectionTitle
import dev.frost819.newbv.app.ui.glass.GlassTheme
import dev.frost819.newbv.app.ui.glass.aerialFocus
import dev.frost819.newbv.app.ui.glass.glassSurface
import dev.frost819.newbv.app.ui.navigation.PgcFeatureRoute
import dev.frost819.newbv.app.viewmodel.pgc.PgcViewModel
import dev.frost819.newbv.core.focus.touchClickable

/**
 * 追番栏目（Liquid Glass 版）。
 *
 * 设计稿 .chase-wrap：页面标题 + 分区胶囊 + banner(620×280px) + 统计面板 +
 * 6 列 3:4 番剧卡片。去掉 newBV 原生二级 TopNav（已由全局 8 栏目导航取代）。
 * 尺寸按 1px = 0.5dp 换算。
 */
@Composable
fun GlassPgcContent(
    modifier: Modifier = Modifier,
    navController: NavController,
    focusSaver: FocusSaver,
    viewModel: PgcViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val gridState = rememberLazyGridState()
    val tabs = remember { PgcTabItem.entries.map { it.displayName } }
    var selectedTab by remember { mutableStateOf(0) }

    val bannerItem = state.carouselItems.firstOrNull()
    val featuredItem = state.items.firstOrNull()

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(start = 36.dp, end = 36.dp, top = 10.dp),
    ) {
        GlassPageHead(
            title = "追番",
            subtitle = "你的番剧更新提醒 · 继续未看完的故事",
        )

        GlassChipRow(
            items = tabs,
            selectedIndex = selectedTab,
            onSelect = { index ->
                selectedTab = index
                viewModel.switchType(PgcTabItem.entries[index].pgcType)
            },
            modifier = Modifier.padding(bottom = 13.dp),
            accent = GlassTheme.FocusPink,
        )

        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Fixed(6),
            contentPadding = PaddingValues(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            // banner + 统计面板：全宽，高度 140dp（设计稿 280px）。
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier.fillMaxWidth().height(140.dp),
                    horizontalArrangement = Arrangement.spacedBy(13.dp),
                ) {
                    ChaseBanner(
                        modifier = Modifier.width(310.dp),
                        cover = bannerItem?.cover.orEmpty(),
                        title = bannerItem?.title ?: "暂无追番",
                        subtitle = featuredItem?.subTitle.orEmpty(),
                        focusSaver = focusSaver,
                        onClick = {
                            bannerItem?.seasonId?.toLong()?.let { id ->
                                navController.navigate(PgcFeatureRoute(seasonId = id))
                            }
                        },
                    )
                    ChaseStats(
                        modifier = Modifier.weight(1f),
                        total = state.items.size,
                        updateStatus = featuredItem?.subTitle.orEmpty(),
                        rating = featuredItem?.rating?.takeIf { it != "0" && it.isNotBlank() }.orEmpty(),
                    )
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                GlassSectionTitle(title = "我的追番 · MY ANIME")
            }

            itemsIndexed(
                items = state.items,
                key = { index, _ -> "pgc_${selectedTab}_$index" },
            ) { index, item ->
                SeasonPoster(
                    modifier = Modifier.focusSaverItem(focusSaver, "pgc_item_${selectedTab}_$index"),
                    cover = item.cover,
                    title = item.title,
                    badge = item.rating.takeIf { it != "0" }?.let { "$it 分" },
                    onClick = {
                        runCatching { navController.navigate(PgcFeatureRoute(seasonId = item.seasonId.toLong())) }
                    },
                )
            }
        }
    }
}

/** 追番 banner：真实封面 + 左暗渐变 + 标题。 */
@Composable
private fun ChaseBanner(
    modifier: Modifier = Modifier,
    cover: String,
    title: String,
    subtitle: String,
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
        if (cover.isNotBlank()) {
            AsyncImage(
                model = cover,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.9f), Color.Transparent),
                        ),
                    ),
        )
        Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(14.dp),
        ) {
            Text(
                text = title,
                fontSize = 19.sp,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                fontSize = 8.5.sp,
                color = Color.White.copy(alpha = 0.72f),
                modifier = Modifier.padding(top = 5.dp),
            )
        }
    }
}

/** 统计面板：全部使用当前分区接口返回的真实字段。 */
@Composable
private fun ChaseStats(
    modifier: Modifier = Modifier,
    total: Int,
    updateStatus: String,
    rating: String,
) {
    Column(
        modifier =
            modifier
                .glassSurface(cornerRadius = 11.dp)
                .padding(14.dp),
        verticalArrangement = Arrangement.SpaceEvenly,
    ) {
        StatLine(label = "当前分区", value = total.toString())
        StatLine(label = "更新状态", value = updateStatus.ifBlank { "--" })
        StatLine(label = "评分", value = rating.ifBlank { "--" })
    }
}

@Composable
private fun StatLine(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, fontSize = 7.5.sp, color = Color.White.copy(alpha = 0.46f))
        Text(text = value, fontSize = 15.sp, color = Color.White)
    }
}

/** 3:4 番剧海报卡片。 */
@Composable
private fun SeasonPoster(
    modifier: Modifier = Modifier,
    cover: String,
    title: String,
    badge: String?,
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
        Box(modifier = Modifier.fillMaxWidth().height(115.dp)) {
            AsyncImage(
                model = cover,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(6.dp)),
            )
            if (badge != null) {
                Box(
                    modifier =
                        Modifier
                            .padding(4.dp)
                            .align(Alignment.TopStart)
                            .clip(RoundedCornerShape(3.5.dp))
                            .background(GlassTheme.FocusPink.copy(alpha = 0.9f))
                            .padding(horizontal = 5.dp, vertical = 2.5.dp),
                ) {
                    Text(text = badge, fontSize = 6.sp, color = Color.White)
                }
            }
        }
        Text(
            text = title,
            fontSize = 7.5.sp,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 5.5.dp),
        )
    }
}
