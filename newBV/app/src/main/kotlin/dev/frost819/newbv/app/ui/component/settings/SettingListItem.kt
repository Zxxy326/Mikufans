package dev.frost819.newbv.app.ui.component.settings

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Icon
import androidx.tv.material3.ListItem
import androidx.tv.material3.Text
import dev.frost819.newbv.app.ui.glass.GlassTheme
import dev.frost819.newbv.app.ui.glass.aerialFocus
import dev.frost819.newbv.app.ui.glass.glassListItemColors
import dev.frost819.newbv.app.ui.hugeicons.HugeIcons

/**
 * 设置列表项。
 *
 * 显示标题 + 当前值/说明，点击触发回调。
 * 以 "当前：" 开头的副文本会自动拆成独立的值行，去掉前缀后在三米外更容易扫读。
 * 获焦时用标题变粉 + Aerial 缩放表达状态，不画横贯列表的遮罩。
 *
 * @param title 标题。
 * @param supportText 副文本（当前值描述或说明文字）。
 * @param onClick 点击回调。
 * @param trailingContent 尾部内容（如开关），可选；不传时显示右箭头。
 */
@Composable
fun SettingListItem(
    modifier: Modifier = Modifier,
    title: String,
    supportText: String,
    onClick: () -> Unit,
    trailingContent: @Composable (() -> Unit)? = null,
) {
    var hasFocus by remember { mutableStateOf(false) }
    val isCurrentValue = supportText.startsWith("当前：")
    val supportingText = if (isCurrentValue) supportText.removePrefix("当前：") else supportText
    val accent = if (hasFocus) GlassTheme.FocusPink else Color(0xFFF6F4F8)

    ListItem(
        modifier =
            modifier
                .aerialFocus(
                    focused = hasFocus,
                    cornerRadius = 12.dp,
                    scaleTarget = 1.02f,
                    showSheen = false,
                )
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, GlassTheme.GlassBorder.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp)
                .onFocusChanged { hasFocus = it.hasFocus }
                .clickable(onClick = onClick),
        headlineContent = {
            Text(text = title, fontSize = 15.sp, color = accent)
        },
        supportingContent = {
            Text(text = supportingText, fontSize = 12.sp, color = Color.White.copy(alpha = 0.62f))
        },
        trailingContent =
            trailingContent
                ?: {
                    Icon(
                        imageVector = HugeIcons.HugeArrowForwardIos,
                        contentDescription = null,
                        tint = if (hasFocus) GlassTheme.FocusPink else Color.White.copy(alpha = 0.62f),
                    )
                },
        onClick = onClick,
        // 不画 TV 的 selected 长条遮罩；焦点反馈交给标题颜色与 aerialFocus。
        selected = false,
        colors = glassListItemColors(),
    )
}

/** 设置分组标题：弱色小字 + 字距，用来把长列表切成可扫读的段落。 */
@Composable
fun SettingSectionHeader(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        modifier = modifier.padding(start = 4.dp, top = 8.dp, bottom = 2.dp),
        fontSize = 12.sp,
        color = Color.White.copy(alpha = 0.58f),
    )
}
