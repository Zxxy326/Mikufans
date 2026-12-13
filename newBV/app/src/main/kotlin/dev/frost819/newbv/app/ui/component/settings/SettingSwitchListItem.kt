package dev.frost819.newbv.app.ui.component.settings

import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.ListItem
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Switch
import androidx.tv.material3.Text
import dev.frost819.newbv.app.ui.glass.GlassTheme
import dev.frost819.newbv.app.ui.glass.aerialFocus
import dev.frost819.newbv.app.ui.glass.glassListItemColors
import dev.frost819.newbv.app.ui.glass.glassSwitchColors
import dev.frost819.newbv.core.focus.touchClickable

/**
 * 带开关的设置列表项。
 *
 * 点击整行切换开关状态。Switch 本身不可聚焦（避免与行抢焦点）。
 *
 * @param title 标题。
 * @param supportText 副文本。
 * @param checked 当前开关状态。
 * @param onCheckedChange 开关变化回调。
 */
@Composable
fun SettingSwitchListItem(
    modifier: Modifier = Modifier,
    title: String,
    supportText: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    var hasFocus by remember { mutableStateOf(false) }
    var switchChecked by remember(checked) { mutableStateOf(checked) }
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
                .touchClickable(onClick = {
                    switchChecked = !switchChecked
                    onCheckedChange(switchChecked)
                }),
        headlineContent = { Text(text = title, fontSize = 15.sp, color = accent) },
        supportingContent = {
            Text(text = supportingText, fontSize = 12.sp, color = Color.White.copy(alpha = 0.62f))
        },
        trailingContent = {
            Box(
                modifier =
                    Modifier
                        .border(2.dp, GlassTheme.FocusPink.copy(alpha = 0.55f), CircleShape),
            ) {
                Switch(
                    modifier =
                        Modifier
                            .focusable(false)
                            .padding(2.dp),
                    checked = switchChecked,
                    onCheckedChange = null,
                    colors = glassSwitchColors(),
                )
            }
        },
        onClick = {
            switchChecked = !switchChecked
            onCheckedChange(switchChecked)
        },
        selected = false,
        colors = glassListItemColors(),
    )
}
