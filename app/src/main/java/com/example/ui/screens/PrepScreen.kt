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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.data.FieldPrepStatus
import com.example.data.LessonRules
import com.example.data.PrepStep
import com.example.ui.VlpUiState
import com.example.ui.VlpViewModel
import com.example.ui.components.HumanGateCard
import com.example.ui.components.PillTone
import com.example.ui.components.StatusPill
import com.example.ui.components.VlpCard
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.VlpColors

@Composable
fun PrepScreen(
    state: VlpUiState,
    viewModel: VlpViewModel,
    onMakeVideo: (String) -> Unit,
) {
    val c = VlpColors.current
    val ep = state.episodes.firstOrNull { it.compositeKey == state.selectedEpisodeKey }
        ?: state.episodes.firstOrNull()
    var activeProvider by remember { mutableStateOf(state.prefs.aiProvider) }

    val activeStep = remember(ep) {
        when {
            ep == null -> PrepStep.SELECT_OBJECTIVE
            ep.hasVideo -> PrepStep.MAKE_VIDEO
            ep.hasLesson -> PrepStep.REVIEW_MISSING
            else -> PrepStep.PREPARE_CONTENT
        }
    }
    val epSlides = remember(ep?.compositeKey, ep?.slidesJson) {
        if (ep != null) viewModel.decodeSlides(ep) else emptyList()
    }
    val repeatWarning = remember(epSlides) {
        val conceptPoints = epSlides.filter { it.stage == "concept" || it.kind == "steps" }.flatMap { it.rows }
        val exampleItems = epSlides.filter { it.stage == "worked_example" || it.kind == "flow" }.flatMap { it.rows }
        LessonRules.detectRepeatedWorkedExamples(conceptPoints, exampleItems)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 7-step guided preparation bar matching prep.js
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(PrepStep.entries) { step ->
                    val isCurrent = step == activeStep
                    val isDone = step.number < activeStep.number
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = when {
                            isCurrent -> c.accent
                            isDone -> c.successBg
                            else -> c.bgElevated
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                isCurrent -> c.accent
                                isDone -> c.success
                                else -> c.border
                            },
                        ),
                    ) {
                        Text(
                            text = "${step.number}. ${step.label}",
                            style = MaterialTheme.typography.labelMedium,
                            color = when {
                                isCurrent -> c.onAccent
                                isDone -> c.success
                                else -> c.textMuted
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        )
                    }
                }
            }
        }

        // Objective selector strip
        item {
            Text("Syllabus Objective", style = MaterialTheme.typography.titleSmall, color = c.textMuted)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(state.episodes, key = { it.compositeKey }) { item ->
                    FilterChip(
                        selected = ep?.compositeKey == item.compositeKey,
                        onClick = { viewModel.selectEpisode(item.compositeKey) },
                        label = { Text("${item.episodeId} · ${item.unit}", maxLines = 1) },
                    )
                }
            }
        }

        if (ep != null) {
            val fields = viewModel.decodeFieldStatuses(ep)
            item {
                VlpCard {
                    Text(ep.topic, style = MaterialTheme.typography.titleLarge, color = c.text)
                    Text(
                        text = "${ep.seriesKey} / ${ep.episodeId} · Objective ${ep.objectiveId} · Unit weight: ${ep.unitWeight}%",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.sp,
                        color = c.textMuted,
                    )
                    if (ep.syllabusSource.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text("Source: ${ep.syllabusSource}", style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                    }
                }
            }

            if (repeatWarning != null) {
                item {
                    VlpCard(borderColor = c.warning.copy(alpha = 0.6f)) {
                        Text("Worked Example Warning", style = MaterialTheme.typography.titleSmall, color = c.warning)
                        Spacer(Modifier.height(2.dp))
                        Text(repeatWarning, style = MaterialTheme.typography.bodySmall, color = c.text)
                    }
                }
            }

            // AI Explanation Provider Controls matching prep.js renderOllamaControls
            item {
                VlpCard {
                    Text("AI Explanation Drafter", style = MaterialTheme.typography.titleMedium, color = c.text)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Fills only empty or MISSING fields. Your own written text is never overwritten. Drafts stay flagged Needs teacher review.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textMuted,
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(viewModel.aiProviders, key = { it.id }) { p ->
                            FilterChip(
                                selected = activeProvider == p.id,
                                onClick = { activeProvider = p.id },
                                label = { Text(p.label.substringBefore(" (")) },
                            )
                        }
                    }
                    val chosen = viewModel.aiProviders.firstOrNull { it.id == activeProvider }
                    if (chosen != null) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = chosen.detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = c.warning,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                viewModel.autoFillPrepFields(
                                    ep.compositeKey,
                                    chosen?.label?.substringBefore(" (") ?: "Deterministic",
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("prep_autofill_btn"),
                        ) {
                            Text("Draft Missing", maxLines = 1)
                        }
                        Button(
                            onClick = { onMakeVideo(ep.compositeKey) },
                            colors = ButtonDefaults.buttonColors(containerColor = c.accent, contentColor = c.onAccent),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("prep_make_video_btn"),
                        ) {
                            Text("Build & Make Video", maxLines = 1)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { viewModel.cleanOcrNoiseForEpisode(ep.compositeKey) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("prep_clean_ocr_btn"),
                    ) {
                        Text("Clean Trailing OCR Noise", maxLines = 1)
                    }
                }
            }

            // Field Readiness Ledger
            item {
                VlpCard {
                    Text("Field Verification Status", style = MaterialTheme.typography.titleMedium, color = c.text)
                    Spacer(Modifier.height(8.dp))
                    if (fields.isEmpty()) {
                        Text("No prepared fields recorded yet.", style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                    } else {
                        fields.entries.forEachIndexed { idx, (fieldKey, statusKey) ->
                            val meta = FieldPrepStatus.fromKey(statusKey)
                            val tone = when (meta.tone) {
                                "success" -> PillTone.SUCCESS
                                "warning" -> PillTone.WARNING
                                "danger" -> PillTone.DANGER
                                "muted" -> PillTone.MUTED
                                else -> PillTone.INFO
                            }
                            if (idx > 0) HorizontalDivider(color = c.border, modifier = Modifier.padding(vertical = 8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = fieldKey.replace("_", " "),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = c.text,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    StatusPill(meta.label, tone)
                                }
                                if (meta == FieldPrepStatus.NEEDS_REVIEW || meta == FieldPrepStatus.MISSING) {
                                    Spacer(Modifier.width(8.dp))
                                    OutlinedButton(
                                        onClick = { viewModel.markFieldReviewed(ep.compositeKey, fieldKey) },
                                        modifier = Modifier.testTag("prep_mark_reviewed_$fieldKey"),
                                    ) {
                                        Text("Mark OK", maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item { HumanGateCard() }
    }
}
