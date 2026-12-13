package dev.frost819.newbv.app.ui.screen.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import androidx.tv.material3.Typography
import androidx.tv.material3.darkColorScheme
import dev.frost819.newbv.app.ui.hugeicons.HugeIcons
import dev.frost819.newbv.app.ui.component.FocusSaver
import dev.frost819.newbv.app.ui.component.focusSaverItem
import dev.frost819.newbv.app.ui.component.rememberFocusSaver
import dev.frost819.newbv.app.ui.glass.GlassPageHead
import dev.frost819.newbv.app.ui.glass.GlassTheme
import dev.frost819.newbv.app.ui.glass.aerialFocus
import dev.frost819.newbv.app.ui.glass.glassSurface
import dev.frost819.newbv.app.ui.screen.settings.content.AboutSetting
import dev.frost819.newbv.app.ui.screen.settings.content.AudioVideoSetting
import dev.frost819.newbv.app.ui.screen.settings.content.InfoSetting
import dev.frost819.newbv.app.ui.screen.settings.content.OtherSetting
import dev.frost819.newbv.app.ui.screen.settings.content.StorageSetting
import dev.frost819.newbv.app.ui.screen.settings.content.UISetting
import dev.frost819.newbv.core.focus.touchClickable

/**
 * 设置页（Liquid Glass 版）。
 *
 * 背景由 AppNavHost 统一铺 GlassBackdrop，与其余栏目共享同一层氛围。
 * 左右分栏：左侧分类导航玻璃 pill，右侧玻璃面板承载设置项。
 * 焦点：D-Pad Left 从内容区返回导航列表。
 *
 * @param onNavigateToMediaCodec 跳转编解码信息页。
 * @param onNavigateToLogViewer 跳转日志查看页。
 * @param onBack 返回上一页。
 */
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    onNavigateToMediaCodec: () -> Unit = {},
    onNavigateToLogViewer: () -> Unit = {},
    onBack: () -> Unit = {},
) {
    var currentMenu by rememberSaveable { mutableStateOf(SettingsMenuNavItem.AudioVideo) }
    var focusInNav by remember { mutableStateOf(false) }

    val screenFocusSaver = rememberFocusSaver()
    screenFocusSaver.RestoreFocus()

    BackHandler(onBack = onBack)

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(start = 36.dp, end = 36.dp, top = 22.dp, bottom = 24.dp),
        ) {
            GlassPageHead(
                title = "设置",
                subtitle = "偏好与设备 · 遥控器可完整操作",
            )

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                SettingsNav(
                    modifier =
                        Modifier
                            .width(220.dp)
                            .fillMaxHeight()
                            .onFocusChanged { focusInNav = it.hasFocus }
                            .glassSurface(cornerRadius = 18.dp),
                    currentMenu = currentMenu,
                    onMenuChanged = { currentMenu = it },
                    isFocusing = focusInNav,
                    screenFocusSaver = screenFocusSaver,
                )

                SettingContent(
                    modifier =
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .glassSurface(cornerRadius = 18.dp),
                    onBackNav = { focusInNav = true },
                    currentMenu = currentMenu,
                    onNavigateToMediaCodec = onNavigateToMediaCodec,
                    onNavigateToLogViewer = onNavigateToLogViewer,
                    screenFocusSaver = screenFocusSaver,
                )
            }
        }
    }
}

/** 左侧分类导航：玻璃面板内的选中 pill。 */
@Composable
private fun SettingsNav(
    modifier: Modifier = Modifier,
    currentMenu: SettingsMenuNavItem,
    onMenuChanged: (SettingsMenuNavItem) -> Unit,
    isFocusing: Boolean,
    screenFocusSaver: FocusSaver,
) {
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(isFocusing) {
        if (isFocusing) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    LaunchedEffect(Unit) {
        if (screenFocusSaver.savedKeyValue().isEmpty()) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(SettingsMenuNavItem.entries.size) { index ->
            val item = SettingsMenuNavItem.entries[index]
            val buttonModifier =
                Modifier
                    .fillMaxWidth()
                    .focusSaverItem(screenFocusSaver, "nav_${item.name}")
                    .then(
                        if (currentMenu == item) {
                            Modifier.focusRequester(focusRequester)
                        } else {
                            Modifier
                        },
                    )
            SettingsMenuButton(
                modifier = buttonModifier,
                text = item.displayName,
                icon = settingsNavIcon(item),
                selected = currentMenu == item,
                onFocus = { onMenuChanged(item) },
            )
        }
    }
}

/** 右侧设置内容区，D-Pad Left 返回导航。 */
@Composable
private fun SettingContent(
    modifier: Modifier = Modifier,
    onBackNav: () -> Unit,
    currentMenu: SettingsMenuNavItem,
    onNavigateToMediaCodec: () -> Unit = {},
    onNavigateToLogViewer: () -> Unit = {},
    screenFocusSaver: FocusSaver,
) {
    Box(modifier = modifier.padding(18.dp)) {
        // 原 Scaffold 提供深色 onSurface；改为玻璃面板后需显式提供 TV 深色配色，
        // 否则设置子页的 tv.Text 取默认浅色主题的深色文字，在玻璃上对比度不足。
        MaterialTheme(
            colorScheme = darkColorScheme(),
            typography =
                Typography().let { base ->
                    base.copy(
                        displaySmall = base.displaySmall.copy(color = Color.White),
                        displayMedium = base.displayMedium.copy(color = Color.White),
                    )
                },
        ) {
            SettingsDetail(
                modifier = Modifier.fillMaxSize(),
                onFocusBackMenuList = onBackNav,
            ) {
                when (currentMenu) {
                SettingsMenuNavItem.AudioVideo -> AudioVideoSetting()
                SettingsMenuNavItem.UI -> UISetting()
                SettingsMenuNavItem.Other ->
                    OtherSetting(
                        onNavigateToLogViewer = onNavigateToLogViewer,
                        screenFocusSaver = screenFocusSaver,
                    )
                SettingsMenuNavItem.Storage -> StorageSetting()
                SettingsMenuNavItem.Info ->
                    InfoSetting(
                        onOpenMediaCodec = onNavigateToMediaCodec,
                        screenFocusSaver = screenFocusSaver,
                    )
                SettingsMenuNavItem.About -> AboutSetting()
                }
            }
        }
    }
}

/** 拦截 D-Pad Left 返回导航列表。 */
@Composable
private fun SettingsDetail(
    modifier: Modifier = Modifier,
    onFocusBackMenuList: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        modifier =
            modifier
                .fillMaxSize()
                .onPreviewKeyEvent {
                    if (it.key == Key.DirectionLeft && it.type == KeyEventType.KeyDown) {
                        onFocusBackMenuList()
                        true
                    } else {
                        false
                    }
                },
    ) {
        content()
    }
}

/** 导航项按钮：图标 + 文字，选中项用淡粉 pill，焦点仍由 Aerial 缩放表达。 */
@Composable
private fun SettingsMenuButton(
    modifier: Modifier = Modifier,
    text: String,
    icon: ImageVector,
    onFocus: () -> Unit,
    selected: Boolean,
) {
    var focused by remember { mutableStateOf(false) }
    val accent = if (selected || focused) GlassTheme.FocusPink else Color.White.copy(alpha = 0.72f)
    Row(
        modifier =
            modifier
                .height(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (selected) GlassTheme.FocusPink.copy(alpha = 0.10f) else Color.Transparent)
                .border(
                    width = 1.dp,
                    color = if (selected) GlassTheme.FocusPink.copy(alpha = 0.55f) else Color.Transparent,
                    shape = RoundedCornerShape(14.dp),
                )
                .aerialFocus(
                    focused = focused,
                    cornerRadius = 14.dp,
                    scaleTarget = 1.03f,
                    showSheen = false,
                )
                .onFocusChanged {
                    focused = it.isFocused
                    if (it.isFocused) onFocus()
                }
                .focusable()
                .touchClickable(onClick = onFocus)
                .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = accent)
        Text(
            text = text,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = accent,
        )
    }
}

/** 导航分类图标：沿用全站 Hugeicons 视觉。 */
private fun settingsNavIcon(item: SettingsMenuNavItem): ImageVector =
    when (item) {
        SettingsMenuNavItem.AudioVideo -> HugeIcons.HugePlayArrow
        SettingsMenuNavItem.UI -> HugeIcons.HugeBrightnessHigh
        SettingsMenuNavItem.Other -> HugeIcons.HugeMenu
        SettingsMenuNavItem.Storage -> HugeIcons.HugeApps
        SettingsMenuNavItem.Info -> HugeIcons.HugeInfo
        SettingsMenuNavItem.About -> HugeIcons.HugeStar
    }

/** 设置导航分类。 */
enum class SettingsMenuNavItem(
    val displayName: String,
) {
    AudioVideo("播放设置"),
    UI("界面设置"),
    Other("更多设置"),
    Storage("存储管理"),
    Info("设备信息"),
    About("关于"),
}
