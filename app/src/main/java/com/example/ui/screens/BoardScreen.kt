package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EpisodeEntity
import com.example.data.PipelineStage
import com.example.data.deriveEpisodeStatus
import com.example.ui.VlpUiState
import com.example.ui.VlpViewModel
import com.example.ui.components.MonospaceBadge
import com.example.ui.components.PillTone
import com.example.ui.components.StageTrackDots
import com.example.ui.components.StatTile
import com.example.ui.components.StatusPill
import com.example.ui.components.VlpCard
import com.example.ui.components.stageTone
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.VlpColors

@Composable
fun BoardScreen(
    state: VlpUiState,
    viewModel: VlpViewModel,
    onOpenApproval: (String) -> Unit,
    onOpenChunks: (String) -> Unit,
) {
    val c = VlpColors.current
    var inspectingEpisode by remember { mutableStateOf<EpisodeEntity?>(null) }

    val filtered = remember(state.episodes, state.boardSeriesFilter, state.boardStageFilter, state.boardQuery) {
        val q = state.boardQuery.trim().lowercase()
        state.episodes.filter { ep ->
            (state.boardSeriesFilter.isBlank() || ep.seriesKey == state.boardSeriesFilter) &&
                (state.boardStageFilter.isBlank() || ep.state == state.boardStageFilter) &&
                (q.isEmpty() || ep.topic.lowercase().contains(q) || ep.episodeId.lowercase().contains(q) ||
                    ep.seriesKey.lowercase().contains(q) || ep.language.lowercase().contains(q))
        }.sortedWith(compareBy({ PipelineStage.entries.indexOf(PipelineStage.fromKey(it.state)) }, { it.seriesKey }, { it.episodeId }))
    }

    val total = filtered.size
    val qaPassed = filtered.count { it.state == PipelineStage.QA_PASSED.key }
    val approved = filtered.count { it.state == PipelineStage.APPROVED.key }
    val uploaded = filtered.count { it.state == PipelineStage.UPLOADED.key }
    val inProgress = total - qaPassed - approved - uploaded

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Stats strip matching board.js
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { StatTile("Total", total.toString(), modifier = Modifier.width(96.dp)) }
                item { StatTile("In progress", inProgress.toString(), c.info, modifier = Modifier.width(110.dp)) }
                item { StatTile("QA passed", qaPassed.toString(), c.success, modifier = Modifier.width(106.dp)) }
                item { StatTile("Approved", approved.toString(), c.success, modifier = Modifier.width(102.dp)) }
                item { StatTile("Uploaded", uploaded.toString(), c.accent, modifier = Modifier.width(102.dp)) }
            }
        }

        // Search & filters card
        item {
            VlpCard(padding = 12.dp) {
                OutlinedTextField(
                    value = state.boardQuery,
                    onValueChange = { viewModel.setBoardFilters(query = it) },
                    placeholder = { Text("Search title, ID, series or language") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search board") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("board_search_input"),
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = state.boardSeriesFilter.isBlank(),
                            onClick = { viewModel.setBoardFilters(series = "") },
                            label = { Text("All series") },
                        )
                    }
                    items(state.seriesList, key = { it.seriesKey }) { series ->
                        FilterChip(
                            selected = state.boardSeriesFilter == series.seriesKey,
                            onClick = { viewModel.setBoardFilters(series = series.seriesKey) },
                            label = { Text(series.title, maxLines = 1) },
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = state.boardStageFilter.isBlank(),
                            onClick = { viewModel.setBoardFilters(stage = "") },
                            label = { Text("All stages") },
                        )
                    }
                    items(PipelineStage.entries) { st ->
                        FilterChip(
                            selected = state.boardStageFilter == st.key,
                            onClick = { viewModel.setBoardFilters(stage = st.key) },
                            label = { Text(st.label, maxLines = 1) },
                        )
                    }
                }
                if (state.boardQuery.isNotBlank() || state.boardSeriesFilter.isNotBlank() || state.boardStageFilter.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    TextButton(
                        onClick = { viewModel.clearBoardFilters() },
                        modifier = Modifier.testTag("board_clear_filters"),
                    ) {
                        Text("Clear filters")
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                VlpCard {
                    Text(
                        text = "No matches. Try Clear filters.",
                        color = c.textMuted,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }

        items(filtered, key = { it.compositeKey }) { ep ->
            val stage = PipelineStage.fromKey(ep.state)
            val (derived, _) = deriveEpisodeStatus(
                stage = stage,
                hasLesson = ep.hasLesson,
                openReview = ep.openReview,
                drift = ep.drift,
                previewOnly = ep.previewOnly,
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = c.bgElevated,
                border = BorderStroke(1.dp, c.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("board_row_${ep.episodeId}"),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ep.topic,
                                style = MaterialTheme.typography.titleSmall,
                                color = c.text,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${ep.seriesKey} / ${ep.episodeId} · ${ep.language.uppercase()}",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.sp,
                                color = c.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        StatusPill(text = derived, tone = stageTone(stage))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StageTrackDots(currentStage = stage)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (ep.openReview > 0) {
                                StatusPill("${ep.openReview} open", PillTone.WARNING)
                            }
                            if (ep.drift) {
                                StatusPill("DRIFT", PillTone.DANGER)
                            }
                            MonospaceBadge(ep.contentHash.take(8).ifBlank { "—" })
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { inspectingEpisode = ep },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Details", maxLines = 1)
                        }
                        if (ep.hasVideo) {
                            OutlinedButton(
                                onClick = { onOpenApproval(ep.compositeKey) },
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("Preview", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { onOpenChunks(ep.compositeKey) },
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("Chunks", maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }

    inspectingEpisode?.let { ep ->
        EpisodeDetailsDialog(
            ep = ep,
            viewModel = viewModel,
            onDismiss = { inspectingEpisode = null },
        )
    }
}

@Composable
private fun EpisodeDetailsDialog(
    ep: EpisodeEntity,
    viewModel: VlpViewModel,
    onDismiss: () -> Unit,
) {
    val c = VlpColors.current
    val history = remember(ep.historyJson) { viewModel.decodeHistory(ep) }
    val reviewNotes = remember(ep.reviewNotesJson) { viewModel.decodeReviewNotes(ep) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(ep.topic, style = MaterialTheme.typography.titleMedium)
                Text(
                    ep.compositeKey,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    color = c.textMuted,
                )
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    Text(
                        text = if (ep.drift) "Lesson changed since scripting (drift detected)." else "Lesson matches recorded hash.",
                        color = if (ep.drift) c.danger else c.success,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                item {
                    Text("Metadata", style = MaterialTheme.typography.labelLarge, color = c.textMuted)
                    Text("Stage: ${ep.state} · Unit: ${ep.unit} (${ep.unitWeight}%)", style = MaterialTheme.typography.bodySmall)
                    Text("Hash: ${ep.contentHash.ifBlank { "none" }}", fontFamily = JetBrainsMonoFamily, fontSize = 11.sp)
                    if (ep.syllabusSource.isNotBlank()) {
                        Text("Syllabus: ${ep.syllabusSource}", style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (reviewNotes.isNotEmpty()) {
                    item {
                        Text("Open review items (${reviewNotes.size})", style = MaterialTheme.typography.labelLarge, color = c.warning)
                        reviewNotes.forEach { n ->
                            Text("• $n", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                item {
                    Text("State history", style = MaterialTheme.typography.labelLarge, color = c.textMuted)
                    if (history.isEmpty()) {
                        Text("No transitions recorded.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        history.reversed().forEach { t ->
                            Text(
                                "${t.at} · ${t.from ?: "New"} → ${t.to}${if (t.note.isNotBlank()) " (${t.note})" else ""}",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.sp,
                                color = c.textMuted,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}
