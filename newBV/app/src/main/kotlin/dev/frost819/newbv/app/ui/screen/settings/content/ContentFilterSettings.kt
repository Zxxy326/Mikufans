package dev.frost819.newbv.app.ui.screen.settings.content

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Text
import dev.frost819.newbv.app.ui.component.settings.SettingListItem
import dev.frost819.newbv.app.ui.component.settings.SettingSectionHeader
import dev.frost819.newbv.app.ui.component.settings.SettingSwitchListItem
import dev.frost819.newbv.app.ui.component.settings.SettingsMenuSelectItem
import dev.frost819.newbv.data.datastore.Prefs

/**
 * 设置页的"内容过滤"分组。
 *
 * 一套本地规则同时作用于推荐流与弹幕：
 * - 关键词：标题/弹幕的子串匹配；
 * - 正则：一行一个，支持 `/pattern/` 写法；
 * - 屏蔽 UP：一行一个 UID。
 *
 * 规则在播放与加载时即时生效，不需要重启（[dev.frost819.newbv.app.data.filter.ContentFilter]
 * 按原始文本做编译缓存，文本一变自动重建）。
 */
@Composable
fun ContentFilterSettings() {
    var enabled by remember { mutableStateOf(Prefs.contentFilterEnabled) }
    var keywords by remember { mutableStateOf(Prefs.contentFilterKeywords) }
    var regexes by remember { mutableStateOf(Prefs.contentFilterRegexes) }
    var mids by remember { mutableStateOf(Prefs.contentFilterMids) }
    var editing by remember { mutableStateOf<FilterField?>(null) }

    SettingSectionHeader("内容过滤")
    SettingSwitchListItem(
        title = "启用内容过滤",
        supportText = "按关键词/正则屏蔽推荐视频与弹幕；规则只存在本机，不依赖登录",
        checked = enabled,
        onCheckedChange = {
            enabled = it
            Prefs.contentFilterEnabled = it
        },
    )
    SettingListItem(
        title = "屏蔽关键词",
        supportText = "当前：${countRules(keywords)} 条（标题与弹幕按子串匹配）",
        onClick = { editing = FilterField.Keywords },
    )
    SettingListItem(
        title = "屏蔽正则",
        supportText = "当前：${countRules(regexes)} 条（一行一个，支持 /pattern/）",
        onClick = { editing = FilterField.Regexes },
    )
    SettingListItem(
        title = "屏蔽 UP",
        supportText = "当前：${countRules(mids)} 个（一行一个 UID）",
        onClick = { editing = FilterField.Mids },
    )

    val field = editing
    if (field != null) {
        FilterListDialog(
            title = field.title,
            hint = field.hint,
            initial = when (field) {
                FilterField.Keywords -> keywords
                FilterField.Regexes -> regexes
                FilterField.Mids -> mids
            },
            onDismiss = { editing = null },
            onConfirm = { value ->
                when (field) {
                    FilterField.Keywords -> {
                        keywords = value
                        Prefs.contentFilterKeywords = value
                    }
                    FilterField.Regexes -> {
                        regexes = value
                        Prefs.contentFilterRegexes = value
                    }
                    FilterField.Mids -> {
                        mids = value
                        Prefs.contentFilterMids = value
                    }
                }
                editing = null
            },
        )
    }
}

/** 三个可编辑的规则字段。 */
private enum class FilterField(
    val title: String,
    val hint: String,
) {
    Keywords("屏蔽关键词", "一行一个，例如：剧透 或 广告"),
    Regexes("屏蔽正则", "一行一个，例如：/第\\d+集/ 或 ^【"),
    Mids("屏蔽 UP", "一行一个 UID（纯数字）"),
}

/** 统计非空行数，用于展示"当前 N 条"。 */
private fun countRules(raw: String): Int =
    if (raw.isBlank()) 0 else raw.lineSequence().count { it.isNotBlank() }

/**
 * 多行规则编辑弹窗。
 *
 * 电视端输入不便，因此这里刻意做成"多行文本框 + 保存"：
 * 用户通常一次性粘贴/输入一批词，而不是逐条增删。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterListDialog(
    title: String,
    hint: String,
    initial: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var text by remember { mutableStateOf(initial) }
    val requester = remember { FocusRequester() }
    val windowInfo = LocalWindowInfo.current
    val density = LocalDensity.current
    val maxHeightDp = with(density) { (windowInfo.containerSize.height * 0.5f).toDp() }

    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.9f).wrapContentHeight(),
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF141026).copy(alpha = 0.96f),
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(text = title, color = Color.White)
                Text(
                    text = hint,
                    color = Color.White.copy(alpha = 0.52f),
                    modifier = Modifier.padding(top = 6.dp, bottom = 12.dp),
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 120.dp, max = maxHeightDp)
                            .focusRequester(requester),
                    colors =
                        OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White.copy(alpha = 0.86f),
                            cursorColor = Color(0xFFFF6B9A),
                            focusedBorderColor = Color(0xFFFF6B9A),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.24f),
                        ),
                )
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SettingsMenuSelectItem(
                        text = "保存（共 ${countRules(text)} 条）",
                        selected = false,
                        onClick = { onConfirm(text) },
                    )
                    SettingsMenuSelectItem(
                        text = "清空",
                        selected = false,
                        onClick = { text = "" },
                    )
                }
                Text(
                    text = "按返回键取消",
                    color = Color.White.copy(alpha = 0.48f),
                    modifier = Modifier.padding(top = 12.dp).align(Alignment.CenterHorizontally),
                )
            }
        }
    }

    LaunchedEffect(Unit) { runCatching { requester.requestFocus() } }
}
