package dev.frost819.newbv.app.ui.screen.settings.content

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import dev.frost819.newbv.app.data.sponsorblock.SkipCategory
import dev.frost819.newbv.app.data.sponsorblock.SkipHelperDefaults
import dev.frost819.newbv.app.data.sponsorblock.SkipPolicies
import dev.frost819.newbv.app.data.sponsorblock.SkipType
import dev.frost819.newbv.app.ui.component.settings.OptionDialog
import dev.frost819.newbv.app.ui.component.settings.SettingListItem
import dev.frost819.newbv.app.ui.component.settings.SettingSectionHeader
import dev.frost819.newbv.app.ui.component.settings.SettingSwitchListItem
import dev.frost819.newbv.app.ui.component.settings.SettingsMenuSelectItem
import dev.frost819.newbv.data.datastore.Prefs

/**
 * 设置页的"空降助手"分组。
 *
 * 复刻 PiliPlus / BilibiliSponsorBlock 的能力：启用开关 + 可配置服务器地址 +
 * 按类别配置跳过策略。设置改动立即写入 Prefs，播放中的视频下一集/下一次进入即生效。
 */
@Composable
fun SkipHelperSettings() {
    var enabled by remember { mutableStateOf(Prefs.skipHelperEnabled) }
    var server by remember { mutableStateOf(Prefs.skipHelperServer) }
    var categoryRaw by remember { mutableStateOf(Prefs.skipHelperCategories) }
    var limitSeconds by remember { mutableStateOf(Prefs.skipHelperLimitSeconds) }
    var pgcType by remember { mutableStateOf(Prefs.skipHelperPgcType) }
    var showServerDialog by remember { mutableStateOf(false) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var showLimitDialog by remember { mutableStateOf(false) }
    var showPgcDialog by remember { mutableStateOf(false) }

    SettingSectionHeader("空降助手")
    SettingSwitchListItem(
        title = "启用空降助手",
        supportText = "自动跳过众包标记的赞助、片头、片尾等片段（数据来自兼容 SponsorBlock 的服务）",
        checked = enabled,
        onCheckedChange = {
            enabled = it
            Prefs.skipHelperEnabled = it
        },
    )
    SettingListItem(
        title = "服务器地址",
        supportText = "当前：$server",
        onClick = { showServerDialog = true },
    )
    SettingListItem(
        title = "跳过上限",
        supportText = "当前：${SkipLimitOption.labelOf(limitSeconds)}（超过该长度的片段只标记、不自动跳）",
        onClick = { showLimitDialog = true },
    )
    val policies = SkipPolicies.parse(categoryRaw)
    val activeCount = SkipCategory.entries.count { SkipPolicies.policyOf(it, policies) != SkipType.Disable }
    SettingListItem(
        title = "片段类别策略",
        supportText = "当前：$activeCount / ${SkipCategory.entries.size} 个类别生效",
        onClick = { showCategoryDialog = true },
    )
    val currentPgcType = SkipType.entries.getOrElse(pgcType) { SkipType.SkipOnce }
    SettingListItem(
        title = "番剧（PGC）策略",
        supportText = "当前：${currentPgcType.label}（番剧统一套用，不按片段类别细分）",
        onClick = { showPgcDialog = true },
    )

    if (showServerDialog) {
        SkipServerDialog(
            current = server,
            onDismiss = { showServerDialog = false },
            onConfirm = {
                server = it
                Prefs.skipHelperServer = it
            },
        )
    }

    if (showCategoryDialog) {
        SkipCategoryDialog(
            raw = categoryRaw,
            onDismiss = { showCategoryDialog = false },
            onPolicyChange = { category, type ->
                categoryRaw = SkipPolicies.with(categoryRaw, category, type)
                Prefs.skipHelperCategories = categoryRaw
            },
        )
    }

    if (showPgcDialog) {
        val current = SkipType.entries.getOrElse(pgcType) { SkipType.SkipOnce }
        OptionDialog(
            options = SkipType.entries.toTypedArray(),
            selectedOption = current,
            onDismiss = { showPgcDialog = false },
            onSelect = {
                pgcType = it.ordinal
                Prefs.skipHelperPgcType = it.ordinal
            },
            getDisplayName = { it.label },
            title = "番剧（PGC）跳过策略",
        )
    }

    if (showLimitDialog) {
        val current = SkipLimitOption.of(limitSeconds)
        OptionDialog(
            options = SkipLimitOption.entries.toTypedArray(),
            selectedOption = current,
            onDismiss = { showLimitDialog = false },
            onSelect = {
                limitSeconds = it.seconds
                Prefs.skipHelperLimitSeconds = it.seconds
            },
            getDisplayName = { it.label },
            title = "自动跳过的时间上限",
        )
    }
}

/**
 * 跳过上限选项。
 *
 * 不做自由输入：电视上没有数字键盘，而且用户对"多长算太长"的直觉就是这几档。
 * 0 表示不限制（默认），与上游 `blockLimit` 语义一致。
 */
private enum class SkipLimitOption(
    val seconds: Int,
    val label: String,
) {
    Unlimited(0, "不限制"),
    Sec30(30, "30 秒"),
    Sec60(60, "1 分钟"),
    Sec120(120, "2 分钟"),
    Sec300(300, "5 分钟"),
    ;

    companion object {
        /** 存储值 → 选项；遇到历史遗留的其它值时按"不限制"展示，但不会改写存储。 */
        fun of(seconds: Int): SkipLimitOption = entries.firstOrNull { it.seconds == seconds } ?: Unlimited

        fun labelOf(seconds: Int): String = of(seconds).label
    }
}

/**
 * 服务器地址编辑弹窗。
 *
 * 电视端输入地址很费劲，所以把默认实例做成一行可选项；文本框只在自建实例时使用。
 * 保存时去掉首尾空白与结尾斜杠，避免拼出 `//api/skipSegments`。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SkipServerDialog(
    current: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var text by remember { mutableStateOf(current) }
    val requester = remember { FocusRequester() }

    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.9f).wrapContentHeight(),
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF141026).copy(alpha = 0.96f),
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(text = "空降助手服务器地址", color = Color.White)
                Text(
                    text = "需兼容 SponsorBlock 协议，例如公共实例或自建服务",
                    color = Color.White.copy(alpha = 0.52f),
                    modifier = Modifier.padding(top = 6.dp, bottom = 12.dp),
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    modifier =
                        Modifier
                            .fillMaxWidth()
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
                        text = "使用默认：${SkipHelperDefaults.Server}",
                        selected = text.trim().trimEnd('/') == SkipHelperDefaults.Server,
                        onClick = { text = SkipHelperDefaults.Server },
                    )
                    SettingsMenuSelectItem(
                        text = "保存",
                        selected = false,
                        onClick = {
                            onConfirm(text.trim().trimEnd('/').ifBlank { SkipHelperDefaults.Server })
                            onDismiss()
                        },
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

    // 打开即聚焦输入框，便于直接改地址
    LaunchedEffect(Unit) { runCatching { requester.requestFocus() } }
}

/**
 * 类别策略弹窗。
 *
 * 每一项按确认键在该类别的策略间循环切换（总是跳过 → 跳过一次 → 手动跳过 → 仅显示 → 禁用）。
 * 电视端只有方向键/确认键，循环切换比"再开一层二级弹窗"更快，也不会嵌套两个对话框。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SkipCategoryDialog(
    raw: String,
    onDismiss: () -> Unit,
    onPolicyChange: (SkipCategory, SkipType) -> Unit,
) {
    val windowInfo = LocalWindowInfo.current
    val density = LocalDensity.current
    val maxHeightDp = with(density) { (windowInfo.containerSize.height * 0.66f).toDp() }
    // 策略随 raw 变化实时重算，弹窗里的文案才会跟着循环切换而更新
    val policies = SkipPolicies.parse(raw)

    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.9f).wrapContentHeight(),
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF141026).copy(alpha = 0.96f),
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(text = "片段类别策略", color = Color.White)
                Text(
                    text = "确认键切换：总是跳过 / 跳过一次 / 手动跳过 / 仅显示 / 禁用",
                    color = Color.White.copy(alpha = 0.52f),
                    modifier = Modifier.padding(top = 6.dp, bottom = 12.dp),
                )
                LazyColumn(
                    modifier = Modifier.wrapContentHeight().heightIn(max = maxHeightDp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(SkipCategory.entries.toList()) { category ->
                        val policy = SkipPolicies.policyOf(category, policies)
                        SettingsMenuSelectItem(
                            text = "${category.title} · ${policy.label}",
                            selected = policy != SkipType.Disable,
                            onClick = { onPolicyChange(category, policy.next()) },
                        )
                    }
                }
                Text(
                    text = "按返回键关闭",
                    color = Color.White.copy(alpha = 0.48f),
                    modifier = Modifier.padding(top = 14.dp).align(Alignment.CenterHorizontally),
                )
            }
        }
    }
}

/** 循环取下一个策略。 */
private fun SkipType.next(): SkipType =
    when (this) {
        SkipType.AlwaysSkip -> SkipType.SkipOnce
        SkipType.SkipOnce -> SkipType.SkipManually
        SkipType.SkipManually -> SkipType.ShowOnly
        SkipType.ShowOnly -> SkipType.Disable
        SkipType.Disable -> SkipType.AlwaysSkip
    }
