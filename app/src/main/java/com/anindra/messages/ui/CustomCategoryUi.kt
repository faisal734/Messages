package com.anindra.messages.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TriStateCheckbox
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.anindra.messages.R
import com.anindra.messages.data.CustomCategory
import java.util.UUID

internal fun customCategoryIcon(iconKey: String): ImageVector = when (iconKey) {
    "work" -> Icons.Rounded.Work
    "family" -> Icons.Rounded.FamilyRestroom
    "shopping" -> Icons.Rounded.ShoppingBag
    "school" -> Icons.Rounded.School
    "travel" -> Icons.Rounded.Flight
    "finance" -> Icons.Rounded.AccountBalanceWallet
    "star" -> Icons.Rounded.Star
    else -> Icons.Rounded.Label
}

/** Form for creating or editing a custom inbox category inside a modal bottom sheet or dialog. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CustomCategoryForm(
    existing: CustomCategory? = null,
    onCancel: () -> Unit,
    onSave: (CustomCategory) -> Unit
) {
    var name by remember(existing) { mutableStateOf(existing?.name.orEmpty()) }
    var iconKey by remember(existing) { mutableStateOf(existing?.iconKey ?: "label") }
    var keywordsText by remember(existing) { mutableStateOf(existing?.keywords?.joinToString(", ").orEmpty()) }
    var sendersText by remember(existing) { mutableStateOf(existing?.senders?.joinToString(", ").orEmpty()) }

    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 24.dp)
            .testTag("custom_category_form"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(
                    if (existing == null) R.string.custom_cat_create_title
                    else R.string.custom_cat_edit_title
                ),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onCancel) {
                Text(stringResource(R.string.chat_cancel))
            }
        }
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(stringResource(R.string.custom_cat_name_label)) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("custom_cat_name_input")
        )
        Text(
            text = stringResource(R.string.custom_cat_icon_label),
            style = MaterialTheme.typography.titleSmall,
            color = cs.primary
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CustomCategory.ICON_KEYS.forEach { key ->
                val selected = iconKey == key
                Surface(
                    onClick = { iconKey = key },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) cs.primaryContainer else cs.surfaceContainerHigh,
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) cs.primary else cs.outlineVariant.copy(alpha = 0.55f)
                    ),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = customCategoryIcon(key),
                            contentDescription = key,
                            tint = if (selected) cs.onPrimaryContainer else cs.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
        OutlinedTextField(
            value = keywordsText,
            onValueChange = { keywordsText = it },
            label = { Text(stringResource(R.string.custom_cat_keywords_label)) },
            supportingText = { Text(stringResource(R.string.custom_cat_comma_hint)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = sendersText,
            onValueChange = { sendersText = it },
            label = { Text(stringResource(R.string.custom_cat_senders_label)) },
            supportingText = { Text(stringResource(R.string.custom_cat_comma_hint)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                val saved = CustomCategory(
                    id = existing?.id ?: UUID.randomUUID().toString(),
                    name = name.trim(),
                    iconKey = iconKey,
                    keywords = CustomCategory.parseList(keywordsText),
                    senders = CustomCategory.parseList(sendersText),
                    convoIds = existing?.convoIds ?: emptySet()
                )
                onSave(saved)
            },
            enabled = name.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("custom_cat_save_button")
        ) {
            Text(stringResource(R.string.chat_auto_delete_save))
        }
    }
}

/** Dialog for assigning or removing one or more conversations from user-created custom categories, with optional inline category creation. */
@Composable
internal fun AssignCustomCategoryDialog(
    conversationId: Long = 0L,
    conversationIds: Set<Long> = if (conversationId > 0L) setOf(conversationId) else emptySet(),
    categories: List<CustomCategory>,
    onToggle: (String) -> Unit,
    onCreateCategory: ((CustomCategory) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    var creatingNew by remember { mutableStateOf(false) }
    val cs = MaterialTheme.colorScheme

    if (creatingNew && onCreateCategory != null) {
        AlertDialog(
            onDismissRequest = { creatingNew = false },
            modifier = Modifier.testTag("create_custom_category_inline_dialog"),
            text = {
                CustomCategoryForm(
                    existing = null,
                    onCancel = { creatingNew = false },
                    onSave = { created ->
                        val enriched = created.copy(convoIds = created.convoIds + conversationIds)
                        onCreateCategory(enriched)
                        creatingNew = false
                    }
                )
            },
            confirmButton = {}
        )
        return
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("assign_custom_category_dialog"),
        title = { Text(stringResource(R.string.custom_cat_assign_title)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (categories.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = cs.surfaceContainerLow,
                        border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Label,
                                contentDescription = null,
                                tint = cs.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = stringResource(R.string.custom_cat_manual_only),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = cs.onSurface
                            )
                        }
                    }
                } else {
                    categories.forEach { cat ->
                        val matchedCount = conversationIds.count { it in cat.convoIds }
                        val state = when {
                            conversationIds.isEmpty() || matchedCount == 0 -> ToggleableState.Off
                            matchedCount == conversationIds.size -> ToggleableState.On
                            else -> ToggleableState.Indeterminate
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (state != ToggleableState.Off) {
                                cs.primaryContainer.copy(alpha = 0.45f)
                            } else {
                                cs.surfaceContainerLow
                            },
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (state != ToggleableState.Off) cs.primary.copy(alpha = 0.55f)
                                else cs.outlineVariant.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onToggle(cat.id) }
                                .testTag("assign_cat_row_${cat.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TriStateCheckbox(state = state, onClick = null)
                                Spacer(Modifier.width(8.dp))
                                Icon(
                                    imageVector = customCategoryIcon(cat.iconKey),
                                    contentDescription = null,
                                    tint = cs.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = cat.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = cs.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                if (onCreateCategory != null) {
                    Spacer(Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = { creatingNew = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("assign_cat_create_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.custom_cat_create_title))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.chat_close))
            }
        }
    )
}
