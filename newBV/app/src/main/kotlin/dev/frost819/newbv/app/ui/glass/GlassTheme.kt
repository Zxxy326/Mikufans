package dev.frost819.newbv.app.ui.glass

import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Border
import androidx.tv.material3.SwitchColors
import androidx.tv.material3.SwitchDefaults
import dev.frost819.newbv.data.datastore.FocusStyle

/**
 * 当前焦点样式，由 [dev.frost819.newbv.app.ui.navigation.AppNavHost] 在最外层提供一次。
 *
 * [aerialFocus] 有 20+ 个调用点（卡片/导航/列表项），若各自 `collectAsState` 订阅
 * DataStore，每个可见项都是一个独立协程 + 一条 Flow 链路。改为从 CompositionLocal
 * 读取，全进程只有一个订阅者，设置变更时由顶层统一下发。
 */
val LocalFocusStyle = compositionLocalOf { FocusStyle.Standard }

/**
 * 全站焦点框的统一 token。
 *
 * 焦点样式偏好只有这一个开关：[LocalFocusStyle]。两种模式都使用主题色
 * （品牌粉 [GlassTheme.FocusPink]），区别只在描边粗细：
 * - [FocusStyle.Standard]：3dp 主题粉框；
 * - [FocusStyle.HighContrast]：5dp 主题粉框 + 贴边的淡黑描边做衬底，
 *   亮色封面上也能看清。
 *
 * 任何焦点表达（Glass 卡片的 [aerialFocus]、TV 原生组件的 focusedBorder、
 * 自绘描边）都应读取这里的 [focusRingWidth] / [focusRingColor]，
 * 从而保证「标准模式全标准、高对比度全高对比度」，切换设置一处生效、处处响应。
 */
object FocusRing {
    /** 标准模式描边宽度。 */
    val StandardWidth: Dp = 3.dp

    /** 高对比度描边宽度：更粗，远距离观看更醒目。 */
    val HighContrastWidth: Dp = 5.dp

    /** 高对比度额外衬底宽度。 */
    val ContrastHaloWidth: Dp = 2.dp
}

/** 当前焦点框颜色：统一为主题色品牌粉。 */
@Composable
@ReadOnlyComposable
fun focusRingColor(): Color = GlassTheme.FocusPink

/** 当前焦点框描边宽度：由 [LocalFocusStyle] 单一开关决定。 */
@Composable
@ReadOnlyComposable
fun focusRingWidth(): Dp =
    when (LocalFocusStyle.current) {
        FocusStyle.Standard -> FocusRing.StandardWidth
        FocusStyle.HighContrast -> FocusRing.HighContrastWidth
    }

/** 是否绘制高对比度衬底。 */
@Composable
@ReadOnlyComposable
fun focusRingContrast(): Boolean = LocalFocusStyle.current == FocusStyle.HighContrast

/**
 * TV 原生组件（Card / ClickableSurface）统一焦点边框。
 *
 * 13 处 `focusedBorder = Border(BorderStroke(...))` 全部改读这里，
 * 于是「标准/高对比度」开关对它们也真正生效 —— 这是原先写死颜色做不到的。
 *
 * TV 的 [Border] 只支持单层描边，因此高对比度的暗衬只在 [aerialFocus]
 * 中绘制；原生组件以更粗的 5dp 粉框表达同一语义。
 */
@Composable
@ReadOnlyComposable
fun focusRingBorder(shape: Shape): Border =
    Border(
        border = BorderStroke(width = focusRingWidth(), color = focusRingColor()),
        shape = shape,
    )

/**
 * 全站开关（Switch）统一配色：开启态用主题色品牌粉滑块，关闭态用中性灰。
 *
 * 之前三处开关各写各的 —— 设置页用 `colorScheme.primary`（深主题下偏蓝紫），
 * 另外两处用 TV 默认绿，和粉色焦点框同屏时明显不是一套语言。
 * 集中到此处后，开关颜色与焦点框共用 [GlassTheme.FocusPink] 一个来源。
 */
@Composable
fun glassSwitchColors(): SwitchColors =
    SwitchDefaults.colors(
        checkedThumbColor = Color.White,
        checkedTrackColor = GlassTheme.FocusPink,
        uncheckedThumbColor = Color.White.copy(alpha = 0.72f),
        uncheckedTrackColor = Color.White.copy(alpha = 0.20f),
    )

/**
 * Liquid Glass 视觉系统的色板与尺寸常量。
 *
 * 与设计稿 `home-liquid-glass.html` 保持一致：冷蓝紫为底，粉色为焦点强调色。
 * 集中在此 object 是为了避免颜色硬编码散落在各 Composable 中（AGENTS.md 3.1 规范）。
 */
object GlassTheme {
    /** 玻璃面板的半透明白底，用于模拟 frosted glass 的主体。 */
    val GlassBackground = Color.White.copy(alpha = 0.11f)

    /** 焦点态玻璃面板的加强底色。 */
    val GlassBackgroundStrong = Color.White.copy(alpha = 0.17f)

    /** 玻璃边框：常规态。 */
    val GlassBorder = Color.White.copy(alpha = 0.26f)

    /** 玻璃边框：焦点态。 */
    val GlassBorderFocused = Color.White.copy(alpha = 0.42f)

    /** 玻璃顶部的内高光（模拟光线从上方入射）。 */
    val GlassHighlight = Color.White.copy(alpha = 0.42f)

    /** 品牌粉，用作焦点 Fresnel 环与强调色。 */
    val FocusPink = Color(0xFFFB7299)

    /** 焦点环外发光（半透明粉）。 */
    val FocusGlow = Color(0xFFFB7299).copy(alpha = 0.45f)

    /** 焦点环扩散（更淡的粉）。 */
    val FocusSpread = Color(0xFFFB7299).copy(alpha = 0.18f)

    /** 玻璃面板圆角尺寸。 */
    const val CORNER_LARGE_DP = 22

    /** 导航 pill 圆角（胶囊形）。 */
    const val CORNER_PILL_DP = 30
}
