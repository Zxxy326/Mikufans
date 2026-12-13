package dev.frost819.newbv.app.ui.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import dev.frost819.newbv.core.focus.touchClickable

/**
 * 玻璃版式的共享原语。
 *
 * 尺寸严格按设计稿 1920×1080 换算（1px = 0.5dp）：
 * - page-head 标题 44px → 22sp，副标题 17px → 8.5sp，下边距 22px → 11dp
 * - chip 内边距 9×22px → 4.5×11dp，圆角 20px → 10dp，字号 16px → 8sp
 * - 分区标题 20px → 10sp
 *
 * 焦点统一走 [aerialFocus]（Aerial TV 标准样式），不在此处画外框。
 */

private val Ink2 = Color.White.copy(alpha = 0.72f)
private val Ink3 = Color.White.copy(alpha = 0.46f)
// 默认强调色统一为品牌粉玻璃，不再使用先前偏青的强调色。
private val Cyan = GlassTheme.FocusPink

/** 页面标题：大标题 + 副标题，设计稿 .page-head。 */
@Composable
fun GlassPageHead(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(bottom = 11.dp)) {
        Text(
            text = title,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )
        Text(
            text = subtitle,
            fontSize = 8.5.sp,
            color = Ink3,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

/** 分区标题：中文 + 英文小字，设计稿 .chase-section-title / .card-head。 */
@Composable
fun GlassSectionTitle(
    title: String,
    en: String? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.padding(bottom = 8.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        Text(
            text = title,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
        )
        if (en != null) {
            Text(
                text = "  $en",
                fontSize = 5.5.sp,
                color = GlassTheme.FocusPink,
                modifier = Modifier.padding(bottom = 1.dp),
            )
        }
    }
}

/**
 * 玻璃筛选胶囊（排行分区 / 直播分区 / 搜索分类通用）。
 * 选中态用青色（排行）或粉色（直播），由 [accent] 指定。
 */
@Composable
fun GlassChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = Cyan,
    /** 焦点在本行最上层时按上键，把焦点交回顶栏当前栏目；不传则走系统默认遍历。 */
    onFocusUp: (() -> Unit)? = null,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(10.dp)
    Text(
        text = text,
        fontSize = 8.sp,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        color = if (selected) Color.White else Ink2,
        modifier =
            modifier
                .clip(shape)
                .background(
                    when {
                        focused -> accent.copy(alpha = 0.48f)
                        selected -> accent.copy(alpha = 0.32f)
                        else -> GlassTheme.GlassBackground
                    },
                )
                // 之前焦点只靠 scale 1.04 表达，几乎看不出来；给一圈明确的粉色描边
                .border(
                    width = if (focused) 1.5.dp else 0.5.dp,
                    color =
                        when {
                            focused -> GlassTheme.FocusPink
                            selected -> accent.copy(alpha = 0.65f)
                            else -> GlassTheme.GlassBorder
                        },
                    shape = shape,
                )
                .aerialFocus(
                    focused,
                    cornerRadius = 10.dp,
                    scaleTarget = 1.04f,
                    showSheen = false,
                )
                .onFocusChanged { focused = it.isFocused }
                // 分区行是内容区焦点的"天花板"：从这里按上键直接回顶栏当前栏目，
                // 避免系统几何遍历落到第一项（首页）。
                .then(
                    if (onFocusUp != null) {
                        Modifier.onKeyEvent { event ->
                            if (event.type == KeyEventType.KeyUp && event.key == Key.DirectionUp) {
                                onFocusUp()
                                true
                            } else {
                                false
                            }
                        }
                    } else {
                        Modifier
                    },
                )
                .focusable()
                .touchClickable(onClick = onClick)
                .padding(horizontal = 11.dp, vertical = 4.5.dp),
    )
}

/** 胶囊行：统一 gap 5dp，设计稿 .rank-tabs / .live-filter。 */
@Composable
fun GlassChipRow(
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = Cyan,
    onFocusUp: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        items.forEachIndexed { index, text ->
            GlassChip(
                text = text,
                selected = index == selectedIndex,
                onClick = { onSelect(index) },
                accent = accent,
                onFocusUp = onFocusUp,
            )
        }
    }
}
