package me.rerere.rikkahub.ui.components.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import me.rerere.hugeicons.HugeIcons
import me.rerere.hugeicons.stroke.File01
import me.rerere.hugeicons.stroke.Share01
import me.rerere.rikkahub.R
import me.rerere.rikkahub.ui.hooks.ExporterState

@Composable
fun <T> ExportDialog(
    exporter: ExporterState<T>,
    title: String? = null,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        title = {
            Text(
                text = title ?: stringResource(R.string.export_title),
                style = MaterialTheme.typography.headlineSmallEmphasized,
            )
        },
        text = {
            val itemColors = ListItemDefaults.colors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            )
            CardGroup {
                item(
                    onClick = {
                        exporter.exportToFile()
                        onDismiss()
                    },
                    leadingContent = {
                        CardGroupIcon(
                            icon = HugeIcons.File01,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    },
                    supportingContent = {
                        Text(stringResource(R.string.export_to_file_desc))
                    },
                    colors = itemColors,
                    headlineContent = {
                        Text(
                            text = stringResource(R.string.export_to_file),
                            style = MaterialTheme.typography.titleSmallEmphasized,
                        )
                    },
                )
                item(
                    onClick = {
                        exporter.exportAndShare()
                        onDismiss()
                    },
                    leadingContent = {
                        CardGroupIcon(
                            icon = HugeIcons.Share01,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    },
                    supportingContent = {
                        Text(stringResource(R.string.export_share_desc))
                    },
                    colors = itemColors,
                    headlineContent = {
                        Text(
                            text = stringResource(R.string.export_share),
                            style = MaterialTheme.typography.titleSmallEmphasized,
                        )
                    },
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                shapes = ButtonDefaults.shapes(),
            ) {
                Text(stringResource(R.string.export_cancel))
            }
        }
    )
}
