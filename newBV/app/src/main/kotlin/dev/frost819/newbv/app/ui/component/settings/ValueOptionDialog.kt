package dev.frost819.newbv.app.ui.component.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Text

/**
 * 档位数值选项弹窗。
 *
 * 用于弹幕/字幕等连续数值的"档位化"设置：以一组预设值替代无级滑杆，
 * 更适合遥控器方向键操作。样式与 [OptionDialog] 一致（深蓝紫玻璃 +
 * 22dp 圆角 + 品牌粉勾选）。
 *
 * @param options 预设值列表。
 * @param selected 当前值（不必精确命中某个预设值）。
 * @param onDismiss 关闭回调。
 * @param onSelect 选中回调。
 * @param getDisplayName 值 → 显示文本转换。
 * @param title 弹窗标题。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ValueOptionDialog(
    modifier: Modifier = Modifier,
    options: List<Float>,
    selected: Float,
    onDismiss: () -> Unit,
    onSelect: (Float) -> Unit,
    getDisplayName: (Float) -> String,
    title: String,
) {
    val windowInfo = LocalWindowInfo.current
    val density = LocalDensity.current
    val maxHeightDp =
        with(density) {
            (windowInfo.containerSize.height * 0.6f).toDp()
        }

    BasicAlertDialog(
        modifier = modifier.padding(vertical = 24.dp),
        onDismissRequest = onDismiss,
    ) {
        Surface(
            modifier =
                Modifier
                    .fillMaxWidth(0.9f)
                    .wrapContentHeight(),
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF141026).copy(alpha = 0.94f),
            tonalElevation = 0.dp,
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = title,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
                LazyColumn(
                    modifier =
                        Modifier
                            .wrapContentHeight()
                            .heightIn(max = maxHeightDp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(options.size) { index ->
                        val option = options[index]
                        SettingsMenuSelectItem(
                            text = getDisplayName(option),
                            selected = option == selected,
                            onClick = {
                                onSelect(option)
                                onDismiss()
                            },
                        )
                    }
                }
                Text(
                    text = "按返回键关闭 · 方向键选择 · 确认键生效",
                    color = Color.White.copy(alpha = 0.48f),
                    modifier = Modifier.padding(top = 14.dp).align(Alignment.CenterHorizontally),
                )
            }
        }
    }
}
