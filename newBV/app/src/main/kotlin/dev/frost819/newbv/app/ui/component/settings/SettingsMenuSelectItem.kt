package dev.frost819.newbv.app.ui.component.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.tv.material3.Icon
import androidx.tv.material3.ListItem
import androidx.tv.material3.Text
import dev.frost819.newbv.app.ui.glass.GlassTheme
import dev.frost819.newbv.app.ui.glass.aerialFocus
import dev.frost819.newbv.app.ui.glass.glassListItemColors
import dev.frost819.newbv.app.ui.hugeicons.HugeIcons
import dev.frost819.newbv.core.focus.touchClickable

/**
 * 选项弹窗中的单选项。
 *
 * 选中项用品牌粉勾选 + 淡粉 pill，点击选中。勾选图标不可聚焦。
 *
 * @param text 选项文本。
 * @param selected 是否选中。
 * @param onClick 点击回调。
 */
@Composable
fun SettingsMenuSelectItem(
    modifier: Modifier = Modifier,
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    var hasFocus by remember { mutableStateOf(false) }
    val accent = if (selected || hasFocus) GlassTheme.FocusPink else Color.White.copy(alpha = 0.82f)

    ListItem(
        modifier =
            modifier
                .clip(RoundedCornerShape(14.dp))
                .background(if (selected) GlassTheme.FocusPink.copy(alpha = 0.10f) else Color.Transparent)
                .border(
                    width = 1.dp,
                    color = if (selected) GlassTheme.FocusPink.copy(alpha = 0.45f) else Color.Transparent,
                    shape = RoundedCornerShape(14.dp),
                )
                .padding(horizontal = 8.dp)
                .aerialFocus(
                    focused = hasFocus,
                    cornerRadius = 14.dp,
                    scaleTarget = 1.02f,
                    showSheen = false,
                )
                .onFocusChanged { hasFocus = it.hasFocus }
                .touchClickable(onClick = onClick),
        headlineContent = { Text(text = text, color = accent) },
        trailingContent =
            if (selected) {
                {
                    Icon(
                        imageVector = HugeIcons.HugeCheck,
                        contentDescription = "已选中",
                        tint = GlassTheme.FocusPink,
                    )
                }
            } else {
                null
            },
        onClick = onClick,
        selected = false,
        colors = glassListItemColors(),
    )
}
