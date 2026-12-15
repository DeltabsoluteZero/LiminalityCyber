package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.WatchlistItemEntity
import com.example.domain.model.PatchStatus
import com.example.domain.model.RootAccessRisk
import com.example.domain.model.SeverityLevel
import com.example.ui.components.CommandBrandHeader
import com.example.ui.components.PatchStatusBadge
import com.example.ui.components.RootAccessBadge
import com.example.ui.components.SeverityBadge
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.NeutralGray
import com.example.ui.theme.OffWhite
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.viewmodel.WatchlistFilter
import com.example.ui.viewmodel.WatchlistViewModel

@Composable
fun WatchlistScreen(
    viewModel: WatchlistViewModel,
    onOpenDossier: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var noteEditingItem by remember { mutableStateOf<WatchlistItemEntity?>(null) }

    noteEditingItem?.let { editing ->
        var draftNote by remember(editing.id) { mutableStateOf(editing.userNote) }
        AlertDialog(
            onDismissRequest = { noteEditingItem = null },
            containerColor = SurfaceCard,
            title = {
                Text(
                    text = "Note — ${editing.id}",
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite
                )
            },
            text = {
                OutlinedTextField(
                    value = draftNote,
                    onValueChange = { draftNote = it },
                    label = { Text(stringResource(R.string.watchlist_notes_label)) },
                    minLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PureWhite,
                        unfocusedBorderColor = BorderSubtle,
                        focusedContainerColor = SurfaceDark,
                        unfocusedContainerColor = SurfaceDark,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite,
                        cursorColor = PureWhite
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateNote(editing.id, draftNote)
                        noteEditingItem = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PureWhite,
                        contentColor = PureBlack
                    )
                ) {
                    Text(stringResource(R.string.watchlist_save_note))
                }
            },
            dismissButton = {
                TextButton(onClick = { noteEditingItem = null }) {
                    Text("Cancel", color = NeutralGray)
                }
            }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PureBlack),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            CommandBrandHeader(
                title = stringResource(R.string.watchlist_title),
                subtitle = stringResource(R.string.watchlist_subtitle).uppercase()
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${uiState.items.size} SAVED ITEM(S)",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeutralGray
                    )
                    OutlinedButton(
                        onClick = { viewModel.refreshAll() },
                        enabled = !uiState.isRefreshing && uiState.items.isNotEmpty(),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("watchlist_refresh_all_button"),
                        border = BorderStroke(1.dp, BorderSubtle)
                    ) {
                        if (uiState.isRefreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = PureWhite
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                        }
                        Text(
                            text = stringResource(R.string.watchlist_refresh_all),
                            style = MaterialTheme.typography.labelMedium,
                            color = PureWhite
                        )
                    }
                }

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WatchlistFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = uiState.selectedFilter == filter,
                            onClick = { viewModel.selectFilter(filter) },
                            label = {
                                Text(
                                    text = filter.label,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PureWhite,
                                selectedLabelColor = PureBlack,
                                containerColor = SurfaceDark,
                                labelColor = NeutralGray
                            ),
                            modifier = Modifier.testTag("watchlist_filter_${filter.name.lowercase()}")
                        )
                    }
                }
            }
        }

        if (!uiState.statusBanner.isNullOrBlank()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.dismissBanner() },
                    color = SurfaceElevated,
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Text(
                        text = uiState.statusBanner.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        if (uiState.items.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SurfaceCard,
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.BookmarkBorder,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(38.dp)
                        )
                        Text(
                            text = stringResource(R.string.watchlist_empty_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite
                        )
                        Text(
                            text = stringResource(R.string.watchlist_empty_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = NeutralGray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(
                items = uiState.items,
                key = { it.id }
            ) { item ->
                WatchlistCard(
                    item = item,
                    onClick = { onOpenDossier(item.id) },
                    onEditNote = { noteEditingItem = item },
                    onRemove = { viewModel.remove(item.id) }
                )
            }
        }
    }
}

@Composable
private fun WatchlistCard(
    item: WatchlistItemEntity,
    onClick: () -> Unit,
    onEditNote: () -> Unit,
    onRemove: () -> Unit
) {
    val patchStatus = PatchStatus.entries.firstOrNull { it.name == item.patchStatus } ?: PatchStatus.UNKNOWN
    val severity = SeverityLevel.entries.firstOrNull { it.name == item.severity } ?: SeverityLevel.UNKNOWN

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("watchlist_item_${item.id}"),
        color = SurfaceCard,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.id,
                    style = MaterialTheme.typography.labelLarge,
                    color = PureWhite
                )
                SeverityBadge(severity = severity, cvssScore = item.cvssScore)
            }

            Text(
                text = "CODENAME · ${item.codename}",
                style = MaterialTheme.typography.labelSmall,
                color = NeutralGray
            )

            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall,
                color = PureWhite,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PatchStatusBadge(status = patchStatus, compact = true)
                if (item.canGrantRoot) {
                    RootAccessBadge(risk = RootAccessRisk.CONFIRMED)
                }
                if (item.fixedVersionsText.isNotBlank()) {
                    Surface(
                        color = SurfaceElevated,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, BorderSubtle)
                    ) {
                        Text(
                            text = "Fix: ${item.fixedVersionsText}",
                            style = MaterialTheme.typography.labelSmall,
                            color = OffWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (item.thingsToAvoidSummary.isNotBlank()) {
                Surface(
                    color = SurfaceDark,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Text(
                        text = "Avoid: ${item.thingsToAvoidSummary.lines().firstOrNull().orEmpty()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = OffWhite,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp)
                    )
                }
            }

            if (item.userNote.isNotBlank()) {
                Text(
                    text = "Note: ${item.userNote}",
                    style = MaterialTheme.typography.bodySmall,
                    color = NeutralGray
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(
                    onClick = onEditNote,
                    modifier = Modifier.testTag("watchlist_note_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.EditNote,
                        contentDescription = "Edit local mitigation note",
                        tint = PureWhite
                    )
                }
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.testTag("watchlist_delete_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Remove from watchlist",
                        tint = NeutralGray
                    )
                }
            }
        }
    }
}
