package dev.frost819.newbv.app.ui.screen.settings.content

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import dev.frost819.newbv.app.ui.component.settings.SettingListItem
import dev.frost819.newbv.app.ui.component.settings.SettingSectionHeader
import dev.frost819.newbv.app.ui.component.settings.SettingSwitchListItem
import dev.frost819.newbv.app.ui.component.settings.ValueOptionDialog
import dev.frost819.newbv.data.datastore.Prefs

// 弹幕/字幕默认值档位：与播放器菜单的调节范围保持一致，便于遥控器逐档选择。
private val DANMAKU_SCALE_OPTIONS = listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 1.75f, 2f, 2.5f, 3f, 4f)
private val DANMAKU_OPACITY_OPTIONS = listOf(0.3f, 0.4f, 0.5f, 0.6f, 0.7f, 0.8f, 0.9f, 1f)
private val DANMAKU_SPEED_OPTIONS = listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f, 3f)
private val DANMAKU_AREA_OPTIONS = listOf(0.25f, 0.5f, 0.75f, 1f)
private val DANMAKU_LINE_HEIGHT_OPTIONS = listOf(0.8f, 1f, 1.2f, 1.4f, 1.6f, 1.8f, 2f)
private val DANMAKU_FONT_WEIGHT_OPTIONS = listOf(400f, 700f, 900f)
private val DANMAKU_STROKE_WIDTH_OPTIONS = listOf(0f, 1.5f, 3f, 4.5f, 6f)
private val AI_LEVEL_OPTIONS = listOf(0f, 1f, 3f, 5f, 7f, 10f)
private val SUBTITLE_SIZE_OPTIONS = listOf(12f, 16f, 20f, 24f, 28f, 32f, 40f, 48f)
private val SUBTITLE_OPACITY_OPTIONS = listOf(0f, 0.2f, 0.4f, 0.6f, 0.8f, 1f)
private val SUBTITLE_PADDING_OPTIONS = listOf(0f, 6f, 12f, 18f, 24f, 36f, 48f)

private fun percent(value: Float) = "${Math.round(value * 100)}%"
private fun times(value: Float) = "${String.format("%.2f", value)}x"
private fun plain(value: Float) = "${value.toInt()}"
private fun lineHeightLabel(value: Float) = "${String.format("%.2f", value)}x"
private fun fontWeightLabel(weight: Int) =
    when {
        weight >= 800 -> "特粗"
        weight >= 600 -> "加粗"
        else -> "正常"
    }
private fun strokeLabel(width: Float) = if (width <= 0.01f) "无" else "${String.format("%.1f", width)}"

/**
 * 弹幕与字幕默认设置。
 *
 * 这些 Prefs 值在播放器菜单调节时也会写回，本页提供"不进播放器也能设置"的入口。
 * 只在进入设置页时读取一次，与其余设置子页的状态管理方式一致。
 */
@Composable
fun PlayerDefaultSetting(modifier: Modifier = Modifier) {
    var danmakuScale by remember { mutableFloatStateOf(Prefs.defaultDanmakuScale) }
    var danmakuOpacity by remember { mutableFloatStateOf(Prefs.defaultDanmakuOpacity) }
    var danmakuSpeed by remember { mutableFloatStateOf(Prefs.defaultDanmakuSpeedFactor) }
    var danmakuArea by remember { mutableFloatStateOf(Prefs.defaultDanmakuArea) }
    var danmakuLineHeight by remember { mutableFloatStateOf(Prefs.defaultDanmakuLineHeight) }
    var danmakuFontWeight by remember { mutableFloatStateOf(Prefs.defaultDanmakuFontWeight.toFloat()) }
    var danmakuStrokeWidth by remember { mutableFloatStateOf(Prefs.defaultDanmakuStrokeWidth) }
    var danmakuMask by remember { mutableStateOf(Prefs.defaultDanmakuMask) }
    var aiCloudLevel by remember { mutableFloatStateOf(Prefs.defaultDanmakuAiCloudLevel.toFloat()) }
    var subtitleFontSize by remember { mutableFloatStateOf(Prefs.defaultSubtitleFontSize.toFloat()) }
    var subtitleOpacity by remember { mutableFloatStateOf(Prefs.defaultSubtitleBackgroundOpacity) }
    var subtitlePadding by remember { mutableFloatStateOf(Prefs.defaultSubtitleBottomPadding.toFloat()) }

    var dialog by remember { mutableStateOf<DialogKey?>(null) }

    Column(modifier = modifier.fillMaxWidth()) {
        SettingSectionHeader("默认弹幕")
        SettingListItem(
            title = "弹幕大小",
            supportText = "当前：${percent(danmakuScale)}",
            onClick = { dialog = DialogKey.DanmakuScale },
        )
        SettingListItem(
            title = "弹幕透明度",
            supportText = "当前：${percent(danmakuOpacity)}",
            onClick = { dialog = DialogKey.DanmakuOpacity },
        )
        SettingListItem(
            title = "弹幕滚动速度",
            supportText = "当前：${times(danmakuSpeed)}",
            onClick = { dialog = DialogKey.DanmakuSpeed },
        )
        SettingListItem(
            title = "弹幕显示区域",
            supportText = "当前：${percent(danmakuArea)}",
            onClick = { dialog = DialogKey.DanmakuArea },
        )
        SettingListItem(
            title = "弹幕行高",
            supportText = "当前：${lineHeightLabel(danmakuLineHeight)}",
            onClick = { dialog = DialogKey.DanmakuLineHeight },
        )
        SettingListItem(
            title = "弹幕字重",
            supportText = "当前：${fontWeightLabel(danmakuFontWeight.toInt())}",
            onClick = { dialog = DialogKey.DanmakuFontWeight },
        )
        SettingListItem(
            title = "弹幕描边",
            supportText = "当前：${strokeLabel(danmakuStrokeWidth)}",
            onClick = { dialog = DialogKey.DanmakuStrokeWidth },
        )
        SettingSwitchListItem(
            title = "防遮挡蒙版",
            supportText = "弹幕经过画面主体时自动淡出",
            checked = danmakuMask,
            onCheckedChange = {
                danmakuMask = it
                Prefs.defaultDanmakuMask = it
            },
        )
        SettingListItem(
            title = "AI 云屏蔽等级",
            supportText = "当前：${aiLevelName(aiCloudLevel.toInt())}",
            onClick = { dialog = DialogKey.AiLevel },
        )

        SettingSectionHeader("默认字幕")
        SettingListItem(
            title = "字幕字号",
            supportText = "当前：${plain(subtitleFontSize)}",
            onClick = { dialog = DialogKey.SubtitleSize },
        )
        SettingListItem(
            title = "字幕背景透明度",
            supportText = "当前：${percent(subtitleOpacity)}",
            onClick = { dialog = DialogKey.SubtitleOpacity },
        )
        SettingListItem(
            title = "字幕底部边距",
            supportText = "当前：${plain(subtitlePadding)}",
            onClick = { dialog = DialogKey.SubtitlePadding },
        )
    }

    when (dialog) {
        DialogKey.DanmakuScale ->
            ValueOptionDialog(
                options = DANMAKU_SCALE_OPTIONS,
                selected = danmakuScale,
                onDismiss = { dialog = null },
                onSelect = { danmakuScale = it; Prefs.defaultDanmakuScale = it },
                getDisplayName = { percent(it) },
                title = "弹幕大小",
            )

        DialogKey.DanmakuOpacity ->
            ValueOptionDialog(
                options = DANMAKU_OPACITY_OPTIONS,
                selected = danmakuOpacity,
                onDismiss = { dialog = null },
                onSelect = { danmakuOpacity = it; Prefs.defaultDanmakuOpacity = it },
                getDisplayName = { percent(it) },
                title = "弹幕透明度",
            )

        DialogKey.DanmakuSpeed ->
            ValueOptionDialog(
                options = DANMAKU_SPEED_OPTIONS,
                selected = danmakuSpeed,
                onDismiss = { dialog = null },
                onSelect = { danmakuSpeed = it; Prefs.defaultDanmakuSpeedFactor = it },
                getDisplayName = { times(it) },
                title = "弹幕滚动速度",
            )

        DialogKey.DanmakuArea ->
            ValueOptionDialog(
                options = DANMAKU_AREA_OPTIONS,
                selected = danmakuArea,
                onDismiss = { dialog = null },
                onSelect = { danmakuArea = it; Prefs.defaultDanmakuArea = it },
                getDisplayName = { percent(it) },
                title = "弹幕显示区域",
            )

        DialogKey.AiLevel ->
            ValueOptionDialog(
                options = AI_LEVEL_OPTIONS,
                selected = aiCloudLevel,
                onDismiss = { dialog = null },
                onSelect = { aiCloudLevel = it; Prefs.defaultDanmakuAiCloudLevel = it.toInt() },
                getDisplayName = { aiLevelName(it.toInt()) },
                title = "AI 云屏蔽等级",
            )

        DialogKey.DanmakuLineHeight ->
            ValueOptionDialog(
                options = DANMAKU_LINE_HEIGHT_OPTIONS,
                selected = danmakuLineHeight,
                onDismiss = { dialog = null },
                onSelect = { danmakuLineHeight = it; Prefs.defaultDanmakuLineHeight = it },
                getDisplayName = { lineHeightLabel(it) },
                title = "弹幕行高",
            )

        DialogKey.DanmakuFontWeight ->
            ValueOptionDialog(
                options = DANMAKU_FONT_WEIGHT_OPTIONS,
                selected = danmakuFontWeight,
                onDismiss = { dialog = null },
                onSelect = { danmakuFontWeight = it; Prefs.defaultDanmakuFontWeight = it.toInt() },
                getDisplayName = { fontWeightLabel(it.toInt()) },
                title = "弹幕字重",
            )

        DialogKey.DanmakuStrokeWidth ->
            ValueOptionDialog(
                options = DANMAKU_STROKE_WIDTH_OPTIONS,
                selected = danmakuStrokeWidth,
                onDismiss = { dialog = null },
                onSelect = { danmakuStrokeWidth = it; Prefs.defaultDanmakuStrokeWidth = it },
                getDisplayName = { strokeLabel(it) },
                title = "弹幕描边",
            )

        DialogKey.SubtitleSize ->
            ValueOptionDialog(
                options = SUBTITLE_SIZE_OPTIONS,
                selected = subtitleFontSize,
                onDismiss = { dialog = null },
                onSelect = { subtitleFontSize = it; Prefs.defaultSubtitleFontSize = it.toInt() },
                getDisplayName = { plain(it) },
                title = "字幕字号",
            )

        DialogKey.SubtitleOpacity ->
            ValueOptionDialog(
                options = SUBTITLE_OPACITY_OPTIONS,
                selected = subtitleOpacity,
                onDismiss = { dialog = null },
                onSelect = { subtitleOpacity = it; Prefs.defaultSubtitleBackgroundOpacity = it },
                getDisplayName = { percent(it) },
                title = "字幕背景透明度",
            )

        DialogKey.SubtitlePadding ->
            ValueOptionDialog(
                options = SUBTITLE_PADDING_OPTIONS,
                selected = subtitlePadding,
                onDismiss = { dialog = null },
                onSelect = { subtitlePadding = it; Prefs.defaultSubtitleBottomPadding = it.toInt() },
                getDisplayName = { plain(it) },
                title = "字幕底部边距",
            )

        null -> Unit
    }
}

private fun aiLevelName(level: Int) =
    when (level) {
        0 -> "关闭"
        in 1..2 -> "弱"
        in 3..5 -> "中"
        in 6..8 -> "强"
        else -> "极强"
    }

private enum class DialogKey {
    DanmakuScale,
    DanmakuOpacity,
    DanmakuSpeed,
    DanmakuArea,
    DanmakuLineHeight,
    DanmakuFontWeight,
    DanmakuStrokeWidth,
    AiLevel,
    SubtitleSize,
    SubtitleOpacity,
    SubtitlePadding,
}
