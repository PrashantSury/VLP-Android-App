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
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.mutableStateOf
import com.example.data.PipelineStage
import com.example.data.VoicePresetCatalog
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
    var inspectedKey by remember { mutableStateOf<String?>(null) }
    val currentSeries = state.seriesList.firstOrNull { it.seriesKey == state.selectedSeriesKey }
        ?: state.seriesList.firstOrNull()
    val seriesEpisodes = remember(state.episodes, currentSeries?.seriesKey) {
        state.episodes.filter { it.seriesKey == currentSeries?.seriesKey }
    }
    val availableVoices = remember(currentSeries?.language) {
        VoicePresetCatalog.forLanguage(currentSeries?.language ?: "mr")
    }
    val activeVoiceId = currentSeries?.voicePreset?.ifBlank { null }
        ?: state.prefs.voicePreset.ifBlank { VoicePresetCatalog.DEFAULT_CLASS4_MR_PRESET }
    val activeVoice = remember(activeVoiceId) { VoicePresetCatalog.findById(activeVoiceId) }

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
                                    inspectedKey = null
                                },
                                label = { Text(s.title, maxLines = 1) },
                            )
                        }
                    }
                }

                // Narrator voice preset selector (commit 4fb59108: defaults Class 4 to Gemini · Kore)
                item {
                    VlpCard(padding = 12.dp) {
                        Text("Batch Narrator Voice", style = MaterialTheme.typography.titleSmall, color = c.text)
                        Text(
                            text = activeVoice?.let {
                                "${it.label} · ${it.description}" +
                                    if (it.requiredEnvKey.isNotBlank()) " (requires ${it.requiredEnvKey})" else ""
                            } ?: activeVoiceId,
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textMuted,
                        )
                        Spacer(Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(availableVoices, key = { it.id }) { vp ->
                                FilterChip(
                                    selected = vp.id == activeVoiceId,
                                    onClick = {
                                        currentSeries?.seriesKey?.let { sKey ->
                                            viewModel.setSeriesVoicePreset(sKey, vp.id)
                                        }
                                    },
                                    label = { Text(vp.label, maxLines = 1) },
                                    modifier = Modifier.testTag("planner_voice_${vp.id}"),
                                )
                            }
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
                                    text = "Voice: ${VoicePresetCatalog.displayNameFor(activeVoiceId)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.textMuted,
                                )
                            }
                            Button(
                                onClick = {
                                    val key = currentSeries?.seriesKey ?: return@Button
                                    viewModel.runBatch(key, selectedKeys.toList(), activeVoiceId)
                                    selectedKeys.clear()
                                    inspectedKey = null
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

                // Multi-unit inspector & single-lesson inspector with "← Back to selected (N)" (commits 919559ae & dfce9426)
                val inspectedEp = inspectedKey?.let { k -> seriesEpisodes.firstOrNull { it.compositeKey == k } }
                val pickedEps = seriesEpisodes.filter { selectedKeys.contains(it.compositeKey) }
                if (inspectedEp != null) {
                    item {
                        VlpCard(borderColor = c.accent.copy(alpha = 0.5f)) {
                            if (selectedKeys.size >= 2) {
                                OutlinedButton(
                                    onClick = { inspectedKey = null },
                                    modifier = Modifier.testTag("planner_back_to_selected_btn"),
                                ) {
                                    Text("← Back to selected (${selectedKeys.size})")
                                }
                                Spacer(Modifier.height(6.dp))
                            }
                            Text(
                                text = "${inspectedEp.episodeId} · ${inspectedEp.topic}",
                                style = MaterialTheme.typography.titleSmall,
                                color = c.text,
                            )
                            Text(
                                text = "${inspectedEp.unit} · ${inspectedEp.unitWeight}% weight · state: ${inspectedEp.state}",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.sp,
                                color = c.textMuted,
                            )
                            if (inspectedEp.subtopic.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(inspectedEp.subtopic, style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { onOpenPrep(inspectedEp.compositeKey) },
                                modifier = Modifier.testTag("planner_open_prep_btn"),
                            ) {
                                Text("Open in Lesson Prep")
                            }
                        }
                    }
                } else if (pickedEps.size >= 2) {
                    item {
                        VlpCard(borderColor = c.accent.copy(alpha = 0.45f)) {
                            Text(
                                text = "Selected units (${pickedEps.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = c.text,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Tap any unit below to inspect details or prepare missing fields.",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.textMuted,
                            )
                            Spacer(Modifier.height(6.dp))
                            pickedEps.forEach { p ->
                                Surface(
                                    onClick = { inspectedKey = p.compositeKey },
                                    shape = RoundedCornerShape(8.dp),
                                    color = c.bgHover,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "${p.episodeId} · ${p.topic}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = c.text,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Inspect",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = c.accent,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                items(seriesEpisodes, key = { it.compositeKey }) { ep ->
                    val checked = selectedKeys.contains(ep.compositeKey)
                    val stage = PipelineStage.fromKey(ep.state)
                    Surface(
                        onClick = {
                            inspectedKey = ep.compositeKey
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
                                        if (inspectedKey == ep.compositeKey) inspectedKey = null
                                    }
                                    if (selectedKeys.size >= 2) inspectedKey = null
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
