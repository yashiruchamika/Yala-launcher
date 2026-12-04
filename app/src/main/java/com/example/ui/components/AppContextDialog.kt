package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Label
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.AppItem

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppContextDialog(
    app: AppItem,
    onDismiss: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleHide: () -> Unit,
    onSaveAlias: (String?) -> Unit,
    onSaveTags: (List<String>) -> Unit,
    onMoveIcon: (() -> Unit)? = null,
    onOpenAppInfo: () -> Unit,
    onUninstall: () -> Unit
) {
    var aliasText by remember(app.packageName) { mutableStateOf(app.customLabel ?: "") }
    var newTagText by remember(app.packageName) { mutableStateOf("") }
    var currentTags by remember(app.packageName) { mutableStateOf(app.tags) }
    var showAliasEditor by remember { mutableStateOf(false) }

    val quickPresetTags = listOf("daily", "work", "media", "finance", "social")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (app.icon != null) {
                    Image(
                        bitmap = app.icon,
                        contentDescription = app.displayLabel,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.displayLabel,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "${app.category.displayName} • ${app.launchCount} launches",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ContextMenuRow(
                    icon = Icons.Rounded.PushPin,
                    label = if (app.isPinned) "Unpin from Home Screen" else "Pin to Home Screen",
                    onClick = {
                        onTogglePin()
                        onDismiss()
                    },
                    modifier = Modifier.testTag("context_pin_button")
                )

                if (onMoveIcon != null) {
                    ContextMenuRow(
                        icon = Icons.Rounded.OpenWith,
                        label = "Move / Reorder Icon",
                        onClick = onMoveIcon,
                        modifier = Modifier.testTag("context_move_button")
                    )
                }

                ContextMenuRow(
                    icon = Icons.Rounded.Edit,
                    label = if (app.customLabel != null) "Edit Custom Name (${app.customLabel})" else "Rename / Set Alias",
                    onClick = { showAliasEditor = !showAliasEditor }
                )

                if (showAliasEditor) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = aliasText,
                            onValueChange = { aliasText = it },
                            label = { Text("Custom label") },
                            placeholder = { Text(app.originalLabel) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                onSaveAlias(aliasText.takeIf { it.isNotBlank() })
                                showAliasEditor = false
                            }
                        ) {
                            Text("Save")
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Label,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Tags",
                        style = MaterialTheme.typography.titleSmall
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    currentTags.forEach { tag ->
                        InputChip(
                            selected = true,
                            onClick = {
                                val updated = currentTags - tag
                                currentTags = updated
                                onSaveTags(updated)
                            },
                            label = { Text("#$tag") },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Remove tag",
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        )
                    }

                    quickPresetTags.filterNot { it in currentTags }.forEach { preset ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    val updated = (currentTags + preset).distinct()
                                    currentTags = updated
                                    onSaveTags(updated)
                                }
                        ) {
                            Text(
                                text = "+ #$preset",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newTagText,
                        onValueChange = { newTagText = it },
                        label = { Text("Add custom tag") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            val clean = newTagText.trim().removePrefix("#")
                            if (clean.isNotEmpty()) {
                                val updated = (currentTags + clean).distinct()
                                currentTags = updated
                                onSaveTags(updated)
                                newTagText = ""
                            }
                        }
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add tag")
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                ContextMenuRow(
                    icon = if (app.isHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                    label = if (app.isHidden) "Unhide App" else "Hide from Drawer",
                    onClick = onToggleHide
                )

                ContextMenuRow(
                    icon = Icons.Rounded.Info,
                    label = "App Info",
                    onClick = onOpenAppInfo
                )

                if (!app.isSystemApp) {
                    ContextMenuRow(
                        icon = Icons.Rounded.DeleteOutline,
                        label = "Uninstall",
                        onClick = onUninstall,
                        isDestructive = true
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}

@Composable
private fun ContextMenuRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isDestructive: Boolean = false
) {
    val tint = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isDestructive) tint else MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = tint
        )
    }
}
