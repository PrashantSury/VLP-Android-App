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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LessonSlide
import com.example.ui.VlpUiState
import com.example.ui.VlpViewModel
import com.example.ui.components.MonospaceBadge
import com.example.ui.components.PillTone
import com.example.ui.components.SlidePreviewCard
import com.example.ui.components.StatusPill
import com.example.ui.components.VlpCard
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.VideoThemeCatalog
import com.example.ui.theme.VlpColors
import com.example.ui.theme.findVideoTheme

@Composable
fun ChunksQaScreen(
    state: VlpUiState,
    viewModel: VlpViewModel,
) {
    val c = VlpColors.current
    val playable = remember(state.episodes) {
        state.episodes.filter { it.hasVideo || it.hasLesson }
    }
    if (playable.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().background(c.bg), contentAlignment = Alignment.Center) {
            Text("No rendered episodes available.", color = c.textMuted)
        }
        return
    }
    val activeEpisode = playable.firstOrNull { it.compositeKey == state.selectedEpisodeKey } ?: playable.first()
    val series = state.seriesList.firstOrNull { it.seriesKey == activeEpisode.seriesKey }
    val slides = remember(activeEpisode.compositeKey, activeEpisode.slidesJson) {
        viewModel.decodeSlides(activeEpisode)
    }
    var selectedSlideIdx by remember(activeEpisode.compositeKey) { mutableIntStateOf(0) }
    val safeIdx = selectedSlideIdx.coerceIn(0, (slides.size - 1).coerceAtLeast(0))
    val activeSlide = slides.getOrNull(safeIdx)
    val effectiveThemeId = viewModel.resolveEffectiveTheme(activeEpisode, series)
    val activeTheme = findVideoTheme(effectiveThemeId)
    val renderStale = activeEpisode.hasVideo && activeEpisode.renderedTheme.isNotBlank() &&
        activeEpisode.renderedTheme != effectiveThemeId

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Episode picker strip
        item {
            Text("Rendered Episodes", style = MaterialTheme.typography.titleSmall, color = c.textMuted)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(playable, key = { it.compositeKey }) { ep ->
                    FilterChip(
                        selected = ep.compositeKey == activeEpisode.compositeKey,
                        onClick = { viewModel.selectEpisode(ep.compositeKey) },
                        label = { Text("${ep.episodeId} · ${ep.topic.take(18)}", maxLines = 1) },
                    )
                }
            }
        }

        // Inspector Preview
        if (activeSlide != null) {
            item {
                SlidePreviewCard(
                    slide = activeSlide,
                    theme = activeTheme,
                    seriesLabel = series?.title ?: activeEpisode.seriesKey,
                    slideIndex = safeIdx,
                    slideCount = slides.size,
                )
                Spacer(Modifier.height(8.dp))
                VlpCard(padding = 12.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = activeSlide.heading.ifBlank { activeSlide.question.ifBlank { activeSlide.id } },
                            style = MaterialTheme.typography.titleSmall,
                            color = c.text,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        MonospaceBadge("${activeSlide.id} · ${activeSlide.kind} · ${activeSlide.durationSec}s")
                    }
                    if (activeSlide.flags.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text("Layout flags: ${activeSlide.flags.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = c.warning)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = activeSlide.narration.ifBlank { "No recorded narration." },
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textMuted,
                    )
                }
            }
        }

        // Contact sheet cards
        item {
            Text("Contact Sheet (${slides.size} chunks)", style = MaterialTheme.typography.titleMedium, color = c.text)
        }
        itemsIndexed(slides.chunked(2)) { rowIdx, pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                pair.forEachIndexed { colIdx, slide ->
                    val globalIdx = rowIdx * 2 + colIdx
                    val isSel = globalIdx == safeIdx
                    Surface(
                        onClick = { selectedSlideIdx = globalIdx },
                        shape = RoundedCornerShape(10.dp),
                        color = c.bgElevated,
                        border = BorderStroke(if (isSel) 2.dp else 1.dp, if (isSel) c.accent else c.border),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("contact_slide_${slide.id}"),
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            SlidePreviewCard(
                                slide = slide,
                                theme = activeTheme,
                                seriesLabel = "",
                                slideIndex = globalIdx,
                                slideCount = slides.size,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "${globalIdx + 1} · ${slide.heading.ifBlank { slide.question.ifBlank { slide.id } }}",
                                style = MaterialTheme.typography.labelLarge,
                                color = c.text,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${slide.startSec}s · ${slide.status}",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.sp,
                                color = c.textMuted,
                            )
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        // Theme management matching views.js + themes.py precedence
        item {
            VlpCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Theme Management", style = MaterialTheme.typography.titleMedium, color = c.text)
                    if (renderStale) {
                        StatusPill("Stale render · re-render needed", PillTone.WARNING)
                    } else {
                        StatusPill("Synced", PillTone.SUCCESS)
                    }
                }
                Spacer(Modifier.height(4.dp))
                val source = when {
                    activeEpisode.lessonTheme.isNotBlank() -> "lesson"
                    series?.selectedTheme?.isNotBlank() == true -> "series"
                    else -> "default"
                }
                Text(
                    text = "Selected: $effectiveThemeId ($source) · Rendered: ${activeEpisode.renderedTheme.ifBlank { "not recorded" }}",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    color = c.textMuted,
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { viewModel.setSeriesTheme(activeEpisode.seriesKey, effectiveThemeId) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Apply to Series", maxLines = 1)
                    }
                    Button(
                        onClick = { viewModel.setLessonTheme(activeEpisode.compositeKey, "") },
                        colors = ButtonDefaults.buttonColors(containerColor = c.bgHover, contentColor = c.text),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Reset Override", maxLines = 1)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("Registered Theme Gallery (${VideoThemeCatalog.size})", style = MaterialTheme.typography.titleSmall, color = c.textMuted)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(VideoThemeCatalog, key = { it.id }) { theme ->
                        val isSel = theme.id == effectiveThemeId
                        Surface(
                            onClick = { viewModel.setLessonTheme(activeEpisode.compositeKey, theme.id) },
                            shape = RoundedCornerShape(10.dp),
                            color = c.bgSidebar,
                            border = BorderStroke(if (isSel) 2.dp else 1.dp, if (isSel) c.accent else c.border),
                            modifier = Modifier.width(180.dp),
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                SlidePreviewCard(
                                    slide = LessonSlide(
                                        id = "demo",
                                        kind = "hook",
                                        chapter = theme.mode,
                                        heading = theme.label,
                                        subtitle = theme.vibe,
                                    ),
                                    theme = theme,
                                    seriesLabel = "",
                                    slideIndex = 0,
                                    slideCount = 6,
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(theme.accentColor),
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = theme.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = c.text,
                                        maxLines = 1,
                                    )
                                }
                                Text(
                                    text = theme.bestFor,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.textMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
