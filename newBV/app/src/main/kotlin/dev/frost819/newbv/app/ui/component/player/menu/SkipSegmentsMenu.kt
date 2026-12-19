package dev.frost819.newbv.app.ui.component.player.menu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Text
import dev.frost819.newbv.app.data.sponsorblock.SkipMark
import dev.frost819.newbv.app.ui.component.player.ifElse
import dev.frost819.newbv.app.ui.component.player.menu.component.MenuListItem
import dev.frost819.newbv.app.viewmodel.player.MenuFocusState

/**
 * 播放器「空降片段」面板。
 *
 * 列出当前视频已加载的全部空降片段（类别 + 起止时间 + 生效策略），
 * 按确认键跳到片段起点观看。
 *
 * 为什么需要它：自动跳过后用户想回头看看"被跳过的是什么"时，
 * 只有进度条上的色块是不够的——色块不可点，也看不出类别与策略。
 *
 * 与进度条共用同一份 [SkipMark] 列表：进度条有的片段这里一定有，不会出现
 * 两处数据不同步。
 *
 * @param segments 当前视频的空降片段（已过滤掉「禁用」类别）
 * @param onSkipSegmentSelected 选中某片段（跳转到其起点）回调
 * @param onFocusStateChange 焦点状态变化回调
 */
@Composable
fun SkipSegmentsMenuList(
    modifier: Modifier = Modifier,
    segments: List<SkipMark>,
    onSkipSegmentSelected: (SkipMark) -> Unit,
    onFocusStateChange: (MenuFocusState) -> Unit,
) {
    val focusRequester = remember { FocusRequester() }

    Row(
        modifier = modifier.fillMaxHeight(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (segments.isEmpty()) {
            // 无片段时不渲染可聚焦行：避免出现"选中了却什么都不发生"的空行。
            Text(
                text = "当前视频没有空降片段",
                color = Color.White.copy(alpha = 0.72f),
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        } else {
            LazyColumn(
                modifier =
                    Modifier
                        .padding(horizontal = 8.dp)
                        .onPreviewKeyEvent {
                            if (it.type == KeyEventType.KeyUp) {
                                if (listOf(Key.Enter, Key.DirectionCenter).contains(it.key)) {
                                    return@onPreviewKeyEvent false
                                }
                                return@onPreviewKeyEvent true
                            }
                            if (it.key == Key.DirectionRight) {
                                onFocusStateChange(MenuFocusState.MenuNav)
                            }
                            false
                        }.focusRestorer(focusRequester),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(8.dp),
            ) {
                itemsIndexed(segments) { index, segment ->
                    MenuListItem(
                        modifier = Modifier.ifElse(index == 0, Modifier.focusRequester(focusRequester)),
                        text = "${segment.shortTitle} ${formatRange(segment.startMs, segment.endMs)}",
                        selected = false,
                        expandedWidth = 172.dp,
                        onClick = { onSkipSegmentSelected(segment) },
                    )
                }
            }
        }
    }
}

/** 片段区间文案：`03:31–04:26`，超过 1 小时带小时位。 */
private fun formatRange(
    startMs: Long,
    endMs: Long,
): String = "${formatClock(startMs)}–${formatClock(endMs)}"

private fun formatClock(ms: Long): String {
    val totalSeconds = (ms.coerceAtLeast(0L) / 1000L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%02d:%02d".format(minutes, seconds)
    }
}
