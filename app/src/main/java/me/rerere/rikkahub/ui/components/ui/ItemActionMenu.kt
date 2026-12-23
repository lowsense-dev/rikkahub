package me.rerere.rikkahub.ui.components.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import me.rerere.hugeicons.HugeIcons
import me.rerere.hugeicons.stroke.MoreVertical
import me.rerere.rikkahub.R

/**
 * 列表 item 的次要操作（复制、导出、重命名、删除等）。
 *
 * 约定：点击 item 本身执行主操作（进入详情/编辑），其余操作统一放进 [ItemActionMenu]；
 * 破坏性操作（删除）放在最后并标记 [destructive]，由调用方负责二次确认或提供撤销。
 */
@Immutable
data class ItemAction(
    val text: String,
    val icon: ImageVector,
    val destructive: Boolean = false,
    val enabled: Boolean = true,
    val onClick: () -> Unit,
)

@Composable
fun ItemActionMenu(
    actions: List<ItemAction>,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val normalActions = remember(actions) { actions.filterNot { it.destructive } }
    val destructiveActions = remember(actions) { actions.filter { it.destructive } }
    val groupCount = (if (normalActions.isNotEmpty()) 1 else 0) + (if (destructiveActions.isNotEmpty()) 1 else 0)

    Box(modifier = modifier) {
        IconButton(
            onClick = { expanded = true },
            shapes = IconButtonDefaults.shapes(),
        ) {
            Icon(
                imageVector = HugeIcons.MoreVertical,
                contentDescription = stringResource(R.string.more_options),
            )
        }
        DropdownMenuPopup(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            var groupIndex = 0
            if (normalActions.isNotEmpty()) {
                DropdownMenuGroup(shapes = MenuDefaults.groupShape(index = groupIndex, count = groupCount)) {
                    normalActions.forEachIndexed { index, action ->
                        DropdownMenuItem(
                            text = { Text(action.text) },
                            leadingIcon = { Icon(action.icon, contentDescription = null) },
                            enabled = action.enabled,
                            shape = MenuDefaults.itemShape(index = index, count = normalActions.size).shape,
                            colors = MenuDefaults.itemColors(),
                            onClick = {
                                expanded = false
                                action.onClick()
                            },
                        )
                    }
                }
                groupIndex++
            }
            if (destructiveActions.isNotEmpty()) {
                if (normalActions.isNotEmpty()) {
                    Spacer(Modifier.height(MenuDefaults.GroupSpacing))
                }
                DropdownMenuGroup(shapes = MenuDefaults.groupShape(index = groupIndex, count = groupCount)) {
                    destructiveActions.forEachIndexed { index, action ->
                        val errorColor = MaterialTheme.colorScheme.error
                        DropdownMenuItem(
                            text = { Text(action.text) },
                            leadingIcon = { Icon(action.icon, contentDescription = null) },
                            enabled = action.enabled,
                            shape = MenuDefaults.itemShape(index = index, count = destructiveActions.size).shape,
                            colors = MenuDefaults.itemColors(textColor = errorColor, leadingIconColor = errorColor),
                            onClick = {
                                expanded = false
                                action.onClick()
                            },
                        )
                    }
                }
            }
        }
    }
}
