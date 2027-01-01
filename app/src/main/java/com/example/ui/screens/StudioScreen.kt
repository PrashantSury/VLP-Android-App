package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.ui.platform.LocalContext
import com.example.VlpApplication
import com.example.media.ExportedVideoResult
import com.example.media.SlideVideoExporter
import com.example.ui.components.FluentIconPickerDialog
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.R
import com.example.audio.TtsSpeaker
import com.example.data.EpisodeEntity
import com.example.data.LessonSlide
import com.example.data.PipelineStage
import com.example.data.SeriesEntity
import com.example.data.deriveEpisodeStatus
import com.example.ui.VlpUiState
import com.example.ui.VlpViewModel
import com.example.ui.components.HumanGateCard
import com.example.ui.components.MonospaceBadge
import com.example.ui.components.PillTone
import com.example.ui.components.ProgressRing
import com.example.ui.components.SlidePreviewCard
import com.example.ui.components.StatusPill
import com.example.ui.components.VlpCard
import com.example.ui.components.stageTone
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.VideoThemeCatalog
import com.example.ui.theme.VlpColors
import com.example.ui.theme.findVideoTheme
import kotlinx.coroutines.delay

@Composable
fun StudioScreen(
    state: VlpUiState,
    viewModel: VlpViewModel,
    ttsSpeaker: TtsSpeaker,
    onOpenPrep: (String) -> Unit,
    onOpenApproval: (String) -> Unit,
) {
    val c = VlpColors.current
    val currentSeries = state.seriesList.firstOrNull { it.seriesKey == state.selectedSeriesKey }
        ?: state.seriesList.firstOrNull()
    val seriesEpisodes = remember(state.episodes, currentSeries?.seriesKey) {
        state.episodes.filter { it.seriesKey == currentSeries?.seriesKey }
    }
    val currentEpisode = state.episodes.firstOrNull { it.compositeKey == state.selectedEpisodeKey }
        ?: seriesEpisodes.firstOrNull()

    var showNewSeriesDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg),
    ) {
        // 3-Stage Stepper matching studio.js
        StudioStepper(
            stage = state.studioStage,
            onSelectStage = { viewModel.setStudioStage(it) },
            modifier = Modifier
                .fillMaxWidth()
                .background(c.bgSidebar)
                .padding(horizontal = 12.dp, vertical = 8.dp),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(c.border),
        )

        when (state.studioStage) {
            1 -> StudioStage1Select(
                state = state,
                currentSeries = currentSeries,
                seriesEpisodes = seriesEpisodes,
                currentEpisode = currentEpisode,
                onSelectSeries = { viewModel.selectSeries(it) },
                onSelectEpisode = { viewModel.selectEpisode(it) },
                onOpenTopic = { ep ->
                    viewModel.selectEpisode(ep.compositeKey)
                    if (ep.hasVideo) {
                        viewModel.setStudioStage(2)
                    } else {
                        viewModel.runPipelineForEpisode(ep.compositeKey)
                    }
                },
                onNewSeriesClick = { showNewSeriesDialog = true },
                onOpenPrep = onOpenPrep,
            )

            2 -> StudioStage2Preview(
                series = currentSeries,
                episode = currentEpisode,
                state = state,
                viewModel = viewModel,
                ttsSpeaker = ttsSpeaker,
                onGoStage3 = { viewModel.setStudioStage(3) },
                onBackStage1 = { viewModel.setStudioStage(1) },
            )

            else -> StudioStage3Publish(
                series = currentSeries,
                episode = currentEpisode,
                viewModel = viewModel,
                onOpenApproval = onOpenApproval,
                onBackStage2 = { viewModel.setStudioStage(2) },
            )
        }
    }

    if (showNewSeriesDialog) {
        NewSeriesDialog(
            onDismiss = { showNewSeriesDialog = false },
            onCreate = { title, exam, level, subject, lang ->
                viewModel.createNewSeries(title, exam, level, subject, lang)
                showNewSeriesDialog = false
            },
        )
    }
}

@Composable
private fun StudioStepper(
    stage: Int,
    onSelectStage: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val steps = listOf(1 to "Select", 2 to "Preview", 3 to "Publish")
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        steps.forEachIndexed { idx, (num, label) ->
            val c = VlpColors.current
            val isActive = stage == num
            val isDone = stage > num
            Surface(
                onClick = { onSelectStage(num) },
                shape = RoundedCornerShape(999.dp),
                color = when {
                    isActive -> c.accent
                    isDone -> c.successBg
                    else -> c.bgElevated
                },
                border = BorderStroke(
                    1.dp,
                    when {
                        isActive -> c.accent
                        isDone -> c.success
                        else -> c.borderStrong
                    },
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("studio_step_$num"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isActive -> c.onAccent.copy(alpha = 0.2f)
                                    isDone -> c.success
                                    else -> c.bgHover
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isDone) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = c.bg,
                                modifier = Modifier.size(12.dp),
                            )
                        } else {
                            Text(
                                text = num.toString(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isActive) c.onAccent else c.textMuted,
                            )
                        }
                    }
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "$num. $label",
                        style = MaterialTheme.typography.labelLarge,
                        color = when {
                            isActive -> c.onAccent
                            isDone -> c.success
                            else -> c.textMuted
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (idx < steps.lastIndex) {
                Box(
                    modifier = Modifier
                        .width(10.dp)
                        .height(2.dp)
                        .background(if (stage > num) c.success else c.borderStrong),
                )
            }
        }
    }
}

@Composable
private fun StudioStage1Select(
    state: VlpUiState,
    currentSeries: SeriesEntity?,
    seriesEpisodes: List<EpisodeEntity>,
    currentEpisode: EpisodeEntity?,
    onSelectSeries: (String) -> Unit,
    onSelectEpisode: (String) -> Unit,
    onOpenTopic: (EpisodeEntity) -> Unit,
    onNewSeriesClick: () -> Unit,
    onOpenPrep: (String) -> Unit,
) {
    val c = VlpColors.current
    var search by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("all") }

    val filteredTopics = remember(seriesEpisodes, search, filter) {
        seriesEpisodes.filter { ep ->
            val matchFilter = when (filter) {
                "rendered" -> ep.hasVideo
                "ready" -> ep.hasLesson && !ep.hasVideo
                "not_started" -> !ep.hasLesson && !ep.hasVideo
                else -> true
            }
            val q = search.trim().lowercase()
            val matchSearch = q.isEmpty() ||
                ep.topic.lowercase().contains(q) ||
                ep.unit.lowercase().contains(q) ||
                ep.episodeId.lowercase().contains(q)
            matchFilter && matchSearch
        }
    }

    val renderedCount = seriesEpisodes.count { it.hasVideo }
    val readyCount = seriesEpisodes.count { it.hasLesson && !it.hasVideo }
    val notStartedCount = seriesEpisodes.count { !it.hasLesson && !it.hasVideo }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Editorial dark hero card with bundled artwork
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, c.borderStrong, RoundedCornerShape(12.dp)),
            ) {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_studio_hero_1798688373613)
                } else {
                    null
                }
                AsyncImage(
                    model = R.drawable.img_studio_hero_1798688373613,
                    contentDescription = stringResource(R.string.cd_hero_banner),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xD90E0D0C), Color(0x8811151D)),
                            ),
                        ),
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatusPill(
                            text = "${state.seriesList.size} SERIES · ${state.episodes.size} LESSONS",
                            tone = PillTone.WARNING,
                        )
                        StatusPill(
                            text = "ChaiCode Hybrid",
                            tone = PillTone.INFO,
                        )
                    }
                    Column {
                        Text(
                            text = "Select concept → Generate → Review",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color(0xFFFFF7EB),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Automated educational video pipeline with terminal-only human signoff.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFCFC7BF),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // Educational Series section header + horizontal cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Educational Series", style = MaterialTheme.typography.titleLarge, color = c.text)
                    Text(
                        "Tap a series to inspect its syllabus queue",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textMuted,
                    )
                }
                Button(
                    onClick = onNewSeriesClick,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = c.accent,
                        contentColor = c.onAccent,
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("studio_new_series_btn"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("New Series")
                }
            }
        }

        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(state.seriesList, key = { it.seriesKey }) { series ->
                    val eps = state.episodes.filter { it.seriesKey == series.seriesKey }
                    val done = eps.count { it.hasVideo }
                    val isSelected = currentSeries?.seriesKey == series.seriesKey
                    Surface(
                        onClick = { onSelectSeries(series.seriesKey) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) c.warningBg else c.bgElevated,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) c.accent else c.border,
                        ),
                        modifier = Modifier
                            .width(220.dp)
                            .testTag("series_card_${series.seriesKey}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ProgressRing(done = done, total = eps.size, size = 42.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = series.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = c.text,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "$done/${eps.size} rendered · ${series.languageLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.textMuted,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Topic Queue search + filters
        item {
            VlpCard(padding = 12.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = currentSeries?.title ?: "Topic Queue",
                        style = MaterialTheme.typography.titleMedium,
                        color = c.text,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${filteredTopics.size} / ${seriesEpisodes.size}",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp,
                        color = c.textMuted,
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search topics, units, or IDs…") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.cd_search)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("studio_topic_search"),
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val chips = listOf(
                        Triple("all", "All", seriesEpisodes.size),
                        Triple("rendered", "Rendered", renderedCount),
                        Triple("ready", "Ready", readyCount),
                        Triple("not_started", "Not started", notStartedCount),
                    )
                    items(chips) { (key, label, count) ->
                        FilterChip(
                            selected = filter == key,
                            onClick = { filter = key },
                            label = { Text("$label $count", maxLines = 1) },
                            modifier = Modifier.testTag("topic_filter_$key"),
                        )
                    }
                }
            }
        }

        // Topic rows
        items(filteredTopics, key = { it.compositeKey }) { ep ->
            val isSelected = currentEpisode?.compositeKey == ep.compositeKey
            val stage = PipelineStage.fromKey(ep.state)
            val (statusLabel, _) = deriveEpisodeStatus(
                stage = stage,
                hasLesson = ep.hasLesson,
                openReview = ep.openReview,
                drift = ep.drift,
                previewOnly = ep.previewOnly,
            )
            Surface(
                onClick = { onSelectEpisode(ep.compositeKey) },
                shape = RoundedCornerShape(10.dp),
                color = if (isSelected) c.bgHover else c.bgElevated,
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) c.accent else c.border,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("topic_row_${ep.episodeId}"),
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
                            Spacer(Modifier.height(4.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                MonospaceBadge(ep.episodeId)
                                StatusPill(
                                    text = statusLabel,
                                    tone = stageTone(stage),
                                )
                                if (ep.unit.isNotBlank()) {
                                    Text(
                                        text = ep.unit,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = c.textMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = { onOpenPrep(ep.compositeKey) },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("topic_prep_btn_${ep.episodeId}"),
                        ) {
                            Text("Prep", maxLines = 1)
                        }
                        Button(
                            onClick = { onOpenTopic(ep) },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (ep.hasVideo) c.bgElevated else c.accent,
                                contentColor = if (ep.hasVideo) c.text else c.onAccent,
                            ),
                            border = if (ep.hasVideo) BorderStroke(1.dp, c.borderStrong) else null,
                            modifier = Modifier
                                .weight(1.3f)
                                .testTag("topic_run_btn_${ep.episodeId}"),
                        ) {
                            Text(if (ep.hasVideo) "Open Preview" else "Generate", maxLines = 1)
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioStage2Preview(
    series: SeriesEntity?,
    episode: EpisodeEntity?,
    state: VlpUiState,
    viewModel: VlpViewModel,
    ttsSpeaker: TtsSpeaker,
    onGoStage3: () -> Unit,
    onBackStage1: () -> Unit,
) {
    val c = VlpColors.current
    if (episode == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Select a lesson from Step 1 first.", color = c.textMuted)
        }
        return
    }

    val slides = remember(episode.compositeKey, episode.slidesJson) {
        viewModel.decodeSlides(episode)
    }
    var slideIndex by remember(episode.compositeKey) { mutableIntStateOf(0) }
    val safeIndex = slideIndex.coerceIn(0, (slides.size - 1).coerceAtLeast(0))
    val activeSlide = slides.getOrNull(safeIndex)
    var revealAnswer by remember(safeIndex) { mutableStateOf(true) }
    var isPlaying by remember(episode.compositeKey) { mutableStateOf(false) }
    var editingSlide by remember { mutableStateOf<LessonSlide?>(null) }

    val effectiveThemeId = viewModel.resolveEffectiveTheme(episode, series)
    val videoTheme = findVideoTheme(effectiveThemeId)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isExporting by remember { mutableStateOf(false) }
    var exportLabel by remember { mutableStateOf("") }
    var exportProgress by remember { mutableFloatStateOf(0f) }
    var exportedResult by remember(episode.compositeKey) { mutableStateOf<ExportedVideoResult?>(null) }
    var exportError by remember(episode.compositeKey) { mutableStateOf<String?>(null) }

    LaunchedEffect(isPlaying, safeIndex, slides.size) {
        if (isPlaying && slides.isNotEmpty()) {
            delay(3200)
            if (safeIndex < slides.lastIndex) {
                slideIndex = safeIndex + 1
            } else {
                isPlaying = false
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = episode.topic,
                        style = MaterialTheme.typography.titleLarge,
                        color = c.text,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${episode.seriesKey} / ${episode.episodeId} · Theme: ${videoTheme.label}",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp,
                        color = c.textMuted,
                    )
                }
                if (episode.drift) {
                    StatusPill("Drift · Re-render", PillTone.DANGER)
                }
            }
        }

        // Running pipeline indicator
        item {
            AnimatedVisibility(visible = state.isRunningPipeline) {
                VlpCard(borderColor = c.accent) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = c.accent,
                            strokeWidth = 2.5.dp,
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = state.pipelineProgressLabel.ifBlank { "Running unified VLP pipeline…" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.text,
                        )
                    }
                }
            }
        }

        // 16:9 Live Slide Whiteboard Preview
        item {
            if (activeSlide != null) {
                SlidePreviewCard(
                    slide = activeSlide,
                    theme = videoTheme,
                    seriesLabel = series?.title ?: episode.seriesKey,
                    slideIndex = safeIndex,
                    slideCount = slides.size,
                    revealAnswer = revealAnswer,
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(c.bgElevated)
                        .border(1.dp, c.border, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No slides drafted yet.", color = c.textMuted)
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { viewModel.runPipelineForEpisode(episode.compositeKey) },
                            colors = ButtonDefaults.buttonColors(containerColor = c.accent, contentColor = c.onAccent),
                        ) {
                            Text("Generate Lesson Slides")
                        }
                    }
                }
            }
        }

        // Playback + TTS + Edit controls
        if (activeSlide != null) {
            item {
                VlpCard(padding = 10.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    isPlaying = false
                                    slideIndex = (safeIndex - 1).coerceAtLeast(0)
                                },
                                enabled = safeIndex > 0,
                                modifier = Modifier.testTag("slide_prev_btn"),
                            ) {
                                Icon(Icons.Filled.SkipPrevious, contentDescription = stringResource(R.string.cd_prev_slide))
                            }
                            IconButton(
                                onClick = { isPlaying = !isPlaying },
                                modifier = Modifier.testTag("slide_play_btn"),
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = stringResource(R.string.cd_play_pause),
                                    tint = c.accent,
                                )
                            }
                            IconButton(
                                onClick = {
                                    isPlaying = false
                                    slideIndex = (safeIndex + 1).coerceAtMost(slides.lastIndex)
                                },
                                enabled = safeIndex < slides.lastIndex,
                                modifier = Modifier.testTag("slide_next_btn"),
                            ) {
                                Icon(Icons.Filled.SkipNext, contentDescription = stringResource(R.string.cd_next_slide))
                            }
                            Text(
                                text = "${safeIndex + 1}/${slides.size}",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.sp,
                                color = c.textMuted,
                            )
                        }
                        Row {
                            IconButton(
                                onClick = { revealAnswer = !revealAnswer },
                                modifier = Modifier.testTag("slide_reveal_toggle"),
                            ) {
                                Icon(
                                    imageVector = if (revealAnswer) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                    contentDescription = "Toggle MCQ answer reveal",
                                )
                            }
                            IconButton(
                                onClick = { ttsSpeaker.speak(activeSlide.narration, episode.language, state.prefs.playbackSpeed) },
                                modifier = Modifier.testTag("slide_tts_speak_btn"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = stringResource(R.string.cd_tts_speak),
                                    tint = c.accent,
                                )
                            }
                            IconButton(
                                onClick = { ttsSpeaker.stop() },
                                modifier = Modifier.testTag("slide_tts_stop_btn"),
                            ) {
                                Icon(Icons.Filled.Stop, contentDescription = stringResource(R.string.cd_tts_stop))
                            }
                            IconButton(
                                onClick = { editingSlide = activeSlide },
                                modifier = Modifier.testTag("slide_edit_btn"),
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit slide")
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Narration: ${activeSlide.narration}",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textMuted,
                    )
                }
            }
        }

        // Slide Theme quick-switcher strip
        item {
            Text("Slide Theme Preview", style = MaterialTheme.typography.titleSmall, color = c.textMuted)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(VideoThemeCatalog, key = { it.id }) { theme ->
                    val selected = theme.id == effectiveThemeId
                    Surface(
                        onClick = { viewModel.setLessonTheme(episode.compositeKey, theme.id) },
                        shape = RoundedCornerShape(8.dp),
                        color = theme.bgTop,
                        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) c.accent else theme.cardStroke),
                        modifier = Modifier.testTag("theme_chip_${theme.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(theme.accentColor),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = theme.label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = theme.headColor,
                            )
                        }
                    }
                }
            }
        }

        // Unified pipeline steps status
        item {
            val steps = listOf(
                "1. Resolve syllabus objective & sources" to true,
                "2. Compose teaching slides & worked examples" to episode.hasLesson,
                "3. Verify Marathi spoken-number & MCQ rules" to episode.hasLesson,
                "4. Render visual chunks (${videoTheme.id})" to episode.hasVideo,
                "5. Automated QA checks" to (episode.state in setOf("qa_passed", "approved", "uploaded")),
                "6. Human terminal signoff & publish" to (episode.state in setOf("approved", "uploaded")),
            )
            VlpCard {
                Text("Unified Pipeline Status", style = MaterialTheme.typography.titleMedium, color = c.text)
                Spacer(Modifier.height(8.dp))
                steps.forEach { (label, done) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = if (done) c.success else c.textSubtle,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (done) c.text else c.textMuted,
                        )
                    }
                }
            }
        }

        // Real On-Device H.264 + AAC MP4 Export Card
        item {
            VlpCard(borderColor = c.accent.copy(alpha = 0.45f)) {
                Text("On-Device MP4 Export", style = MaterialTheme.typography.titleMedium, color = c.text)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Renders 1280×720 H.264 slides with Mukta Devanagari typography, Fluent icons, and offline TextToSpeech audio.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted,
                )
                Spacer(Modifier.height(8.dp))
                if (isExporting) {
                    Text(exportLabel, style = MaterialTheme.typography.bodySmall, color = c.accent)
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { exportProgress.coerceIn(0f, 1f) },
                        color = c.accent,
                        trackColor = c.borderStrong,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                }
                exportError?.let { err ->
                    Text(err, style = MaterialTheme.typography.bodySmall, color = c.danger)
                    Spacer(Modifier.height(6.dp))
                }
                exportedResult?.let { res ->
                    Text(
                        text = "Saved MP4 · ${res.width}×${res.height} · ${res.durationSec}s · ${if (res.hasAudio) "AAC audio" else "silent fallback"} · ${(res.file.length() / 1024)} KB",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.sp,
                        color = c.success,
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { SlideVideoExporter.openOrShareMp4(context, res.file, share = false) },
                            modifier = Modifier.weight(1f).testTag("mp4_open_btn"),
                        ) { Text("Open Video") }
                        OutlinedButton(
                            onClick = { SlideVideoExporter.openOrShareMp4(context, res.file, share = true) },
                            modifier = Modifier.weight(1f).testTag("mp4_share_btn"),
                        ) { Text("Share MP4") }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                Button(
                    onClick = {
                        val atlas = (context.applicationContext as? VlpApplication)?.iconAtlas ?: return@Button
                        scope.launch {
                            isExporting = true
                            exportError = null
                            exportProgress = 0.02f
                            exportLabel = "Preparing export…"
                            runCatching {
                                SlideVideoExporter.exportLessonMp4(
                                    context = context,
                                    seriesKey = episode.seriesKey,
                                    episodeId = episode.episodeId,
                                    seriesLabel = series?.title ?: episode.seriesKey,
                                    languageCode = episode.language,
                                    slides = slides,
                                    theme = videoTheme,
                                    iconAtlas = atlas,
                                    playbackSpeed = state.prefs.playbackSpeed,
                                    includeAudio = true,
                                    onProgress = { label, frac ->
                                        exportLabel = label
                                        exportProgress = frac
                                    },
                                )
                            }.onSuccess { result ->
                                exportedResult = result
                            }.onFailure { err ->
                                exportError = "Export failed: ${err.message ?: "unknown error"}"
                            }
                            isExporting = false
                        }
                    },
                    enabled = !isExporting && slides.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = c.accent, contentColor = c.onAccent),
                    modifier = Modifier.fillMaxWidth().testTag("studio_export_mp4_btn"),
                ) {
                    Text(if (isExporting) "Exporting MP4…" else "Export Real MP4 Video")
                }
            }
        }

        // Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onBackStage1,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Back")
                }
                OutlinedButton(
                    onClick = { viewModel.runPipelineForEpisode(episode.compositeKey, effectiveThemeId) },
                    enabled = !state.isRunningPipeline,
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("studio_regenerate_btn"),
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Regenerate")
                }
                Button(
                    onClick = onGoStage3,
                    colors = ButtonDefaults.buttonColors(containerColor = c.accent, contentColor = c.onAccent),
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("studio_to_publish_btn"),
                ) {
                    Text("Review")
                }
            }
        }
    }

    editingSlide?.let { slide ->
        EditSlideDialog(
            slide = slide,
            onDismiss = { editingSlide = null },
            onSave = { updated ->
                viewModel.saveSlideEdit(episode.compositeKey, updated)
                editingSlide = null
            },
        )
    }
}

@Composable
private fun StudioStage3Publish(
    series: SeriesEntity?,
    episode: EpisodeEntity?,
    viewModel: VlpViewModel,
    onOpenApproval: (String) -> Unit,
    onBackStage2: () -> Unit,
) {
    val c = VlpColors.current
    if (episode == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No episode selected.", color = c.textMuted)
        }
        return
    }
    val qa = remember(episode.qaChecksJson) { viewModel.decodeQaChecks(episode) }
    val passed = qa.count { it.passed }
    val notes = remember(episode.reviewNotesJson) { viewModel.decodeReviewNotes(episode) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            VlpCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Review & Publish Preview", style = MaterialTheme.typography.titleLarge, color = c.text)
                    StatusPill(
                        text = if (episode.state == "uploaded") "Uploaded" else "Blocked for human gate",
                        tone = if (episode.state == "uploaded") PillTone.SUCCESS else PillTone.WARNING,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Title: ${episode.youtubeTitle.ifBlank { episode.topic }}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.text,
                )
                Text(
                    text = "Series: ${series?.title ?: episode.seriesKey} · Privacy default: ${episode.youtubePrivacy}",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted,
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MonospaceBadge("hash: ${episode.contentHash.take(8).ifBlank { "none" }}")
                    MonospaceBadge("QA: $passed/${qa.size}")
                }
            }
        }

        if (notes.isNotEmpty()) {
            item {
                VlpCard(borderColor = c.warning.copy(alpha = 0.45f)) {
                    Text("Open review notes (${notes.size})", style = MaterialTheme.typography.titleSmall, color = c.warning)
                    Spacer(Modifier.height(4.dp))
                    notes.forEach { n ->
                        Text("• $n", style = MaterialTheme.typography.bodySmall, color = c.text)
                    }
                }
            }
        }

        item {
            VlpCard {
                Text("Terminal Publication Commands", style = MaterialTheme.typography.titleSmall, color = c.text)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "vlp signoff ${episode.seriesKey} ${episode.episodeId}\nvlp approve ${episode.seriesKey} ${episode.episodeId}\nvlp upload ${episode.seriesKey} ${episode.episodeId} --privacy unlisted",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    color = c.accent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(c.bgSidebar)
                        .padding(10.dp),
                )
            }
        }

        item { HumanGateCard() }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onBackStage2, modifier = Modifier.weight(1f)) {
                    Text("Back to Preview")
                }
                Button(
                    onClick = { onOpenApproval(episode.compositeKey) },
                    colors = ButtonDefaults.buttonColors(containerColor = c.accent, contentColor = c.onAccent),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Open Approval Gate")
                }
            }
        }
    }
}

@Composable
private fun EditSlideDialog(
    slide: LessonSlide,
    onDismiss: () -> Unit,
    onSave: (LessonSlide) -> Unit,
) {
    var heading by remember { mutableStateOf(if (slide.kind == "mcq" || slide.kind == "practice") slide.question else slide.heading) }
    var tip by remember { mutableStateOf(slide.tip) }
    var narration by remember { mutableStateOf(slide.narration) }
    var iconKey by remember { mutableStateOf(slide.iconKey) }
    var showIconPicker by remember { mutableStateOf(false) }
    var selectedAnswers by remember {
        mutableStateOf(
            when {
                slide.answerValues.isNotEmpty() -> slide.answerValues.toSet()
                slide.answerIndex > 0 -> setOf(slide.answerIndex)
                else -> emptySet()
            },
        )
    }
    val isMcq = slide.kind == "mcq" || slide.kind == "practice"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Slide ${slide.id} (${slide.kind})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = heading,
                    onValueChange = { heading = it },
                    label = { Text(if (isMcq) "Question" else "Heading") },
                    modifier = Modifier.fillMaxWidth(),
                )
                if (isMcq && slide.options.isNotEmpty()) {
                    Text(
                        text = "Correct option(s): ${selectedAnswers.sorted().joinToString(",").ifBlank { "none" }}",
                        style = MaterialTheme.typography.labelLarge,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items((1..slide.options.size.coerceAtLeast(4)).toList()) { num ->
                            val picked = num in selectedAnswers
                            FilterChip(
                                selected = picked,
                                onClick = {
                                    selectedAnswers = if (picked) selectedAnswers - num else selectedAnswers + num
                                },
                                label = { Text("$num") },
                            )
                        }
                    }
                }
                OutlinedButton(
                    onClick = { showIconPicker = true },
                    modifier = Modifier.fillMaxWidth().testTag("slide_pick_icon_btn"),
                ) {
                    Text(if (iconKey.isBlank()) "Pick Classroom Icon (1,588)" else "Icon: $iconKey")
                }
                OutlinedTextField(
                    value = tip,
                    onValueChange = { tip = it },
                    label = { Text("Exam Tip / Note") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = narration,
                    onValueChange = { narration = it },
                    label = { Text("Spoken Narration") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val sortedAns = selectedAnswers.sorted()
                    val updated = if (isMcq) {
                        slide.copy(
                            question = heading,
                            tip = tip,
                            narration = narration,
                            iconKey = iconKey,
                            answerIndex = sortedAns.firstOrNull() ?: slide.answerIndex,
                            answerValues = if (sortedAns.size > 1) sortedAns else emptyList(),
                        )
                    } else {
                        slide.copy(heading = heading, tip = tip, narration = narration, iconKey = iconKey)
                    }
                    onSave(updated)
                },
            ) {
                Text("Save")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )

    if (showIconPicker) {
        FluentIconPickerDialog(
            selectedKey = iconKey,
            onDismiss = { showIconPicker = false },
            onSelect = { picked ->
                iconKey = picked
                showIconPicker = false
            },
        )
    }
}

@Composable
private fun NewSeriesDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String, String, String) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var exam by remember { mutableStateOf("msce-scholarship") }
    var level by remember { mutableStateOf("class-7") }
    var subject by remember { mutableStateOf("science") }
    var language by remember { mutableStateOf("mr") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Educational Series") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Series Title (e.g. MSCE Class 7 Science)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = exam,
                        onValueChange = { exam = it },
                        label = { Text("Exam") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = level,
                        onValueChange = { level = it },
                        label = { Text("Class") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text("Subject") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = language,
                        onValueChange = { language = it },
                        label = { Text("Lang (mr/en/hi)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(title, exam, level, subject, language) },
                enabled = title.isNotBlank(),
            ) {
                Text("Create")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
fun StudioSettingsDialog(
    state: VlpUiState,
    viewModel: VlpViewModel,
    onDismiss: () -> Unit,
) {
    val c = VlpColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Studio Defaults") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("AI Explanation Provider", style = MaterialTheme.typography.labelLarge, color = c.textMuted)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val providers = listOf("ollama" to "Ollama", "gemini" to "Gemini", "groq" to "Groq", "openrouter" to "OpenRouter")
                    items(providers) { (id, label) ->
                        FilterChip(
                            selected = state.prefs.aiProvider == id,
                            onClick = { viewModel.updateStudioDefaults(aiProvider = id) },
                            label = { Text(label) },
                        )
                    }
                }
                Text("Visual Engine", style = MaterialTheme.typography.labelLarge, color = c.textMuted)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val engines = listOf("auto" to "Auto", "pillow_ffmpeg" to "Illustrated", "hyperframes" to "HyperFrames", "manim" to "Manim CE")
                    items(engines) { (id, label) ->
                        FilterChip(
                            selected = state.prefs.visualEngine == id,
                            onClick = { viewModel.updateStudioDefaults(visualEngine = id) },
                            label = { Text(label) },
                        )
                    }
                }
                Text("Default Narrator (Marathi / Cloud)", style = MaterialTheme.typography.labelLarge, color = c.textMuted)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(com.example.data.VoicePresetCatalog.geminiMarathiVoices, key = { it.id }) { vp ->
                        FilterChip(
                            selected = state.prefs.voicePreset == vp.id,
                            onClick = { viewModel.updateStudioDefaults(voicePreset = vp.id) },
                            label = { Text(vp.voice) },
                        )
                    }
                }
                Text("Saved Playback Speed", style = MaterialTheme.typography.labelLarge, color = c.textMuted)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)) { rate ->
                        FilterChip(
                            selected = state.prefs.playbackSpeed == rate,
                            onClick = { viewModel.setPlaybackSpeed(rate) },
                            label = { Text("${rate}x") },
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Auto-fill only MISSING fields", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Switch(
                        checked = state.prefs.autoFillMissing,
                        onCheckedChange = { viewModel.updateStudioDefaults(autoFillMissing = it) },
                    )
                }
                Text(
                    text = "Note: Desktop renderers (Pillow/FFmpeg/Manim), 300 DPI PDF crops, and cloud TTS require your workstation / API keys (GEMINI_API_KEY, GOOGLE_TTS_API_KEY, XAI_API_KEY).",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSubtle,
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Done") }
        },
    )
}
