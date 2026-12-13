package dev.frost819.newbv.core.focus

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput

/**
 * 为 TV Material3 组件添加触屏点击支持。
 *
 * TV Material3 的 `tvClickable()` / `tvSelectable()` 仅处理 D-Pad Enter 键事件，
 * 不包含 `pointerInput`/`clickable`，导致触屏点击无效。
 *
 * **根因**：不能在同一 modifier 链中叠加多个 `pointerInput` 修饰符
 * （如 `clickable` + `pointerInput(detectTapGestures)`），
 * 内层的 `pointerInput` 会消费 DOWN 事件（`change.consume()`），
 * 导致外层的 `detectTapGestures` 因 `requireUnconsumed=true` 而跳过该事件。
 *
 * **解决方案**：使用单个 `pointerInput` + `detectTapGestures`，
 * 不依赖 `clickable`/`combinedClickable`，避免多 `pointerInput` 冲突。
 * TV Material3 组件的 focusable/semantics/pressed-state 由其内部
 * `tvClickable`/`tvSelectable` 已处理，但那只对 `tv.Surface`/`tv.Button` 生效。
 * 项目里大量普通 `Box`/`Row`/`Text` 是 `.focusable() + touchClickable`，
 * 此前能聚焦却没有确认键响应，因此这里同时接管 D-Pad Center/Enter（KeyUp），
 * 并消费事件避免与 tv.Surface 内部处理重复触发。
 *
 * 触屏点击时通过 [FocusRequester] 请求焦点，使 Tab 切换等 focus 驱动的逻辑
 * 也能在触屏模式下正常工作。
 *
 * **遥控器确认键**：普通 `Box`/`Row`/`Text` 加 `.focusable()` 后只会聚焦，
 * 并不会自动处理 D-Pad 中心键——TV Material3 自带的 tvClickable 只作用于
 * `tv.Surface`/`tv.Button`。因此这里在元素聚焦时接管 DirectionCenter/Enter，
 * 并消费事件，避免与 tv.Surface 内部处理重复触发。
 *
 * 使用 `composed` + `rememberUpdatedState` 确保回调始终为最新值，
 * 同时 `pointerInput` 的 key 仅在 `onLongClick` 有无状态变化时重启协程。
 *
 * @param onClick 单击回调。
 * @param onLongClick 长按回调，null 时仅处理单击且响应更快（无长按等待）。
 */
fun Modifier.touchClickable(
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
): Modifier =
    composed {
        val currentOnClick by rememberUpdatedState(onClick)
        val currentOnLongClick by rememberUpdatedState(onLongClick)
        val hasLongClick = onLongClick != null
        val focusRequester = remember { FocusRequester() }
        this
            .focusRequester(focusRequester)
            // 不需要 onFocusChanged 守卫：调用点普遍写成 .focusable().touchClickable()，
            // 本 modifier 内部的 onFocusChanged 挂在 focusable 之后（更内层），
            // 拿到的永远是 false，会把确认键全部挡掉。
            // onKeyEvent 能收到事件本身就说明元素在焦点链上。
            .onKeyEvent { event ->
                val isConfirm =
                    event.type == KeyEventType.KeyUp &&
                        (event.key == Key.DirectionCenter || event.key == Key.Enter)
                if (!isConfirm) return@onKeyEvent false
                currentOnClick()
                true
            }
            .pointerInput(hasLongClick) {
                detectTapGestures(
                    onTap = {
                        runCatching { focusRequester.requestFocus() }
                        currentOnClick()
                    },
                    onLongPress =
                        if (hasLongClick) {
                            {
                                runCatching { focusRequester.requestFocus() }
                                currentOnLongClick?.invoke()
                            }
                        } else {
                            null
                        },
                )
            }
    }
