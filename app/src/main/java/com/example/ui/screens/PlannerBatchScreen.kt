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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PipelineStage
import com.example.ui.VlpUiState
import com.example.ui.VlpViewModel
import com.example.ui.components.MonospaceBadge
import com.example.ui.components.PillTone
import com.example.ui.components.StatTile
import com.example.ui.components.StatusPill
import com.example.ui.components.VlpCard
import com.example.ui.components.stageTone
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.VlpColors

@Composable
fun PlannerBatchScreen(
    state: VlpUiState,
    viewModel: VlpViewModel,
    initialTab: Int = 0,
    onOpenPrep: (String) -> Unit,
) {
    val c = VlpColors.current
    var tab by remember { mutableIntStateOf(initialTab) }
    val selectedKeys = remember { mutableStateListOf<String>() }
    val currentSeries = state.seriesList.firstOrNull { it.seriesKey == state.selectedSeriesKey }
        ?: state.seriesList.firstOrNull()
    val seriesEpisodes = remember(state.episodes, currentSeries?.seriesKey) {
        state.episodes.filter { it.seriesKey == currentSeries?.seriesKey }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg),
    ) {
        TabRow(
            selectedTabIndex = tab,
            containerColor = c.bgSidebar,
            contentColor = c.accent,
        ) {
            listOf("Planner", "Bulk Prep", "Batch History").forEachIndexed { idx, label ->
                Tab(
                    selected = tab == idx,
                    onClick = { tab = idx },
                    text = { Text(label, maxLines = 1) },
                    modifier = Modifier.testTag("batch_tab_$idx"),
                )
            }
        }

        when (tab) {
            0 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(state.seriesList, key = { it.seriesKey }) { s ->
                            FilterChip(
                                selected = s.seriesKey == currentSeries?.seriesKey,
                                onClick = {
                                    viewModel.selectSeries(s.seriesKey)
                                    selectedKeys.clear()
                                },
                                label = { Text(s.title, maxLines = 1) },
                            )
                        }
                    }
                }

                item {
                    VlpCard(padding = 12.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${selectedKeys.size} lessons selected",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = c.text,
                                )
                                Text(
                                    text = "Select objectives below to run unified batch generation.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.textMuted,
                                )
                            }
                            Button(
                                onClick = {
                                    val key = currentSeries?.seriesKey ?: return@Button
                                    viewModel.runBatch(key, selectedKeys.toList())
                                    selectedKeys.clear()
                                    tab = 2
                                },
                                enabled = selectedKeys.isNotEmpty() && !state.isRunningPipeline,
                                colors = ButtonDefaults.buttonColors(containerColor = c.accent, contentColor = c.onAccent),
                                modifier = Modifier.testTag("planner_run_batch_btn"),
                            ) {
                                Text("Run Batch")
                            }
                        }
                    }
                }

                items(seriesEpisodes, key = { it.compositeKey }) { ep ->
                    val checked = selectedKeys.contains(ep.compositeKey)
                    val stage = PipelineStage.fromKey(ep.state)
                    Surface(
                        onClick = {
                            if (checked) selectedKeys.remove(ep.compositeKey) else selectedKeys.add(ep.compositeKey)
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = if (checked) c.warningBg else c.bgElevated,
                        border = BorderStroke(1.dp, if (checked) c.accent else c.border),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { isChecked ->
                                    if (isChecked) {
                                        if (!selectedKeys.contains(ep.compositeKey)) selectedKeys.add(ep.compositeKey)
                                    } else {
                                        selectedKeys.remove(ep.compositeKey)
                                    }
                                },
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ep.topic,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = c.text,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    MonospaceBadge(ep.episodeId)
                                    StatusPill(stage.label, stageTone(stage))
                                    Text("${ep.unitWeight}%", fontFamily = JetBrainsMonoFamily, fontSize = 10.sp, color = c.textMuted)
                                }
                            }
                        }
                    }
                }
            }

            1 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val total = state.episodes.size
                val renderReady = state.episodes.count { it.hasVideo || (it.hasLesson && it.openReview == 0) }
                val needsReview = state.episodes.count { it.openReview > 0 }
                val missing = state.episodes.count { !it.hasLesson }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile("Total", total.toString(), modifier = Modifier.weight(1f))
                        StatTile("Ready", renderReady.toString(), c.success, modifier = Modifier.weight(1f))
                        StatTile("Review", needsReview.toString(), c.warning, modifier = Modifier.weight(1f))
                        StatTile("Missing", missing.toString(), c.danger, modifier = Modifier.weight(1f))
                    }
                }
                item {
                    VlpCard {
                        Text(
                            text = "Blocked objectives are never approved automatically. Tap any objective to inspect missing fields in Lesson Prep.",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textMuted,
                        )
                    }
                }
                items(state.episodes.filter { !it.hasLesson || it.openReview > 0 }, key = { it.compositeKey }) { ep ->
                    Surface(
                        onClick = { onOpenPrep(ep.compositeKey) },
                        shape = RoundedCornerShape(10.dp),
                        color = c.bgElevated,
                        border = BorderStroke(1.dp, c.border),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ep.topic, style = MaterialTheme.typography.titleSmall, color = c.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(ep.compositeKey, fontFamily = JetBrainsMonoFamily, fontSize = 10.sp, color = c.textMuted)
                            }
                            Spacer(Modifier.width(8.dp))
                            StatusPill(
                                text = if (!ep.hasLesson) "Missing content" else "${ep.openReview} review",
                                tone = if (!ep.hasLesson) PillTone.DANGER else PillTone.WARNING,
                            )
                        }
                    }
                }
            }

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (state.batchRuns.isEmpty()) {
                    item {
                        VlpCard {
                            Text("No batches yet. Start a batch in Planner.", color = c.textMuted)
                        }
                    }
                }
                items(state.batchRuns, key = { it.runId }) { run ->
                    VlpCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(run.title, style = MaterialTheme.typography.titleMedium, color = c.text, modifier = Modifier.weight(1f))
                            StatusPill(
                                text = run.status.replaceFirstChar { it.uppercase() },
                                tone = when (run.status) {
                                    "completed" -> PillTone.SUCCESS
                                    "partial" -> PillTone.WARNING
                                    "failed" -> PillTone.DANGER
                                    else -> PillTone.INFO
                                },
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        MonospaceBadge(run.runId)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${run.createdIst} · ${run.totalCount} lessons · Voice: ${run.voice}",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textMuted,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Done ${run.doneCount} · Working ${run.workingCount} · Waiting ${run.waitingCount} · Needs you ${run.needsYouCount} · Failed ${run.failedCount}",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 10.sp,
                            color = c.textMuted,
                        )
                    }
                }
            }
        }
    }
}
