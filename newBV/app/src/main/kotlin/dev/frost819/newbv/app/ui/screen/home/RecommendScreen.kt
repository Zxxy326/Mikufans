package dev.frost819.newbv.app.ui.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import dev.frost819.newbv.app.ui.component.FocusSaver
import dev.frost819.newbv.app.ui.component.focusSaverItem
import dev.frost819.newbv.app.ui.glass.GlassTheme
import dev.frost819.newbv.app.ui.glass.aerialFocus
import dev.frost819.newbv.app.ui.glass.glassSurface
import dev.frost819.newbv.app.ui.component.videocard.VideoCardData
import dev.frost819.newbv.app.ui.navigation.UserSpaceRoute
import dev.frost819.newbv.app.ui.navigation.navigateFromVideoCard
import dev.frost819.newbv.app.util.CoverPreloader
import dev.frost819.newbv.app.util.formatHourMinSec
import dev.frost819.newbv.app.util.heroCoverSize
import dev.frost819.newbv.app.util.toWanString
import dev.frost819.newbv.app.viewmodel.common.CollectWatchLaterEffects
import dev.frost819.newbv.app.viewmodel.common.WatchLaterEffect
import dev.frost819.newbv.app.viewmodel.common.WatchLaterViewModel
import dev.frost819.newbv.app.viewmodel.home.HomeViewModel
import dev.frost819.newbv.biliapi.entity.ugc.UgcItem
import dev.frost819.newbv.core.focus.touchClickable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import dev.frost819.newbv.app.ui.hugeicons.HugeIcons

/**
 * 首页推荐（Liquid Glass 版，像素级对齐设计稿 home-liquid-glass.html）。
 *
 * 设计稿 1920x1080 舞台，电视 density=2（320dpi），故设计稿 1px = 0.5dp。
 * 结构：整页 Hero 海报底 + 左侧信息（今日强推/大标题/UP主数据/视频简介/统计/按钮）
 * + 底部"为你推荐"横滑行（5 张 16:9 卡片）。焦点移到任意卡片时 Hero 同步切换。
 * 简介取推荐接口的 desc，单行省略；无简介时保留占位行，避免下方元素跳动。
 *
 * 焦点索引由卡片 onFocusChanged 上报，Hero 用 derivedStateOf 取对应条目，ViewModel 不改。
 *
 * @param viewModel 首页 ViewModel，提供推荐数据流。
 * @param navController 导航控制器。
 * @param focusSaver 焦点恢复器。
 */
@Composable
fun RecommendScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel,
    navController: NavController,
    focusSaver: FocusSaver,
    onPlayFocusReady: (FocusRequester) -> Unit = {},
) {
    val state by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()
    val watchLaterViewModel: WatchLaterViewModel = hiltViewModel()
    // 用 State 对象而不是委托 var：焦点变化只通过 snapshotFlow/derivedStateOf 读取，
    // 不让最外层 RecommendScreen 的组合作用域订阅它（否则每移一次焦点整页重组）。
    val focusedIndex = remember { mutableIntStateOf(0) }
    // 本地记录已加入稍后再看的视频，让按钮能显示正确状态并支持再次点击移除。
    val watchLaterAdded = remember { mutableStateSetOf<Long>() }
    var pendingWatchLater by remember { mutableStateOf<Long?>(null) }

    CollectWatchLaterEffects(watchLaterViewModel)

    // 请求失败时回滚本地乐观状态，避免按钮显示“已加入”但实际并未加入。
    LaunchedEffect(watchLaterViewModel) {
        watchLaterViewModel.effect.collect { effect ->
            if (effect is WatchLaterEffect.ShowToast) {
                pendingWatchLater?.let { aid ->
                    when {
                        effect.message.startsWith("添加失败") -> watchLaterAdded.remove(aid)
                        effect.message.startsWith("移除失败") -> watchLaterAdded.add(aid)
                    }
                }
                pendingWatchLater = null
            }
        }
    }

    // 横滑到倒数第 8 条时预加载下一页。
    LaunchedEffect(listState) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }.distinctUntilChanged()
            .filter { index ->
                index != null &&
                    state.recommendItems.isNotEmpty() &&
                    index >= state.recommendItems.size - 8
            }.collect {
                viewModel.loadRecommend()
            }
    }

    // 注意：这里只以推荐列表为 key，focusedIndex 交给 derivedStateOf 惰性读取。
    // 若把 focusedIndex 写进 remember key，每次焦点移动都会重建并让整页重组。
    // 再把 State 本身传给 Hero 组件、由它们在各自作用域内读 .value，
    // 重组范围就收缩到 Hero 自身，底部 LazyRow 的卡片不会跟着重建。
    val heroItemState =
        remember(state.recommendItems) {
            derivedStateOf {
                state.recommendItems.getOrNull(focusedIndex.intValue)
                    ?: state.recommendItems.firstOrNull()
            }
        }

    // Hero 封面统一请求尺寸 + 相邻封面预热。
    //
    // 焦点落到第 i 张卡时，把 i±1 的全屏封面提前解码进内存缓存，下一次左右移动
    // 就能直接命中缓存（Hero 用同一尺寸请求，缓存 key 才对得上）。
    // 只预热相邻一张：全屏图每张约 8MB，5 张全解码会挤占弱电视的内存缓存反而更慢。
    // 120ms 去抖：快速连按时不为每个途经项都发起解码，只认真停在某一项时的那个。
    val context = LocalContext.current
    val heroCover = remember(context) { heroCoverSize(context) }
    // 用 snapshotFlow 观察焦点索引，而不是把 focusedIndex 放进 LaunchedEffect 的 key：
    // 后者会在每次焦点变化时重启最外层组合作用域，导致整页（含底部卡片行）重组。
    val latestItems = rememberUpdatedState(state.recommendItems)
    LaunchedEffect(Unit) {
        snapshotFlow { focusedIndex.intValue to latestItems.value }
            .distinctUntilChanged()
            .collectLatest { (index, items) ->
                if (items.size <= 1) return@collectLatest
                delay(120)
                val (coverWidth, coverHeight) = heroCover
                for (offset in intArrayOf(1, -1)) {
                    CoverPreloader.preload(
                        context = context,
                        url = items.getOrNull(index + offset)?.cover,
                        width = coverWidth,
                        height = coverHeight,
                    )
                }
            }
    }

    Box(modifier = modifier.fillMaxSize()) {
        HeroBackdrop(itemState = heroItemState, coverSize = heroCover)
        HeroInfo(
            itemState = heroItemState,
            onPlayFocusReady = onPlayFocusReady,
            watchLaterAdded = watchLaterAdded,
            onPlay = { item ->
                navController.navigateFromVideoCard(item.toVideoCardData())
            },
            onToggleWatchLater = { item ->
                pendingWatchLater = item.aid
                if (item.aid in watchLaterAdded) {
                    watchLaterViewModel.delToView(item.aid)
                    watchLaterAdded.remove(item.aid)
                } else {
                    watchLaterViewModel.addToView(aid = item.aid, bvid = item.bvid)
                    watchLaterAdded.add(item.aid)
                }
            },
        )

        // 底部推荐区：设计稿 left/right 88px→44dp、bottom 44px→22dp。
        Column(
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(start = 44.dp, end = 44.dp, bottom = 22.dp),
        ) {
            // 设计稿 recs-head：h2 28px→14sp、en 12px→6sp、margin-bottom 18px→9dp。
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 9.dp),
            ) {
                Text(
                    text = "为你推荐",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                )
                Text(
                    text = "RECOMMENDED FOR YOU",
                    fontSize = 6.sp,
                    color = GlassTheme.FocusPink,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 6.sp),
                    modifier = Modifier.padding(bottom = 2.dp),
                )
            }
            LazyRow(
                // 卡片内容按显式行高约 119dp，留 5dp 余量避免第二行信息被裁。
                modifier = Modifier.fillMaxWidth().height(124.dp),
                state = listState,
                contentPadding = PaddingValues(horizontal = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp), // 设计稿 gap 20px
            ) {
                itemsIndexed(
                    items = state.recommendItems,
                    // 用业务 ID 而非 index：分页追加/刷新时旧项得以复用，避免整行重建。
                    key = { _, item -> item.aid },
                ) { index, item ->
                    HomeRecCard(
                        modifier =
                            Modifier
                                .focusSaverItem(focusSaver, "rcmd_$index")
                                .onFocusChanged { if (it.isFocused) focusedIndex.intValue = index },
                        item = item,
                        onClick = {
                            navController.navigateFromVideoCard(item.toVideoCardData())
                        },
                        onLongClick = { watchLaterViewModel.addToView(aid = item.aid) },
                    )
                }
            }
        }
    }
}

/** 推荐条目统一转成播放器所需的数据，Hero 按钮和卡片共用。 */
private fun UgcItem.toVideoCardData(): VideoCardData =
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

/**
 * Hero 底图：当前焦点视频封面 + 设计稿的双层渐变遮罩。
 *
 * 设计稿 hero-veil：横向 rgba(4,8,14,.9)→.72→.34→.14，纵向底部 .86→.42→transparent。
 * 强左侧遮罩保证任意封面下文字都可读。
 *
 * 封面请求**显式指定解码尺寸**（[coverSize]），而不是交给 AsyncImage 按测量约束推断：
 * 尺寸固定后，预热（[CoverPreloader]）与这里的请求才会命中同一条内存缓存条目，
 * 焦点切换时才真的零解码。AsyncImage 对已带 sizeResolver 的 request 会原样使用、不覆盖。
 */
@Composable
private fun HeroBackdrop(
    itemState: State<UgcItem?>,
    coverSize: Pair<Int, Int>,
) {
    val item = itemState.value
    val cover = item?.cover
    val context = LocalContext.current
    val request =
        remember(cover, coverSize) {
            cover?.let {
                ImageRequest
                    .Builder(context)
                    .data(it)
                    .size(coverSize.first, coverSize.second)
                    // 显式关闭：全局 ImageLoader 虽已 crossfade(false)，但 Hero 每次焦点
                    // 移动都会换图，若请求层仍默认淡入，会连续 200ms 每帧重录整屏。
                    .crossfade(false)
                    .build()
            }
        }
    // 封面 + 横向 veil + 纵向 veil 合并为同一个绘制节点（见 [HeroVeils]），
    // 避免三个全屏 RenderNode 各自参与合成 —— 32 位弱 GPU 电视上合成开销明显。
    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF05070A))) {
        if (request != null) {
            AsyncImage(
                model = request,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(modifier = Modifier.fillMaxSize().then(HeroVeils))
        }
    }
}

/**
 * Hero 的两层渐变遮罩：横向左深右浅保证文字可读，纵向底部加深压住推荐区。
 *
 * 用 drawWithCache 把两条渐变预先构建好，并在同一个绘制回调里顺序绘制，
 * 这样只占一个 RenderNode（原来是两个 Box，两个独立图层）。
 */
private val HeroVeils: Modifier =
    Modifier.drawWithCache {
        val horizontal =
            Brush.horizontalGradient(
                colors =
                    listOf(
                        Color(4, 8, 14, 230),
                        Color(4, 8, 14, 184),
                        Color(4, 8, 14, 87),
                        Color(4, 8, 14, 36),
                    ),
            )
        val vertical =
            Brush.verticalGradient(
                colors =
                    listOf(
                        Color.Transparent,
                        Color.Transparent,
                        Color(4, 8, 14, 107),
                        Color(4, 8, 14, 219),
                    ),
            )
        onDrawBehind {
            drawRect(brush = horizontal)
            drawRect(brush = vertical)
        }
    }

/**
 * Hero 左侧信息区：像素级对齐设计稿 hero-body（left 88px、top 248px）。
 *
 * 补齐设计稿的全部元素：今日强推标签、92px 大标题、UP主/播放/弹幕、
 * 两行简介、统计行、立即播放/稍后再看按钮。
 */
@Composable
private fun BoxScope.HeroInfo(
    itemState: State<UgcItem?>,
    onPlayFocusReady: (FocusRequester) -> Unit,
    watchLaterAdded: Set<Long>,
    onPlay: (UgcItem) -> Unit,
    onToggleWatchLater: (UgcItem) -> Unit,
) {
    val item = itemState.value ?: return
    val currentWatchLaterAdded = item.aid in watchLaterAdded
    // 简介来自推荐接口的 desc：压平换行、去掉首尾空白，空串时也占一行高度，
    // 保证下方统计行/按钮的位置不随数据长短跳动。
    // 按条目缓存：焦点切换时只重建一次字符串，而不是每次重组都 replace/trim。
    val heroDesc =
        remember(item) {
            item.desc
                ?.replace('\n', ' ')
                ?.trim()
                ?.takeIf { it.isNotBlank() }
                ?: ""
        }
    val durationText = remember(item) { (item.duration * 1000L).formatHourMinSec() }
    val subText =
        remember(item) {
            buildString {
                append(item.author)
                if (item.play >= 0) append("  ·  播放 ${item.play.toWanString()}")
                if (item.danmaku >= 0) append("  ·  弹幕 ${item.danmaku.toWanString()}")
            }
        }
    // 内容现在从屏幕顶端算起，top 113dp 对应设计稿 248px 稍上方一点，
    // 给按钮留出固定高度，避免被底部推荐区挤压成空条。
    Column(
        modifier =
            Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth(0.62f)
                .padding(start = 44.dp, top = 113.dp, bottom = 160.dp),
    ) {
        // 设计稿 tag：padding 9x18px→4.5x9dp、字号 16px→8sp。
        Box(
            modifier =
                Modifier
                    .clip(RoundedCornerShape(5.dp))
                    .background(Color(251, 114, 153, 56))
                    .padding(horizontal = 9.dp, vertical = 4.5.dp),
        ) {
            Text(
                text = "今日强推",
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                color = Color(255, 211, 224),
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 8.sp),
            )
        }
        // 标题字号按实机反馈从 46sp 收到 40sp：双行仍完整，给下方简介/统计留呼吸空间。
        Text(
            text = item.title,
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            lineHeight = 42.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
        )
        // 设计稿 hero-sub：21px→10.5sp。
        Text(
            text =
                subText,
            fontSize = 10.5.sp,
            color = Color.White.copy(alpha = 0.72f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 10.5.sp),
            modifier = Modifier.padding(top = 4.dp),
        )
        // 视频简介：单行限长省略；固定 15dp 高度与下方统计行对齐，不因简介长短跳动。
        Text(
            text = heroDesc,
            fontSize = 9.5.sp,
            color = Color.White.copy(alpha = 0.68f),
            lineHeight = 14.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 9.5.sp, lineHeight = 14.5.sp),
            modifier = Modifier.padding(top = 8.dp).height(15.dp),
        )
        // 设计稿 hero-stats：16px→8sp、gap 18px→9dp、margin-top 20px→10dp。
        // 数字字形比中文矮一截，基线对齐时视觉重心偏高；给时长单独下移 1dp 与两侧对齐。
        Row(
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            modifier = Modifier.padding(top = 7.dp),
        ) {
            Text(
                text = "推荐",
                fontSize = 8.sp,
                color = Color.White.copy(alpha = 0.46f),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
            )
            Text(
                text = durationText,
                fontSize = 8.sp,
                color = Color.White.copy(alpha = 0.46f),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                modifier = Modifier.padding(top = 1.dp),
            )
            Text(
                text = "4K 超清",
                fontSize = 8.sp,
                color = Color.White.copy(alpha = 0.46f),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
            )
        }
        // 设计稿 hero-actions：主按钮粉色实心、次按钮半透明玻璃，均可聚焦/点击。
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 9.dp),
        ) {
            HeroActionButton(
                text = "立即播放",
                icon = HugeIcons.HugePlayArrow,
                primary = true,
                onFocusReady = onPlayFocusReady,
                onClick = { onPlay(item) },
            )
            HeroActionButton(
                text = if (currentWatchLaterAdded) "已加入稍后再看" else "稍后再看",
                icon = if (currentWatchLaterAdded) HugeIcons.HugeBookmarkAdded else HugeIcons.HugeBookmarkAdd,
                primary = false,
                onClick = { onToggleWatchLater(item) },
            )
        }
    }
}

/** Hero 操作按钮：固定高度，避免被父布局压成空条；焦点态复用 Fresnel 环。 */
@Composable
private fun HeroActionButton(
    text: String,
    icon: ImageVector,
    primary: Boolean,
    onFocusReady: (FocusRequester) -> Unit = {},
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    // 按钮组合完成后把已绑定的 requester 上报，外部即可在按键时请求焦点。
    LaunchedEffect(Unit) { onFocusReady(focusRequester) }
    Row(
        modifier =
            Modifier
                .focusRequester(focusRequester)
                .height(34.dp)
                .aerialFocus(focused = focused, cornerRadius = 8.dp, scaleTarget = 1.06f)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    if (primary) Color(251, 114, 153, 235) else Color.White.copy(alpha = 0.13f),
                )
                .border(
                    0.5.dp,
                    if (primary) Color(255, 190, 210, 160) else Color.White.copy(alpha = 0.34f),
                    RoundedCornerShape(8.dp),
                )
                .onFocusChanged { focused = it.isFocused }
                .clickable(onClick = onClick)
                .padding(horizontal = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(11.dp),
        )
        Text(
            text = text,
            fontSize = 10.5.sp,
            fontWeight = if (primary) FontWeight.Bold else FontWeight.Medium,
            color = Color.White,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 10.5.sp),
        )
    }
}

/**
 * 首页推荐卡片：设计稿 16:9 封面 + 标题 + UP主/播放量，玻璃底 + Fresnel 焦点环。
 *
 * 设计稿 rec-card padding 10px→5dp、圆角 22px→11dp、封面圆角 14px→7dp；
 * rec-title 17px→8.5sp、rec-meta 13px→6.5sp。
 */
@Composable
private fun HomeRecCard(
    modifier: Modifier = Modifier,
    item: UgcItem,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    // 时长与“UP主 · 播放量”只在条目变化时格式化一次，避免每次重组都跑字符串拼接。
    val durationText = remember(item) { (item.duration * 1000L).formatHourMinSec() }
    val metaText =
        remember(item) {
            "${item.author} · ${item.play.takeIf { it != -1 }.toWanString()}播放"
        }
    Column(
        modifier =
            modifier
                .width(158.dp) // 设计稿 5 张横排：(960-88-4*10)/5 ≈ 166dp，留余量
                .aerialFocus(focused = focused, cornerRadius = 11.dp, scaleTarget = 1.05f)
                .glassSurface(cornerRadius = 11.dp, focused = focused)
                .onFocusChanged { focused = it.isFocused }
                .touchClickable(onClick = onClick, onLongClick = onLongClick)
                .onKeyEvent { event ->
                    if (event.type == KeyEventType.KeyUp && event.key == Key.DirectionCenter) {
                        onClick()
                        true
                    } else {
                        false
                    }
                }
                .padding(5.dp)
                .focusable(),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(7.dp))
                    .background(Color.White.copy(alpha = 0.06f)),
        ) {
            AsyncImage(
                model = item.cover,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f),
            )
            if (item.duration > 0) {
                Text(
                    text = durationText,
                    fontSize = 6.sp,
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 6.sp),
                    modifier =
                        Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 5.dp, bottom = 5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color.Black.copy(alpha = 0.55f))
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                )
            }
        }
        // 显式行高：TV 主题 bodyMedium/bodySmall 默认行高远大于字号，
        // 只 copy fontSize 会把卡片撑高导致第二行被 LazyRow 裁掉。
        Text(
            text = item.title,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White,
            lineHeight = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 8.5.sp, lineHeight = 11.sp),
            modifier = Modifier.padding(top = 5.dp),
        )
        Text(
            text = metaText,
            fontSize = 6.5.sp,
            color = Color.White.copy(alpha = 0.46f),
            lineHeight = 9.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 6.5.sp, lineHeight = 9.sp),
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}
