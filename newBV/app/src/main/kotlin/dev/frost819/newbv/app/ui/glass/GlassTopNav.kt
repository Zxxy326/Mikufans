package dev.frost819.newbv.app.ui.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import dev.frost819.newbv.core.log.Loggers
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.material3.Icon
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import dev.frost819.newbv.app.data.weather.WeatherKind
import dev.frost819.newbv.app.data.weather.WeatherState
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import dev.frost819.newbv.app.ui.hugeicons.HugeIcons

/** 焦点追踪日志：与 MainScreen 共用 tag=FOCUS_TRACE。 */
private val topNavLog = Loggers.get("FOCUS_TRACE")

/**
 * Liquid Glass 主导航条（像素级对齐设计稿 home-liquid-glass.html）。
 *
 * 设计稿 1920x1080 舞台，电视 density=2（320dpi），故设计稿 1px = 0.5dp。
 * 三列布局：左侧头像+昵称、中间 8 栏目玻璃 pill、右侧时间天气。
 * 仅中间 pill 使用玻璃材质，左右信息直接压在海报上（配文字阴影保证可读）。
 *
 * @param items 栏目列表，顺序即显示顺序。
 * @param selected 当前选中的栏目。
 * @param avatarUrl 用户头像 URL，空串时显示占位圆。
 * @param nickname 用户昵称，空串表示未登录。
 * @param isLoggedIn 是否已登录，决定是否展示等级/硬核会员。
 * @param userLevel 当前用户等级，来自 `/x/space/myinfo`。
 * @param isSeniorMember 是否硬核会员，来自 `/x/space/myinfo`。
 * @param weatherState 实时天气状态；读数为空时不显示天气。
 * @param onSelected 栏目被选中（焦点进入）时回调。
 * @param onClick 栏目被点击（按确认键）时回调。
 * @param focusRequester 首个栏目项的焦点请求器，供外部（如启动）把焦点引回导航条。
 * @param selectedFocusRequester 当前栏目项的焦点请求器；内容区按上键/返回键时
 *   焦点会先落到导航条上几何最近的一项（通常是首页），这里再把它导向当前栏目。
 * @param onFocusDown 焦点在导航条内按下键时回调，供首页把焦点导向 Hero 的「立即播放」；
 *   返回 true 表示已接管、不再走 Compose 默认几何焦点。
 */
@Composable
fun GlassTopNav(
    items: List<GlassNavItem>,
    selected: GlassNavItem,
    avatarUrl: String,
    nickname: String,
    isLoggedIn: Boolean,
    userLevel: Int,
    isSeniorMember: Boolean,
    weatherState: WeatherState,
    onSelected: (GlassNavItem) -> Unit,
    onClick: (GlassNavItem) -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester = remember { FocusRequester() },
    selectedFocusRequester: FocusRequester = remember { FocusRequester() },
    onFocusDown: (() -> Boolean)? = null,
) {
    // 焦点与选区解耦：焦点从内容区回到导航条时只聚焦、不切页；
    // 只有焦点在导航条内部左右移动时才切换栏目。
    var navRowFocused by remember { mutableStateOf(false) }
    var lastFocusedNavItem by remember { mutableStateOf<GlassNavItem?>(null) }
    var redirectToSelected by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        // 用 snapshotFlow 读 navRowFocused，而不是把它当作 LaunchedEffect 的 key：
        // 作为 key 时这个 composable 自己会读该状态，进出导航条都要重组整条顶栏
        // （7 个栏目 + 天气 + 搜索）。这里只需要"失焦时清状态"这一个副作用。
        snapshotFlow { navRowFocused }.collect { rowFocused ->
            if (!rowFocused) {
                lastFocusedNavItem = null
                redirectToSelected = false
            }
        }
    }
    // 从内容区上键回来时，Compose 的几何焦点遍历会落到最近的导航项（通常是首页）。
    // 这里把焦点重新导向"当前栏目项"，使焦点上移的终点始终是当前类目标题。
    // FOCUS_TRACE: 顶栏重定向强制抢焦点（内容区上键回来落到非当前栏目时）
    LaunchedEffect(redirectToSelected) {
        if (redirectToSelected) {
            topNavLog.info { "[FOCUS] TopNav.redirectToSelected=true -> selectedFocusRequester.requestFocus()" }
            runCatching { selectedFocusRequester.requestFocus() }
            redirectToSelected = false
        }
    }

    // 文字阴影：左右信息裸压海报，靠阴影保证任意封面下可读。
    val shadow = Shadow(color = Color.Black, blurRadius = 3f)
    val clockText by rememberClockText()
    // 顶栏天气只显示「状态图标 + 温度」，不再显示定位地名。
    val weather = weatherState.now
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .height(40.dp)
                .padding(horizontal = 32.dp), // 设计稿 left/right 64px
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 左右两列各占等宽弹性空间，中间 pill 按内容宽度居中，避免被拉长。
        // 左列：头像 27dp + 昵称（设计稿头像 54px）。
        Box(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.align(Alignment.CenterStart),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start,
            ) {
                Avatar(avatarUrl = avatarUrl)
                Column(modifier = Modifier.padding(start = 7.dp)) {
                    Text(
                        text = nickname.ifBlank { "未登录" },
                        style =
                            TextStyle(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                shadow = shadow,
                            ),
                    )
                    // 等级与硬核会员都取自登录账号；未登录时不再显示假数据。
                    val levelText =
                        when {
                            !isLoggedIn -> "登录后可同步个人资料"
                            userLevel > 0 ->
                                buildString {
                                    append("Lv$userLevel")
                                    if (isSeniorMember) append(" · 硬核会员")
                                }
                            else -> "资料同步中"
                        }
                    Text(
                        text = levelText,
                        style =
                            TextStyle(
                                fontSize = 7.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.7f),
                                shadow = shadow,
                            ),
                    )
                }
            }
        }

        // 中列：8 栏目玻璃 pill，宽度由内容决定（设计稿 padding 9x14px、gap 5px、圆角 30px）。
        Row(
            modifier =
                Modifier
                    // 用 hasFocus：isFocused 只对 Row 自身为真，子项聚焦时它是 false。
                    .onFocusChanged { navRowFocused = it.hasFocus }
                    .wrapContentWidth()
                    .clip(RoundedCornerShape(15.dp))
                    .background(GlassTheme.GlassBackground)
                    .border(0.5.dp, GlassTheme.GlassBorder, RoundedCornerShape(15.dp))
                    .padding(horizontal = 7.dp, vertical = 4.5.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { index, item ->
                NavTab(
                    item = item,
                    active = item == selected,
                    modifier =
                        Modifier
                            .then(if (index == 0) Modifier.focusRequester(focusRequester) else Modifier)
                            // 当前栏目为首页时会同时挂两个 requester，Compose 允许同一节点关联多个。
                            .then(if (item == selected) Modifier.focusRequester(selectedFocusRequester) else Modifier),
                    onFocus = {
                        // 上一次焦点也在导航条内部 => 左右移动，切页；
                        // 焦点来自内容区 => 不切页，并导向当前栏目项。
                        topNavLog.info { "[FOCUS] NavTab.onFocus item=$item, lastFocusedNavItem=$lastFocusedNavItem, selected=$selected" }
                        if (lastFocusedNavItem != null) {
                            topNavLog.info { "[FOCUS]   -> 左右移动分支: onSelected($item)" }
                            onSelected(item)
                            lastFocusedNavItem = item
                        } else {
                            topNavLog.info { "[FOCUS]   -> 来自内容区分支: redirectToSelected=${item != selected}" }
                            lastFocusedNavItem = selected
                            redirectToSelected = item != selected
                        }
                    },
                    onFocusDown = onFocusDown,
                    onClick = { onClick(item) },
                )
            }
        }

        // 右列：小时钟 + 实时天气，裸压海报配文字阴影。
        // 字重对齐 aerial-tv：时间与天气都是 W600（SemiBold），时间用放大字距的文本字形。
        Box(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End,
            ) {
                Text(
                    text = clockText,
                    style =
                        TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.05.em,
                            color = Color.White.copy(alpha = 0.92f),
                            shadow = shadow,
                        ),
                )
                if (weather != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = weatherIcon(weather.kind, weather.day),
                        contentDescription = weather.kind.label,
                        tint = Color.White.copy(alpha = 0.92f),
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "${weather.celsius}°",
                        style =
                            TextStyle(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.92f),
                                shadow = shadow,
                            ),
                    )
                }
            }
        }
    }
}

/** 单个栏目项：设计稿 padding 10x22px→5x11dp、字号 19px→9.5sp、圆角 22px→11dp。 */
@Composable
private fun NavTab(
    item: GlassNavItem,
    active: Boolean,
    modifier: Modifier = Modifier,
    onFocus: () -> Unit,
    onFocusDown: (() -> Boolean)? = null,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val background =
        when {
            focused -> GlassTheme.GlassBackgroundStrong
            active -> GlassTheme.GlassBackground
            else -> Color.Transparent
        }
    Box(
        modifier =
            modifier
                .padding(horizontal = 1.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(background)
                .borderIfFocused(focused)
                .onFocusChanged {
                    focused = it.isFocused
                    if (it.isFocused) onFocus()
                }
                .onKeyEvent { event ->
                    // D-Pad 方向键在 KeyDown 阶段就触发焦点移动，等到 KeyUp 焦点已离开导航条，
                    // 因此必须在 KeyDown 拦截并消费，才能把落点改到首页的「立即播放」。
                    if (event.type == KeyEventType.KeyDown && event.key == Key.DirectionDown) {
                        topNavLog.info { "[FOCUS] NavTab($item).onKeyEvent DirectionDown -> 交给 onFocusDown" }
                        onFocusDown?.invoke() == true
                    } else {
                        false
                    }
                }
                .clickable(onClick = onClick)
                .padding(horizontal = 11.dp, vertical = 5.dp)
                .focusable(),
        contentAlignment = Alignment.Center,
    ) {
        if (item == GlassNavItem.Search) {
            // 搜索用放大镜图标代替文字，和其它栏目保持同一焦点/玻璃行为。
            Icon(
                imageVector = HugeIcons.HugeSearch,
                contentDescription = "搜索",
                tint = Color.White,
                modifier = Modifier.size(11.dp),
            )
        } else {
            Text(
                text = item.displayName,
                style =
                    TextStyle(
                        fontSize = 9.5.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = Color.White,
                        shadow = Shadow(color = Color.Black, blurRadius = 2f),
                    ),
            )
        }
    }
}

/** 焦点反馈：Aerial 标准缩放高光，或设置中的高对比度外框。 */
@Composable
private fun Modifier.borderIfFocused(focused: Boolean): Modifier =
    this.aerialFocus(focused = focused, cornerRadius = 11.dp, scaleTarget = 1.08f)

/** 用户头像：有 URL 时加载网络图，否则显示品牌色圆形占位（设计稿 54px→27dp）。 */
@Composable
private fun Avatar(avatarUrl: String) {
    Box(
        modifier =
            Modifier
                .size(27.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center,
    ) {
        if (avatarUrl.isNotBlank()) {
            AsyncImage(
                model = avatarUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(27.dp),
            )
        }
    }
}

/** 天气状态 → Hugeicons 图标；晴/多云按昼夜选用太阳或月亮版本。 */
private fun weatherIcon(kind: WeatherKind, day: Boolean): ImageVector =
    when (kind) {
        WeatherKind.Clear -> if (day) HugeIcons.HugeWeatherClearDay else HugeIcons.HugeWeatherClearNight
        WeatherKind.PartlyCloudy ->
            if (day) HugeIcons.HugeWeatherPartlyCloudyDay else HugeIcons.HugeWeatherPartlyCloudyNight
        WeatherKind.Cloudy -> HugeIcons.HugeWeatherCloudy
        WeatherKind.Fog -> HugeIcons.HugeWeatherFog
        WeatherKind.Rain -> HugeIcons.HugeWeatherRain
        WeatherKind.Snow -> HugeIcons.HugeWeatherSnow
        WeatherKind.Thunder -> HugeIcons.HugeWeatherThunder
    }

/**
 * 时钟文本，按分钟跳字；对齐到整分钟后 0.5 秒再刷新，
 * 避免重组时取到系统当前时间停留在旧分钟（aerial-tv rememberNow 同款思路）。
 */
@Composable
private fun rememberClockText(): State<String> =
    produceState(initialValue = formatClock(System.currentTimeMillis())) {
        while (true) {
            val now = System.currentTimeMillis()
            value = formatClock(now)
            delay(60_000L - now % 60_000L + 500L)
        }
    }

private fun formatClock(timestampMs: Long): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestampMs))
