package dev.frost819.newbv.app.ui.screen.search

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import dev.frost819.newbv.app.ui.component.FocusSaver
import dev.frost819.newbv.app.ui.component.focusSaverItem
import dev.frost819.newbv.app.ui.glass.GlassPageHead
import dev.frost819.newbv.app.ui.glass.GlassSectionTitle
import dev.frost819.newbv.app.ui.glass.GlassTheme
import dev.frost819.newbv.app.ui.glass.aerialFocus
import dev.frost819.newbv.app.ui.glass.glassSurface
import dev.frost819.newbv.app.viewmodel.search.SearchInputViewModel
import dev.frost819.newbv.core.focus.touchClickable
import dev.frost819.newbv.data.datastore.Prefs
import dev.frost819.newbv.app.ui.hugeicons.HugeIcons
import dev.frost819.newbv.biliapi.repositories.SearchType

/**
 * 搜索输入页（Liquid Glass 版）。
 *
 * 设计稿 .search-wrap：左列搜索框 + 分类胶囊 + 猜你想搜（+ 保留软键盘输入），
 * 右列大家都在搜 + 搜索历史，全部套玻璃面板。
 * 尺寸按 1px = 0.5dp 换算。
 */
@Composable
fun SearchInputContent(
    modifier: Modifier = Modifier,
    viewModel: SearchInputViewModel,
    focusRequester: FocusRequester,
    focusSaver: FocusSaver,
    onSearch: (keyword: String, type: SearchType) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    // 分类胶囊与结果页 SearchType 一一对应，点击后带对应类型跳转。
    val categories =
        remember {
            listOf(
                SearchCategory("视频", SearchType.Video),
                SearchCategory("UP主", SearchType.BiliUser),
                SearchCategory("番剧", SearchType.MediaBangumi),
                SearchCategory("直播", SearchType.LiveRoom),
            )
        }
    // 当前选中的搜索分类，决定搜索框回车与推荐词跳转落到结果页哪个 Tab。
    var selectedCategory by remember { mutableStateOf(categories.first()) }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(start = 36.dp, end = 36.dp, top = 10.dp),
    ) {
        GlassPageHead(
            title = "搜索",
            subtitle = "搜索视频、UP主、番剧",
        )

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(15.dp),
        ) {
            // 左列：搜索框 + 软键盘 + 分类 + 猜你想搜。
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(11.dp),
            ) {
                OutlinedTextField(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .focusRequester(focusRequester)
                            .focusSaverItem(focusSaver, "search_field")
                            .onKeyEvent { event ->
                                if (event.key == Key.Enter && uiState.keyword.isNotBlank()) {
                                    onSearch(uiState.keyword, selectedCategory.type)
                                    true
                                } else {
                                    false
                                }
                            },
                    value = uiState.keyword,
                    onValueChange = { viewModel.updateKeyword(it) },
                    maxLines = 1,
                    singleLine = true,
                    shape = RoundedCornerShape(9.dp),
                    leadingIcon = {
                        Icon(
                            imageVector = HugeIcons.HugeSearch,
                            contentDescription = null,
                            tint = GlassTheme.FocusPink,
                        )
                    },
                    colors =
                        OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GlassTheme.FocusPink,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.26f),
                            focusedContainerColor = Color.White.copy(alpha = 0.11f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.11f),
                            cursorColor = GlassTheme.FocusPink,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                        ),
                    placeholder = {
                        Text(
                            text = "搜索视频、UP主、番剧",
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.46f),
                        )
                    },
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp, color = Color.White),
                )

                // 分类胶囊行：点击切换选中态，并以当前关键词跳到对应结果 Tab。
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    categories.forEachIndexed { index, category ->
                        CategoryChip(
                            modifier = Modifier.focusSaverItem(focusSaver, "search_cat_$index"),
                            text = category.label,
                            selected = category.type == selectedCategory.type,
                            onClick = {
                                selectedCategory = category
                                if (uiState.keyword.isNotBlank()) {
                                    onSearch(uiState.keyword, category.type)
                                } else {
                                    // 无关键词时把焦点送回搜索框，提示用户先输入。
                                    focusRequester.requestFocus()
                                }
                            },
                        )
                    }
                }

                // 猜你想搜 / 搜索建议：软键盘移除后占满左列下半部分。
                // keyword 为空时展示搜索历史作为兜底内容，避免出现空面板。
                SuggestPanel(
                    modifier = Modifier.fillMaxSize(),
                    suggests =
                        uiState.suggests.ifEmpty {
                            uiState.histories.take(8).map { it.keyword }
                        },
                    emptyHint =
                        if (uiState.suggests.isEmpty() && uiState.histories.isEmpty()) {
                            "输入关键词，或从右侧热搜/历史中选择"
                        } else {
                            null
                        },
                    focusSaver = focusSaver,
                    onSearch = { keyword -> onSearch(keyword, selectedCategory.type) },
                )
            }

            // 右列：热搜 + 历史。
            Column(
                modifier = Modifier.width(410.dp).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (Prefs.showHotword) {
                    HotPanel(
                        modifier = Modifier.weight(1.25f),
                        hotwords = uiState.hotwords,
                        focusSaver = focusSaver,
                        onSearch = { keyword -> onSearch(keyword, selectedCategory.type) },
                    )
                }
                HistoryPanel(
                    modifier = Modifier.weight(if (Prefs.showHotword) 1f else 1.25f),
                    histories = uiState.histories.map { it.keyword },
                    focusSaver = focusSaver,
                    onSearch = { keyword -> onSearch(keyword, selectedCategory.type) },
                    onDeleteAll = { viewModel.clearAllHistories() },
                )
            }
        }
    }
}

@Composable
private fun CategoryChip(
    modifier: Modifier = Modifier,
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(7.dp)
    Text(
        text = text,
        fontSize = 9.sp,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        color = Color.White,
        modifier =
            modifier
                .clip(shape)
                .background(
                    if (selected) GlassTheme.FocusPink.copy(alpha = 0.32f) else GlassTheme.GlassBackground,
                )
                .aerialFocus(focused = focused, cornerRadius = 7.dp, scaleTarget = 1.04f)
                .onFocusChanged { focused = it.isFocused }
                .focusable()
                .touchClickable(onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 6.dp),
    )
}

@Composable
private fun SuggestPanel(
    modifier: Modifier = Modifier,
    suggests: List<String>,
    emptyHint: String? = null,
    focusSaver: FocusSaver,
    onSearch: (String) -> Unit,
) {
    Column(
        modifier =
            modifier
                .glassSurface(cornerRadius = 12.dp)
                .padding(16.dp),
    ) {
        GlassSectionTitle(title = "猜你想搜", en = "JUST FOR YOU")
        if (suggests.isEmpty() && emptyHint != null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = emptyHint, fontSize = 12.sp, color = Color.White.copy(alpha = 0.46f))
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                itemsIndexed(suggests, key = { _, s -> "sug_$s" }) { index, suggest ->
                    SuggestItem(
                        modifier = Modifier.focusSaverItem(focusSaver, "search_sug_$index"),
                        text = suggest,
                        onClick = { onSearch(suggest) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SuggestItem(
    modifier: Modifier = Modifier,
    text: String,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .height(40.dp)
                .clip(RoundedCornerShape(8.dp))
                .glassSurface(cornerRadius = 8.dp, focused = focused)
                .aerialFocus(focused = focused, cornerRadius = 8.dp, scaleTarget = 1.03f)
                .onFocusChanged { focused = it.isFocused }
                .focusable()
                .touchClickable(onClick = onClick)
                .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = HugeIcons.HugeSearch,
            contentDescription = null,
            tint = GlassTheme.FocusPink,
            modifier = Modifier.height(15.dp),
        )
        Text(
            text = text,
            fontSize = 12.sp,
            color = Color.White,
            modifier = Modifier.padding(start = 10.dp),
        )
    }
}

@Composable
private fun HotPanel(
    modifier: Modifier = Modifier,
    hotwords: List<dev.frost819.newbv.biliapi.entity.search.Hotword>,
    focusSaver: FocusSaver,
    onSearch: (String) -> Unit,
) {
    Column(
        modifier =
            modifier
                .glassSurface(cornerRadius = 12.dp)
                .padding(16.dp),
    ) {
        GlassSectionTitle(title = "大家都在搜", en = "HOT SEARCH")
        LazyColumn(
            contentPadding = PaddingValues(vertical = 2.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            itemsIndexed(hotwords.take(10), key = { _, h -> "hot_${h.keyword}" }) { index, hotword ->
                HotItem(
                    modifier = Modifier.focusSaverItem(focusSaver, "search_hot_$index"),
                    rank = index + 1,
                    text = hotword.showName,
                    onClick = { onSearch(hotword.keyword) },
                )
            }
        }
    }
}

@Composable
private fun HotItem(
    modifier: Modifier = Modifier,
    rank: Int,
    text: String,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .height(36.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(if (focused) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.05f))
                .aerialFocus(focused = focused, cornerRadius = 7.dp, scaleTarget = 1.02f)
                .onFocusChanged { focused = it.isFocused }
                .focusable()
                .touchClickable(onClick = onClick)
                .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = rank.toString(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (rank <= 3) GlassTheme.FocusPink else Color.White.copy(alpha = 0.46f),
            modifier = Modifier.width(20.dp),
        )
        Text(
            text = text,
            fontSize = 11.sp,
            color = Color.White,
            maxLines = 1,
        )
    }
}

@Composable
private fun HistoryPanel(
    modifier: Modifier = Modifier,
    histories: List<String>,
    focusSaver: FocusSaver,
    onSearch: (String) -> Unit,
    onDeleteAll: () -> Unit,
) {
    Column(
        modifier =
            modifier
                .glassSurface(cornerRadius = 12.dp)
                .padding(16.dp),
    ) {
        GlassSectionTitle(title = "搜索历史", en = "HISTORY")
        LazyColumn(
            contentPadding = PaddingValues(vertical = 2.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            itemsIndexed(histories.take(8), key = { _, h -> "hist_$h" }) { index, history ->
                HistoryItem(
                    modifier = Modifier.focusSaverItem(focusSaver, "search_hist_$index"),
                    text = history,
                    onClick = { onSearch(history) },
                )
            }
        }
    }
}

@Composable
private fun HistoryItem(
    modifier: Modifier = Modifier,
    text: String,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    Text(
        text = text,
        fontSize = 11.sp,
        color = Color.White.copy(alpha = 0.72f),
        maxLines = 1,
        modifier =
            modifier
                .fillMaxWidth()
                .height(34.dp)
                .clip(RoundedCornerShape(6.dp))
                .glassSurface(cornerRadius = 6.dp, focused = focused)
                .aerialFocus(focused = focused, cornerRadius = 6.dp, scaleTarget = 1.02f)
                .onFocusChanged { focused = it.isFocused }
                .focusable()
                .touchClickable(onClick = onClick)
                .padding(horizontal = 10.dp, vertical = 9.dp),
    )
}

/** 搜索分类胶囊：显示名 + 对应的结果页类型。 */
private data class SearchCategory(
    val label: String,
    val type: SearchType,
)
