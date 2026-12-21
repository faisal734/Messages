package com.anindra.messages.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.anindra.messages.R
import com.anindra.messages.data.CalendarDayInput
import com.anindra.messages.data.SearchFilters
import java.util.Calendar

/** Visual dialog builder for advanced search operators without forcing users to memorize syntax. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AdvancedSearchDialog(
    initial: SearchFilters.SearchFiltersData,
    onApply: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    var from by remember(initial) { mutableStateOf(initial.from.orEmpty()) }
    var hasAttachment by remember(initial) { mutableStateOf(initial.hasAttachment) }
    var hasLink by remember(initial) { mutableStateOf(initial.hasLink) }
    var direction by remember(initial) { mutableStateOf(initial.direction) }
    var after by remember(initial) { mutableStateOf(initial.after) }
    var before by remember(initial) { mutableStateOf(initial.before) }

    fun daysAgo(days: Int): CalendarDayInput {
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -days) }
        return CalendarDayInput(
            year = cal.get(Calendar.YEAR),
            month1 = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("advanced_search_dialog"),
        icon = { Icon(Icons.Rounded.FilterList, contentDescription = null, tint = cs.primary) },
        title = { Text(stringResource(R.string.search_advanced_title)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = from,
                    onValueChange = { from = it },
                    label = { Text(stringResource(R.string.search_advanced_sender_label)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("advanced_search_sender_input")
                )

                Text(
                    text = stringResource(R.string.search_advanced_content_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = cs.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = hasAttachment,
                        onClick = { hasAttachment = !hasAttachment },
                        label = { Text(stringResource(R.string.search_filter_attachments)) },
                        leadingIcon = { Icon(Icons.Rounded.AttachFile, contentDescription = null) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("advanced_search_attachment_chip")
                    )
                    FilterChip(
                        selected = hasLink,
                        onClick = { hasLink = !hasLink },
                        label = { Text(stringResource(R.string.search_filter_links)) },
                        leadingIcon = { Icon(Icons.Rounded.Link, contentDescription = null) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("advanced_search_link_chip")
                    )
                }

                Text(
                    text = stringResource(R.string.search_advanced_direction_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = cs.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = direction == SearchFilters.Direction.SENT,
                        onClick = {
                            direction = if (direction == SearchFilters.Direction.SENT) null
                            else SearchFilters.Direction.SENT
                        },
                        label = { Text(stringResource(R.string.search_filter_sent)) },
                        leadingIcon = { Icon(Icons.Rounded.NorthEast, contentDescription = null) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("advanced_search_sent_chip")
                    )
                    FilterChip(
                        selected = direction == SearchFilters.Direction.RECEIVED,
                        onClick = {
                            direction = if (direction == SearchFilters.Direction.RECEIVED) null
                            else SearchFilters.Direction.RECEIVED
                        },
                        label = { Text(stringResource(R.string.search_filter_received)) },
                        leadingIcon = { Icon(Icons.Rounded.SouthWest, contentDescription = null) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("advanced_search_received_chip")
                    )
                }

                Text(
                    text = stringResource(R.string.search_advanced_date_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = cs.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val last7 = daysAgo(7)
                    val last30 = daysAgo(30)
                    val last90 = daysAgo(90)
                    FilterChip(
                        selected = after == last7,
                        onClick = {
                            after = if (after == last7) null else last7
                            before = null
                        },
                        label = { Text(stringResource(R.string.search_advanced_last_7d)) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    FilterChip(
                        selected = after == last30,
                        onClick = {
                            after = if (after == last30) null else last30
                            before = null
                        },
                        label = { Text(stringResource(R.string.search_advanced_last_30d)) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    FilterChip(
                        selected = after == last90,
                        onClick = {
                            after = if (after == last90) null else last90
                            before = null
                        },
                        label = { Text(stringResource(R.string.search_advanced_last_90d)) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val built = SearchFilters.buildQuery(
                        plainText = initial.plainText,
                        from = from,
                        hasAttachment = hasAttachment,
                        hasLink = hasLink,
                        direction = direction,
                        after = after,
                        before = before
                    )
                    onApply(built)
                },
                modifier = Modifier.testTag("advanced_search_apply_button")
            ) {
                Text(stringResource(R.string.search_advanced_apply))
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onApply(initial.plainText)
                }
            ) {
                Text(stringResource(R.string.search_advanced_clear))
            }
        }
    )
}
