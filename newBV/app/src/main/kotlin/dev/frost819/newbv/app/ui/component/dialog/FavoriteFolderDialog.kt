package dev.frost819.newbv.app.ui.component.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.LocalContentColor
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import dev.frost819.newbv.biliapi.entity.FavoriteFolderMetadata
import dev.frost819.newbv.core.focus.focusInvertedColors
import dev.frost819.newbv.core.focus.touchClickable
import dev.frost819.newbv.app.ui.hugeicons.HugeIcons

/**
 * 收藏夹选择弹窗。
 *
 * 多选语义：确定键即切换该收藏夹的归属并立即生效（与 [VideoDetailUiState] 双向同步），
 * 返回键关闭。不做「先选后确认」，因为电视端多一步确认反而更繁琐，
 * 而收藏本身可随时再点一次撤回。
 *
 * @param folders 用户的收藏夹列表
 * @param selectedFolderIds 该视频已加入的收藏夹 ID
 * @param onDismiss 关闭弹窗
 * @param onUpdate 选择变化后的完整收藏夹 ID 列表（空列表表示取消全部收藏）
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun FavoriteFolderDialog(
    folders: List<FavoriteFolderMetadata>,
    selectedFolderIds: Set<Long>,
    onDismiss: () -> Unit,
    onUpdate: (List<Long>) -> Unit,
) {
    val selectedIds = selectedFolderIds
    val firstItemFocusRequester = remember { FocusRequester() }
    val dialogFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        // 有收藏夹时把焦点落在第一项，否则落在弹窗本体，保证遥控器可用
        runCatching {
            if (folders.isEmpty()) dialogFocusRequester.requestFocus() else firstItemFocusRequester.requestFocus()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier =
                Modifier
                    .focusRequester(dialogFocusRequester)
                    .width(520.dp)
                    .height(if (folders.isEmpty()) 200.dp else 380.dp)
                    .clip(MaterialTheme.shapes.large)
                    .background(MaterialTheme.colorScheme.surface),
        ) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "收藏到",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = if (selectedIds.isEmpty()) "未收藏" else "已选 ${selectedIds.size}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (folders.isEmpty()) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 20.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "未获取到收藏夹。若未登录请先登录；已登录则需在网页端创建收藏夹。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                LazyColumn(
                    modifier =
                        Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(folders, key = { it.id }) { folder ->
                        val selected = folder.id in selectedIds
                        FavoriteFolderRow(
                            folder = folder,
                            selected = selected,
                            onClick = {
                                val next = selectedIds.toMutableSet()
                                if (!next.add(folder.id)) next.remove(folder.id)
                                onUpdate(next.toList())
                            },
                            modifier =
                                if (folder === folders.first()) {
                                    Modifier.focusRequester(firstItemFocusRequester)
                                } else {
                                    Modifier
                                },
                        )
                    }
                }
            }

            Text(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                text = "确定键 收藏/取消 · 返回键 关闭",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * 单条收藏夹行。
 *
 * @param folder 收藏夹元数据
 * @param selected 该视频是否已在此收藏夹
 * @param onClick 切换回调
 * @param modifier 外部修饰符（用于给首项挂 focusRequester）
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun FavoriteFolderRow(
    folder: FavoriteFolderMetadata,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth().touchClickable(onClick = onClick),
        onClick = onClick,
        shape = ClickableSurfaceDefaults.shape(shape = MaterialTheme.shapes.small),
        colors =
            focusInvertedColors(
                containerColor =
                    if (selected) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // 自绘勾选框：不依赖 material-icons-extended，避免多引一个图标包
            Box(
                modifier =
                    Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(
                            if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                        )
                        .border(
                            width = 1.5.dp,
                            color = LocalContentColor.current.copy(alpha = 0.55f),
                            shape = CircleShape,
                        ),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Icon(
                        imageVector = HugeIcons.HugeCheck,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                modifier = Modifier.weight(1f),
                text = folder.title,
                style = MaterialTheme.typography.bodyLarge,
                // 必须显式取内容色：tv-material3 的 Text 默认跟随 onSurface，
                // 聚焦反色（白底）时会与背景同色而看不见。
                color = LocalContentColor.current,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Text(
                text = "${folder.mediaCount} 个内容",
                style = MaterialTheme.typography.labelMedium,
                color = LocalContentColor.current.copy(alpha = 0.7f),
            )
        }
    }
}
