package dev.frost819.newbv.app.ui.screen.home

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import dev.frost819.newbv.app.ui.component.FocusSaver
import dev.frost819.newbv.app.ui.component.ListFooterTip
import dev.frost819.newbv.app.ui.component.focusSaverItem
import dev.frost819.newbv.app.ui.component.videocard.VideoCardData
import dev.frost819.newbv.app.ui.glass.GlassPageHead
import dev.frost819.newbv.app.ui.glass.GlassTheme
import dev.frost819.newbv.app.ui.glass.aerialFocus
import dev.frost819.newbv.app.ui.glass.glassSurface
import dev.frost819.newbv.app.ui.navigation.UserSpaceRoute
import dev.frost819.newbv.app.ui.navigation.navigateFromVideoCard
import dev.frost819.newbv.app.util.formatHourMinSec
import dev.frost819.newbv.app.util.toWanString
import dev.frost819.newbv.app.viewmodel.home.HomeViewModel
import dev.frost819.newbv.biliapi.entity.user.DynamicVideo
import dev.frost819.newbv.core.focus.touchClickable
import kotlinx.coroutines.flow.distinctUntilChanged

/** 关注面板条目：mid + 昵称 + 真实头像 URL。 */
private data class UpEntry(
    val mid: Long,
    val name: String,
    val avatar: String,
)

/**
 * 动态栏目（Liquid Glass 版）。
 *
 * 设计稿 .dynamic-wrap：左侧 400px 关注 UP 面板 + 右侧 feed 卡片流（上方小图、下方标题）。
 * 左侧 UP 列表取自账号的完整关注列表（含头像），不再从动态流去重——那样既拿不到
 * 没发过动态的 UP，也拿不到头像。关注列表未就绪时才临时用动态流作者兜底。
 * 尺寸按 1px = 0.5dp 换算。
 */
@Composable
fun GlassDynamicScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel,
    navController: NavController,
    focusSaver: FocusSaver,
) {
    val state by viewModel.uiState.collectAsState()

    if (!state.isLogin) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = "请先登录", fontSize = 18.sp, color = Color.White.copy(alpha = 0.7f))
        }
        return
    }

    // 优先用完整的关注列表（含头像 URL）；加载中/失败时才用动态流作者兜底。
    val upList =
        remember(state.followedUsers, state.dynamicItems) {
            if (state.followedUsers.isNotEmpty()) {
                state.followedUsers.map { UpEntry(it.mid, it.name, it.avatar) }
            } else {
                state.dynamicItems
                    .fold(LinkedHashMap<Long, UpEntry>()) { acc, item ->
                        if (item.authorMid !in acc) {
                            acc[item.authorMid] = UpEntry(item.authorMid, item.author, "")
                        }
                        acc
                    }.values.toList()
            }
        }

    val feedListState = rememberLazyListState()

    // 滚动接近末尾时加载下一页。首次列表较短时会自动补齐首屏，
    // 解决"动态加载不全"——此前 UI 从未触发过 loadDynamic 的第二页。
    LaunchedEffect(
        feedListState,
        state.dynamicItems.size,
        state.dynamicHasMore,
        state.dynamicLoading,
        state.dynamicError,
    ) {
        snapshotFlow {
            feedListState.layoutInfo.visibleItemsInfo
                .lastOrNull()
                ?.index ?: 0
        }.distinctUntilChanged()
            .collect { index ->
                if (index >= state.dynamicItems.size - 5 &&
                    state.dynamicHasMore &&
                    !state.dynamicLoading
                ) {
                    viewModel.loadDynamic()
                }
            }
    }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(start = 36.dp, end = 36.dp, top = 10.dp),
    ) {
        GlassPageHead(
            title = "动态",
            subtitle = "我关注的 UP 主 · 最新投稿",
        )

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(13.dp),
        ) {
            // 左列：关注 UP 面板。
            Column(
                modifier =
                    Modifier
                        .width(200.dp)
                        .fillMaxHeight()
                        .glassSurface(cornerRadius = 11.dp)
                        .padding(13.dp),
            ) {
                Text(
                    text =
                        "我关注的 UP 主 (${upList.size})" +
                            if (state.followedLoading) " · 加载中" else "",
                    fontSize = 10.sp,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 9.dp),
                )
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 3.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    itemsIndexed(upList, key = { _, entry -> entry.mid }) { index, entry ->
                        UpItem(
                            modifier = Modifier.focusSaverItem(focusSaver, "dynamic_up_$index"),
                            name = entry.name,
                            avatarUrl = entry.avatar,
                            onClick = {
                                navController.navigate(
                                    UserSpaceRoute(mid = entry.mid, name = entry.name),
                                )
                            },
                        )
                    }
                }
            }

            // 右列：动态 feed。
            LazyColumn(
                modifier = Modifier.fillMaxSize().weight(1f),
                state = feedListState,
                contentPadding = PaddingValues(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                itemsIndexed(
                    items = state.dynamicItems,
                    key = { index, _ -> "dynamic_$index" },
                ) { index, item ->
                    FeedCard(
                        modifier = Modifier.focusSaverItem(focusSaver, "dynamic_feed_$index"),
                        item = item,
                        onClick = {
                            val data =
                                VideoCardData(
                                    avid = item.aid,
                                    bvid = item.bvid.orEmpty(),
                                    cid = item.cid,
                                    epid = item.epid,
                                    title = item.title,
                                    cover = item.cover,
                                    playString = item.play.takeIf { it != -1 }.toWanString(),
                                    danmakuString = item.danmaku.takeIf { it != -1 }.toWanString(),
                                    timeString = (item.duration * 1000L).formatHourMinSec(),
                                    upName = item.author,
                                    upMid = item.authorMid,
                                    pubTime = item.pubTime,
                                )
                            navController.navigateFromVideoCard(data)
                        },
                    )
                }
                item {
                    ListFooterTip(
                        isLoading = state.dynamicLoading,
                        isError = state.dynamicError,
                        hasMore = state.dynamicHasMore,
                        itemsIsEmpty = state.dynamicItems.isEmpty(),
                        onRetry = { viewModel.loadDynamic() },
                    )
                }
            }
        }
    }
}

/** UP 主条目：真实头像（失败时回退首字）+ 昵称。行高加大便于遥控器操作。 */
@Composable
private fun UpItem(
    modifier: Modifier = Modifier,
    name: String,
    avatarUrl: String,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .height(42.dp)
                .clip(RoundedCornerShape(9.dp))
                .glassSurface(cornerRadius = 9.dp, focused = focused)
                .aerialFocus(focused = focused, cornerRadius = 9.dp, scaleTarget = 1.03f)
                .onFocusChanged { focused = it.isFocused }
                .focusable()
                .touchClickable(onClick = onClick)
                .padding(horizontal = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .width(34.dp)
                    .height(34.dp)
                    .clip(CircleShape)
                    .background(GlassTheme.FocusPink.copy(alpha = 0.7f)),
            contentAlignment = Alignment.Center,
        ) {
            // 首字垫底：头像 URL 为空或加载失败时仍有可辨识的占位。
            Text(
                text = name.take(1),
                fontSize = 11.sp,
                color = Color.White,
            )
            if (avatarUrl.isNotBlank()) {
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                )
            }
        }
        Text(
            text = name,
            fontSize = 10.5.sp,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 9.dp),
        )
    }
}

/** feed 卡片：左侧封面 + 右侧标题/UP/统计，高度 85dp（设计稿 170px）。 */
@Composable
private fun FeedCard(
    modifier: Modifier = Modifier,
    item: DynamicVideo,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .height(85.dp)
                .clip(RoundedCornerShape(10.dp))
                .glassSurface(cornerRadius = 10.dp, focused = focused)
                .aerialFocus(focused = focused, cornerRadius = 10.dp, scaleTarget = 1.02f)
                .onFocusChanged { focused = it.isFocused }
                .focusable()
                .touchClickable(onClick = onClick)
                .padding(7.dp),
        horizontalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        AsyncImage(
            model = item.cover,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier =
                Modifier
                    .width(125.dp)
                    .height(71.dp)
                    .clip(RoundedCornerShape(6.dp)),
        )
        Column(
            modifier = Modifier.weight(1f).align(Alignment.CenterVertically),
        ) {
            Text(
                text = item.author,
                fontSize = 7.sp,
                color = GlassTheme.FocusPink,
            )
            Text(
                text = item.title,
                fontSize = 12.sp,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 5.dp),
            )
            Text(
                text = "${item.play.takeIf { it >= 0 }.toWanString()}播放  ·  ${item.danmaku.takeIf { it >= 0 }.toWanString()}弹幕",
                fontSize = 6.5.sp,
                color = Color.White.copy(alpha = 0.46f),
                modifier = Modifier.padding(top = 5.dp),
            )
        }
    }
}
