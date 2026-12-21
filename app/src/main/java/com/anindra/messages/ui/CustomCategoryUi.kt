package com.anindra.messages.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.res.stringResource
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

/** Form for creating or editing a custom inbox category inside a modal bottom sheet. */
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
            color = MaterialTheme.colorScheme.primary
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CustomCategory.ICON_KEYS.forEach { key ->
                FilterChip(
                    selected = iconKey == key,
                    onClick = { iconKey = key },
                    label = {},
                    leadingIcon = {
                        Icon(
                            imageVector = customCategoryIcon(key),
                            contentDescription = key,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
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

/** Dialog for assigning or removing a conversation from user-created custom categories. */
@Composable
internal fun AssignCustomCategoryDialog(
    conversationId: Long,
    categories: List<CustomCategory>,
    onToggle: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("assign_custom_category_dialog"),
        title = { Text(stringResource(R.string.custom_cat_assign_title)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                categories.forEach { cat ->
                    val checked = conversationId in cat.convoIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onToggle(cat.id) }
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = checked, onCheckedChange = null)
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = customCategoryIcon(cat.iconKey),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = cat.name,
                            style = MaterialTheme.typography.bodyLarge
                        )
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
