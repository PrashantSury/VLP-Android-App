package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.TtsSpeaker
import com.example.ui.VlpUiState
import com.example.ui.VlpViewModel
import com.example.ui.components.HumanGateCard
import com.example.ui.components.PillTone
import com.example.ui.components.SlidePreviewCard
import com.example.ui.components.StatusPill
import com.example.ui.components.VlpCard
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.VlpColors
import com.example.ui.theme.findVideoTheme

@Composable
fun ApprovalScreen(
    state: VlpUiState,
    viewModel: VlpViewModel,
    ttsSpeaker: TtsSpeaker,
) {
    val c = VlpColors.current
    val rendered = remember(state.episodes) { state.episodes.filter { it.hasVideo } }
    if (rendered.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().background(c.bg), contentAlignment = Alignment.Center) {
            Text("No rendered videos available. Check the episode output and refresh.", color = c.textMuted)
        }
        return
    }
    val currentIdx = rendered.indexOfFirst { it.compositeKey == state.selectedEpisodeKey }.coerceAtLeast(0)
    val ep = rendered[currentIdx]
    val series = state.seriesList.firstOrNull { it.seriesKey == ep.seriesKey }
    val slides = remember(ep.compositeKey, ep.slidesJson) { viewModel.decodeSlides(ep) }
    val qaChecks = remember(ep.qaChecksJson) { viewModel.decodeQaChecks(ep) }
    val reviewNotes = remember(ep.reviewNotesJson) { viewModel.decodeReviewNotes(ep) }
    var slideIndex by remember(ep.compositeKey) { mutableIntStateOf(0) }
    val speed = state.prefs.playbackSpeed
    val safeSlideIdx = slideIndex.coerceIn(0, (slides.size - 1).coerceAtLeast(0))
    val activeSlide = slides.getOrNull(safeSlideIdx)
    val theme = findVideoTheme(viewModel.resolveEffectiveTheme(ep, series))
    val failedChecks = qaChecks.count { !it.passed }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Prev / Next Episode Bar + Speed Selector matching app.js renderApproval
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = { viewModel.selectEpisode(rendered[(currentIdx - 1).coerceAtLeast(0)].compositeKey) },
                    enabled = currentIdx > 0,
                    modifier = Modifier.weight(1f).testTag("approval_prev_ep"),
                ) {
                    Icon(Icons.Filled.ChevronLeft, contentDescription = null)
                    Text("Prev")
                }
                Text(
                    text = "${currentIdx + 1} / ${rendered.size}",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 12.sp,
                    color = c.textMuted,
                )
                OutlinedButton(
                    onClick = { viewModel.selectEpisode(rendered[(currentIdx + 1).coerceAtMost(rendered.lastIndex)].compositeKey) },
                    enabled = currentIdx < rendered.lastIndex,
                    modifier = Modifier.weight(1f).testTag("approval_next_ep"),
                ) {
                    Text("Next")
                    Icon(Icons.Filled.ChevronRight, contentDescription = null)
                }
            }
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                item {
                    Text("Speed:", style = MaterialTheme.typography.bodySmall, color = c.textMuted, modifier = Modifier.padding(end = 4.dp))
                }
                items(listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)) { rate ->
                    FilterChip(
                        selected = speed == rate,
                        onClick = { viewModel.setPlaybackSpeed(rate) },
                        label = { Text("${rate}x") },
                    )
                }
            }
        }

        // Heading & 16:9 Preview Player
        item {
            Column {
                Text(ep.topic, style = MaterialTheme.typography.titleLarge, color = c.text)
                Text(
                    "${ep.seriesKey} / ${ep.episodeId} · state: ${ep.state} · open review: ${ep.openReview}",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    color = c.textMuted,
                )
            }
            Spacer(Modifier.height(8.dp))
            if (activeSlide != null) {
                SlidePreviewCard(
                    slide = activeSlide,
                    theme = theme,
                    seriesLabel = series?.title ?: ep.seriesKey,
                    slideIndex = safeSlideIdx,
                    slideCount = slides.size,
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${formatClock(activeSlide.startSec)} / ${formatClock(slides.sumOf { it.durationSec })}",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 12.sp,
                        color = c.textMuted,
                    )
                    Row {
                        IconButton(onClick = { ttsSpeaker.speak(activeSlide.narration, ep.language, speed) }) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Speak slide", tint = c.accent)
                        }
                        IconButton(onClick = { ttsSpeaker.stop() }) {
                            Icon(Icons.Filled.Stop, contentDescription = "Stop speech")
                        }
                    }
                }
            }
        }

        // Slide Timeline scrubber chips
        if (slides.isNotEmpty()) {
            item {
                Text("Slide Timeline", style = MaterialTheme.typography.titleSmall, color = c.textMuted)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    itemsIndexed(slides) { idx, slide ->
                        val isSel = idx == safeSlideIdx
                        Surface(
                            onClick = { slideIndex = idx },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSel) c.accent else c.bgElevated,
                            border = BorderStroke(1.dp, if (isSel) c.accent else c.border),
                        ) {
                            Text(
                                text = "${idx + 1}. ${slide.kind} (${formatClock(slide.startSec)})",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSel) c.onAccent else c.text,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
            }
        }

        // QA Checklist
        item {
            VlpCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("QA Checklist", style = MaterialTheme.typography.titleMedium, color = c.text)
                    val tone = when {
                        ep.drift -> PillTone.WARNING
                        qaChecks.isEmpty() -> PillTone.WARNING
                        failedChecks > 0 -> PillTone.DANGER
                        else -> PillTone.SUCCESS
                    }
                    val label = when {
                        ep.drift -> "Stale · run QA again"
                        qaChecks.isEmpty() -> "Report missing"
                        failedChecks > 0 -> "${qaChecks.size - failedChecks}/${qaChecks.size} passed"
                        else -> "Recorded QA passed"
                    }
                    StatusPill(label, tone)
                }
                Spacer(Modifier.height(8.dp))
                qaChecks.forEachIndexed { idx, check ->
                    if (idx > 0) HorizontalDivider(color = c.border, modifier = Modifier.padding(vertical = 6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = check.name.replace("_", " "),
                                style = MaterialTheme.typography.bodySmall,
                                color = c.text,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = check.value,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.sp,
                                color = c.textMuted,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        StatusPill(
                            text = if (check.passed) "PASS" else "FAIL",
                            tone = if (check.passed) PillTone.SUCCESS else PillTone.DANGER,
                        )
                    }
                }
            }
        }

        // Human review summary
        item {
            VlpCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Human Review Summary", style = MaterialTheme.typography.titleMedium, color = c.text)
                    val ready = failedChecks == 0 && !ep.drift && !ep.previewOnly && reviewNotes.isEmpty()
                    StatusPill(
                        text = if (ready) "Ready for signoff" else "Blocked for review",
                        tone = if (ready) PillTone.SUCCESS else PillTone.WARNING,
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text("Captions: present · Rights: confirm before upload", style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                if (reviewNotes.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    reviewNotes.forEach { n ->
                        Text("• $n", style = MaterialTheme.typography.bodySmall, color = c.warning)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("What to do next:", style = MaterialTheme.typography.labelLarge, color = c.text)
                Text("1. Watch the final local MP4 and contact sheet.", style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                Text("2. Confirm reuse rights for source visuals.", style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                Text("3. Run vlp signoff and vlp approve in terminal.", style = MaterialTheme.typography.bodySmall, color = c.textMuted)
            }
        }

        // Mandatory locked HumanGateCard
        item { HumanGateCard() }
    }
}

private fun formatClock(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return "$m:${s.toString().padStart(2, '0')}"
}
