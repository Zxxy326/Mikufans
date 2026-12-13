package dev.frost819.newbv.app.ui.screen.personal

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import androidx.compose.material3.Icon
import coil3.compose.AsyncImage
import dev.frost819.newbv.app.data.AccountUiState
import dev.frost819.newbv.app.ui.component.FocusSaver
import dev.frost819.newbv.app.ui.component.focusSaverItem
import dev.frost819.newbv.app.ui.glass.GlassPageHead
import dev.frost819.newbv.app.ui.glass.GlassSectionTitle
import dev.frost819.newbv.app.ui.glass.GlassTheme
import dev.frost819.newbv.app.ui.glass.aerialFocus
import dev.frost819.newbv.app.ui.glass.glassSurface
import dev.frost819.newbv.app.ui.navigation.LoginRoute
import dev.frost819.newbv.app.ui.navigation.SettingsRoute
import dev.frost819.newbv.app.ui.navigation.UserSwitchRoute
import dev.frost819.newbv.app.ui.navigation.navigateFromVideoCard
import dev.frost819.newbv.app.util.formatHourMinSec
import dev.frost819.newbv.app.util.toWanString
import dev.frost819.newbv.app.viewmodel.home.HomeViewModel
import dev.frost819.newbv.app.viewmodel.personal.PersonalViewModel
import dev.frost819.newbv.app.viewmodel.user.UserViewModel
import dev.frost819.newbv.core.focus.touchClickable
import dev.frost819.newbv.app.ui.hugeicons.HugeIcons

/**
 * 我的栏目（Liquid Glass 版）。
 *
 * 设计稿 .me-wrap：左列 profile 卡 + 功能卡，右列观看历史 + 每周必看。
 * 功能行点击保持原有语义：收藏/稍后再看/追番切到对应子页列表；设置入口独立成卡片。
 * 尺寸按 1px = 0.5dp 换算。
 */
@Composable
fun GlassPersonalContent(
    modifier: Modifier = Modifier,
    navController: NavController,
    focusSaver: FocusSaver,
    userViewModel: UserViewModel = hiltViewModel(),
    personalViewModel: PersonalViewModel = hiltViewModel(),
    homeViewModel: HomeViewModel = hiltViewModel(),
) {
    val userState by userViewModel.uiState.collectAsState()
    val personalState by personalViewModel.uiState.collectAsState()
    val homeState by homeViewModel.uiState.collectAsState()

    var subPage by remember { mutableStateOf(MeSubPage.None) }

    LaunchedEffect(subPage) {
        when (subPage) {
            MeSubPage.History -> personalViewModel.refresh(dev.frost819.newbv.data.datastore.PersonalTopNavItem.History)
            MeSubPage.Favorite -> personalViewModel.refresh(dev.frost819.newbv.data.datastore.PersonalTopNavItem.Favorite)
            MeSubPage.ToView -> personalViewModel.refresh(dev.frost819.newbv.data.datastore.PersonalTopNavItem.ToView)
            MeSubPage.Following -> personalViewModel.refresh(dev.frost819.newbv.data.datastore.PersonalTopNavItem.FollowingSeason)
            MeSubPage.None -> Unit
        }
    }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(start = 36.dp, end = 36.dp, top = 10.dp),
    ) {
        GlassPageHead(
            title = "我的",
            subtitle = "个人空间 · 观看记录与收藏",
        )

        if (subPage != MeSubPage.None) {
            MeSubList(
                modifier = Modifier.fillMaxSize(),
                subPage = subPage,
                state = personalState,
                navController = navController,
                focusSaver = focusSaver,
                onBack = { subPage = MeSubPage.None },
            )
            return
        }

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 左列：profile + 功能卡。
            Column(
                modifier = Modifier.width(310.dp).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(11.dp),
            ) {
                ProfileCard(
                    modifier = Modifier.weight(1.1f),
                    state = userState,
                    onClick = {
                        // 未登录直接进登录页；已登录则进账号切换（可添加/切换账号）
                        if (!userState.isLogin) {
                            navController.navigate(LoginRoute)
                        } else {
                            navController.navigate(UserSwitchRoute)
                        }
                    },
                )
                FunctionCard(
                    modifier = Modifier.weight(1f),
                    focusSaver = focusSaver,
                    favoriteCount = personalState.favoriteFolders.sumOf { it.mediaCount },
                    toViewCount = personalViewModel.toViewItems.size,
                    followingCount = personalState.followingTotal,
                    onNavigate = { subPage = it },
                    onSettings = { navController.navigate(SettingsRoute) },
                )
            }

            // 右列：观看历史 + 每周必看。
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                HistoryCard(
                    modifier = Modifier.weight(1.15f),
                    items = personalState.historyItems.take(6),
                    focusSaver = focusSaver,
                    onMore = { subPage = MeSubPage.History },
                    onClick = { item ->
                        val data =
                            dev.frost819.newbv.app.ui.component.videocard.VideoCardData(
                                avid = item.oid,
                                bvid = item.bvid,
                                title = item.title,
                                cover = item.cover,
                                upName = item.author,
                                upMid = item.mid,
                                timeString = (item.duration * 1000L).formatHourMinSec(),
                            )
                        navController.navigateFromVideoCard(data)
                    },
                )
                PicksCard(
                    modifier = Modifier.weight(1f),
                    items = homeState.recommendItems.take(5),
                    focusSaver = focusSaver,
                    onClick = { item ->
                        val data =
                            dev.frost819.newbv.app.ui.component.videocard.VideoCardData(
                                avid = item.aid,
                                bvid = item.bvid,
                                title = item.title,
                                cover = item.cover,
                                playString = item.play.takeIf { it != -1 }.toWanString(),
                                danmakuString = item.danmaku.takeIf { it != -1 }.toWanString(),
                                timeString = (item.duration * 1000L).formatHourMinSec(),
                                upName = item.author,
                                upMid = item.authorMid,
                            )
                        navController.navigateFromVideoCard(data)
                    },
                )
            }
        }
    }
}

private enum class MeSubPage { None, History, Favorite, ToView, Following }

/**
 * 个人资料卡：头像 + 昵称 + UID + Lv + 三项统计。
 *
 * 整卡可聚焦点击：未登录时进入登录页，已登录时进入账号切换。
 * 用 TV 的 [Surface] 而非 `touchClickable`，因为后者只处理触摸，
 * 遥控器的方向键聚焦与确定键不生效。
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun ProfileCard(
    modifier: Modifier = Modifier,
    state: AccountUiState,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }

    Surface(
        onClick = onClick,
        modifier = modifier.onFocusChanged { focused = it.isFocused },
        shape = ClickableSurfaceDefaults.shape(shape = MaterialTheme.shapes.medium),
        colors =
            ClickableSurfaceDefaults.colors(
                // 不跟随 TV Surface 的「聚焦反色」：这张卡是玻璃底 + 渐变头像，
                // 反色会把白字压进近白底里看不见。焦点反馈交给外圈粉色描边。
                containerColor = Color.Transparent,
                contentColor = Color.White,
                focusedContainerColor = Color.Transparent,
                focusedContentColor = Color.White,
            ),
        // 焦点反馈统一由主题色描边表达，取消放大：头像卡不再被撑大溢出面板。
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1f),
    ) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .glassSurface(cornerRadius = 11.dp)
                .then(
                    if (focused) {
                        Modifier.border(1.5.dp, GlassTheme.FocusPink, RoundedCornerShape(11.dp))
                    } else {
                        Modifier
                    },
                )
                .padding(15.dp),
        verticalArrangement = Arrangement.SpaceEvenly,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier =
                    Modifier
                        .width(50.dp)
                        .height(50.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(GlassTheme.FocusPink, Color(139, 92, 246)),
                            ),
                        ),
                contentAlignment = Alignment.Center,
            ) {
                if (state.avatar.isNotBlank()) {
                    AsyncImage(
                        model = state.avatar,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                    )
                } else {
                    Text(text = state.username.take(1), fontSize = 18.sp, color = Color.White)
                }
            }
            Column(modifier = Modifier.padding(start = 11.dp)) {
                Text(
                    text = if (state.isLogin) state.username.ifBlank { "未登录" } else "点击登录",
                    fontSize = 15.sp,
                    color = Color.White,
                )
                Text(
                    text =
                        if (state.isLogin) {
                            buildString {
                                append("UID: ${state.uid}")
                                if (state.level > 0) append("  ·  Lv${state.level}")
                                if (state.isSeniorMember) append("  ·  硬核会员")
                            }
                        } else {
                            "登录后可同步收藏、追番与观看历史"
                        },
                    fontSize = 7.sp,
                    color = Color.White.copy(alpha = 0.46f),
                    modifier = Modifier.padding(top = 3.5.dp),
                )
                if (state.isLogin && state.sign.isNotBlank()) {
                    Text(
                        text = state.sign,
                        fontSize = 7.sp,
                        color = Color.White.copy(alpha = 0.72f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 3.5.dp),
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 9.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            // 关注/粉丝/获赞均来自账号接口，未登录时显示占位符。
            ProfileStat(value = if (state.isLogin) state.following.toCountString() else "--", label = "关注")
            ProfileStat(value = if (state.isLogin) state.follower.toCountString() else "--", label = "粉丝")
            ProfileStat(value = if (state.isLogin) state.likes.toCountString() else "--", label = "获赞")
        }
    }
    }
}

/** 统计数格式化：万级用一位小数，其余按整数显示。 */
private fun Long.toCountString(): String =
    if (this < 10_000L) {
        toString()
    } else {
        "${(this / 1000) / 10f}万"
    }

@Composable
private fun ProfileStat(
    value: String,
    label: String,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontSize = 13.sp, color = Color.White)
        Text(
            text = label,
            fontSize = 6.5.sp,
            color = Color.White.copy(alpha = 0.46f),
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

/** 功能卡：设置入口卡片 + 三个功能入口。 */
@Composable
private fun FunctionCard(
    modifier: Modifier = Modifier,
    focusSaver: FocusSaver,
    favoriteCount: Int,
    toViewCount: Int,
    followingCount: Int,
    onNavigate: (MeSubPage) -> Unit,
    onSettings: () -> Unit,
) {
    var settingsFocused by remember { mutableStateOf(false) }
    Column(
        modifier =
            modifier
                .glassSurface(cornerRadius = 11.dp)
                .padding(12.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .aerialFocus(focused = settingsFocused, cornerRadius = 7.dp, scaleTarget = 1.03f)
                    .glassSurface(cornerRadius = 7.dp, focused = settingsFocused)
                    .onFocusChanged { settingsFocused = it.isFocused }
                    .focusable()
                    .touchClickable(onClick = onSettings)
                    .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = HugeIcons.HugeSettings,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(17.dp),
                )
                Column(modifier = Modifier.padding(start = 9.dp)) {
                    Text(text = "设置", fontSize = 12.sp, color = Color.White)
                    Text(
                        text = "偏好与设备 · 遥控器可完整操作",
                        fontSize = 6.5.sp,
                        color = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
        }
        Column(
            modifier = Modifier.fillMaxSize().padding(top = 7.dp),
            verticalArrangement = Arrangement.SpaceEvenly,
        ) {
            FunctionRow(
                modifier = Modifier.focusSaverItem(focusSaver, "me_favorite"),
                label = "我的收藏",
                value = if (favoriteCount > 0) "$favoriteCount 个视频" else "暂无收藏",
                onClick = { onNavigate(MeSubPage.Favorite) },
            )
            FunctionRow(
                modifier = Modifier.focusSaverItem(focusSaver, "me_toview"),
                label = "稍后再看",
                value = if (toViewCount > 0) "已加载 $toViewCount 个" else "暂无待看",
                onClick = { onNavigate(MeSubPage.ToView) },
            )
            FunctionRow(
                modifier = Modifier.focusSaverItem(focusSaver, "me_following"),
                label = "我的追番",
                value = if (followingCount > 0) "$followingCount 部番剧" else "暂无追番",
                onClick = { onNavigate(MeSubPage.Following) },
            )
        }
    }
}

@Composable
private fun FunctionRow(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .height(26.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(if (focused) Color.White.copy(alpha = 0.08f) else Color.Transparent)
                .aerialFocus(
                    focused = focused,
                    cornerRadius = 4.dp,
                    scaleTarget = 1.02f,
                    showSheen = false,
                )
                .onFocusChanged { focused = it.isFocused }
                .focusable()
                .touchClickable(onClick = onClick)
                .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, fontSize = 8.sp, color = Color.White)
        Text(text = value, fontSize = 6.5.sp, color = Color.White.copy(alpha = 0.46f))
    }
}

/** 观看历史卡：3 列小图网格。 */
@Composable
private fun HistoryCard(
    modifier: Modifier = Modifier,
    items: List<dev.frost819.newbv.biliapi.entity.user.HistoryItem>,
    focusSaver: FocusSaver,
    onMore: () -> Unit,
    onClick: (dev.frost819.newbv.biliapi.entity.user.HistoryItem) -> Unit,
) {
    Column(
        modifier =
            modifier
                .glassSurface(cornerRadius = 11.dp)
                .padding(12.dp),
    ) {
        GlassSectionTitle(title = "观看历史", en = "WATCH HISTORY")
        // 两行卡片要吃满面板：用网格实际可用高度反推行高，而不是写死封面高度。
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val rowHeight = (maxHeight - 7.dp) / 2
            // 16dp = 标题行 + 上方留白，剩余高度全部给封面；高度无约束时回退原值。
            val coverHeight =
                if (maxHeight == Dp.Infinity) 44.dp else (rowHeight - 16.dp).coerceAtLeast(40.dp)
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                itemsIndexed(items, key = { _, item -> "hist_${item.oid}" }) { index, item ->
                    var focused by remember { mutableStateOf(false) }
                    Column(
                        modifier =
                            Modifier
                                .clip(RoundedCornerShape(4.5.dp))
                                .aerialFocus(focused = focused, cornerRadius = 4.5.dp, scaleTarget = 1.04f)
                                .onFocusChanged { focused = it.isFocused }
                                .focusable()
                                .touchClickable(onClick = { onClick(item) })
                                .focusSaverItem(focusSaver, "me_hist_$index"),
                    ) {
                        AsyncImage(
                            model = item.cover,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .height(coverHeight)
                                    .clip(RoundedCornerShape(4.5.dp)),
                        )
                        Text(
                            text = item.title,
                            fontSize = 7.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
                if (items.isEmpty()) {
                    item(span = { GridItemSpan(3) }) {
                        Text(
                            text = "暂无观看历史",
                            fontSize = 8.sp,
                            color = Color.White.copy(alpha = 0.46f),
                        )
                    }
                }
            }
        }
    }
}

/** 每周必看：5 列推荐卡。 */
@Composable
private fun PicksCard(
    modifier: Modifier = Modifier,
    items: List<dev.frost819.newbv.biliapi.entity.ugc.UgcItem>,
    focusSaver: FocusSaver,
    onClick: (dev.frost819.newbv.biliapi.entity.ugc.UgcItem) -> Unit,
) {
    Column(
        modifier =
            modifier
                .glassSurface(cornerRadius = 11.dp)
                .padding(12.dp),
    ) {
        GlassSectionTitle(title = "每周必看", en = "WEEKLY PICKS")
        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            itemsIndexed(items, key = { _, item -> "pick_${item.aid}" }) { index, item ->
                var focused by remember { mutableStateOf(false) }
                Column(
                    modifier =
                        Modifier
                            .clip(RoundedCornerShape(4.5.dp))
                            .aerialFocus(focused = focused, cornerRadius = 4.5.dp, scaleTarget = 1.04f)
                            .onFocusChanged { focused = it.isFocused }
                            .focusable()
                            .touchClickable(onClick = { onClick(item) })
                            .focusSaverItem(focusSaver, "me_pick_$index"),
                ) {
                    AsyncImage(
                        model = item.cover,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .clip(RoundedCornerShape(4.5.dp)),
                    )
                    Text(
                        text = item.title,
                        fontSize = 7.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
        }
    }
}

/** 功能行点击后的子页列表（简化：展示标题与返回提示，复用原有子页需改路由）。 */
@Composable
private fun MeSubList(
    modifier: Modifier = Modifier,
    subPage: MeSubPage,
    state: dev.frost819.newbv.app.viewmodel.personal.PersonalUiState,
    navController: NavController,
    focusSaver: FocusSaver,
    onBack: () -> Unit,
) {
    Column(
        modifier =
            modifier
                .glassSurface(cornerRadius = 11.dp)
                .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GlassSectionTitle(
                title =
                    when (subPage) {
                        MeSubPage.History -> "观看历史"
                        MeSubPage.Favorite -> "我的收藏"
                        MeSubPage.ToView -> "稍后再看"
                        MeSubPage.Following -> "我的追番"
                        MeSubPage.None -> ""
                    },
            )
            Box(
                modifier =
                    Modifier
                        .padding(start = 12.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color.White.copy(alpha = 0.1f))
                        .aerialFocus(false, cornerRadius = 5.dp)
                        .touchClickable(onClick = onBack)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Text(text = "返回", fontSize = 7.sp, color = Color.White)
            }
        }
        Text(
            text =
                when (subPage) {
                    MeSubPage.History -> "共 ${state.historyItems.size} 条记录"
                    MeSubPage.Favorite -> "共 ${state.favoriteItems.size} 个收藏"
                    MeSubPage.ToView -> "稍后再看列表"
                    MeSubPage.Following -> "共 ${state.followingSeasons.size} 部番剧"
                    MeSubPage.None -> ""
                },
            fontSize = 9.sp,
            color = Color.White.copy(alpha = 0.72f),
        )
    }
}
