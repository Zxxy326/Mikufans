package dev.frost819.newbv.app.ui.glass

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ListItemColors
import androidx.tv.material3.ListItemDefaults
import dev.frost819.newbv.data.datastore.FocusStyle

/**
 * 为组件套上 Liquid Glass 面板外观。
 *
 * Compose 的 [Modifier.blur] 只作用于组件自身内容，无法像 CSS backdrop-filter 那样透视后方，
 * 因此玻璃质感由三层叠加模拟：底层统一模糊海报、半透明底色、顶部内高光渐变。
 */
fun Modifier.glassSurface(
    cornerRadius: Dp = GlassTheme.CORNER_LARGE_DP.dp,
    focused: Boolean = false,
): Modifier =
    this
        .clip(RoundedCornerShape(cornerRadius))
        // 关键优化：底板 + 顶部内高光原本是两次 drawRect（两次全屏 alpha 混合）。
        // 按 alpha 合成公式把它们预先合成为一条渐变，只画一次：
        //   a_top = 0.42 + base × (1 − 0.42)，a_bottom = base
        // 效果完全等价，但每个玻璃面板少一次整块填充 —— 屏幕上有十几个面板，
        // 在 32 位弱 GPU 电视上这是实打实的填充率节省。
        .drawWithCache {
            // 聚焦时不再抬高底板透明度：卡片露出的 padding 会被洗成灰白带，
            // 看起来像盖了一层遮罩。焦点反馈由缩放 + 高光独立表达。
            val baseAlpha = 0.11f
            val topAlpha = 0.42f + baseAlpha * (1f - 0.42f)
            val brush =
                Brush.linearGradient(
                    colors =
                        listOf(
                            Color.White.copy(alpha = topAlpha),
                            Color.White.copy(alpha = baseAlpha),
                        ),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, size.height * 0.5f),
                )
            onDrawBehind { drawRect(brush = brush) }
        }
        .border(
            width = if (focused) 1.5.dp else 1.dp,
            color = if (focused) Color.White.copy(alpha = 0.42f) else GlassTheme.GlassBorder,
            shape = RoundedCornerShape(cornerRadius),
        )

/**
 * TV [androidx.tv.material3.ListItem] 的透明容器色。
 *
 * TV 组件默认的 focused/selected 容器色会画一条横贯列表项的深色/强调色遮罩，
 * 和玻璃氛围割裂。这里把所有容器色统一为透明，选中态交给 RadioButton/Switch
 * 等尾部控件表达，焦点反馈交给 [aerialFocus] 的缩放与高光。
 */
@Composable
fun glassListItemColors(): ListItemColors =
    ListItemDefaults.colors(
        containerColor = Color.Transparent,
        contentColor = Color(0xFFF6F4F8),
        focusedContainerColor = Color.Transparent,
        focusedContentColor = Color.White,
        pressedContainerColor = Color.Transparent,
        pressedContentColor = Color.White,
        selectedContainerColor = Color.Transparent,
        selectedContentColor = Color(0xFFF6F4F8),
        disabledContainerColor = Color.Transparent,
        disabledContentColor = Color.White.copy(alpha = 0.4f),
        focusedSelectedContainerColor = Color.Transparent,
        focusedSelectedContentColor = Color.White,
        pressedSelectedContainerColor = Color.Transparent,
        pressedSelectedContentColor = Color.White,
    )

/**
 * 全站统一的焦点反馈，替代原来散落各处的粉色框 / 白色框 / 缩放放大。
 *
 * 设计原则：**焦点表达只有「主题色描边」一种**，两种模式都用品牌粉
 * [GlassTheme.FocusPink]，区别只在粗细：
 * - [FocusStyle.Standard]：3dp 主题粉框；
 * - [FocusStyle.HighContrast]：5dp 主题粉框 + 外圈淡黑衬底，亮封面下也清晰。
 *
 * 取消放大：不再做 scale 动画，焦点元素尺寸恒定，避免密集网格里边缘卡片
 * 溢出视口、被相邻卡片裁切。也不再画覆盖内容的白色高光矩形——那只会在
 * 不同组件上造成「有的有框有的没框」的错觉，统一交给描边表达。
 *
 * 该函数是 composable，直接读取 [LocalFocusStyle]；设置页切换后无需重启即生效。
 */
@Composable
fun Modifier.aerialFocus(
    focused: Boolean,
    cornerRadius: Dp,
    /** 兼容旧调用点：缩放已全局取消，此参数保留但不再生效。 */
    scaleTarget: Float = 1.06f,
    /** 兼容旧调用点：高光已移除，此参数保留但不再生效。 */
    showSheen: Boolean = true,
): Modifier {
    val ringColor = focusRingColor()
    val ringWidth = focusRingWidth()
    val contrast = focusRingContrast()
    val ring by animateFloatAsState(
        targetValue = if (focused) 1f else 0f,
        animationSpec = tween(180),
        label = "aerial-focus-ring",
    )

    return this
        // 不再用 zIndex 抬升焦点项：描边已改为画在组件内侧，永远不会越界压到邻居，
        // 因此不需要绘制顺序参与。反过来，zIndex 变化会让【父容器】重排绘制顺序、
        // 重新录制整层绘制命令 —— 父层往往是整屏容器，等于每次按键都把整屏重录一遍。
        // 实测这是"每按一次方向键就顿一下"的可疑来源，去掉后焦点移动只影响自身。
        .drawWithCache {
            // 几何量只在尺寸/圆角/宽度变化时换算一次。
            val radiusPx = cornerRadius.toPx()
            val widthPx = ringWidth.toPx()
            val haloWidthPx = FocusRing.ContrastHaloWidth.toPx()
            // 关键：描边必须画在组件【内侧】。
            // 绝大多数调用点的 modifier 链是 clip() → glassSurface()(内部又 clip) → aerialFocus()，
            // 之前把框画在边界外缘（负 topLeft），会被前置的两层 clip 裁掉——
            // 这正是「热门 TOP3 / 排行榜领奖台和榜单行没有焦点框」的根因。
            // 改为内侧居中描边后，框完整落在 clip 区域内，任何调用点都能看到。
            val half = widthPx / 2
            onDrawWithContent {
                drawContent()

                if (ring > 0.01f) {
                    // 高对比度：主粉框外侧再衬一圈淡黑，保证亮色封面上边界分明。
                    // 同样内移，避免被 clip 裁掉。
                    if (contrast) {
                        val haloInset = half + haloWidthPx / 2
                        drawRoundRect(
                            color = Color.Black.copy(alpha = 0.42f * ring),
                            topLeft = Offset(haloInset, haloInset),
                            size =
                                Size(
                                    size.width - 2 * haloInset,
                                    size.height - 2 * haloInset,
                                ),
                            cornerRadius = CornerRadius((radiusPx - haloInset).coerceAtLeast(0f)),
                            style = Stroke(width = haloWidthPx),
                        )
                    }
                    // 主题色主框：内侧居中描边，完整可见。
                    drawRoundRect(
                        color = ringColor.copy(alpha = ring),
                        topLeft = Offset(half, half),
                        size = Size(size.width - widthPx, size.height - widthPx),
                        cornerRadius = CornerRadius((radiusPx - half).coerceAtLeast(0f)),
                        style = Stroke(width = widthPx),
                    )
                }
            }
        }
}
