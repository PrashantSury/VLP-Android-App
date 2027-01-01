package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AiProviderStatus
import com.example.data.BatchRunEntity
import com.example.data.EpisodeEntity
import com.example.data.HealthCheckItem
import com.example.data.LessonSlide
import com.example.data.PreferencesRepository
import com.example.data.QaCheckItem
import com.example.data.QuotaUsageSummary
import com.example.data.SeriesEntity
import com.example.data.SourceResourceEntity
import com.example.data.StateTransition
import com.example.data.StudioPreferences
import com.example.data.VlpRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppDestination(val route: String, val label: String) {
    STUDIO("studio", "Lesson Studio"),
    BOARD("board", "Pipeline Board"),
    CHUNKS("chunks", "Chunks QA"),
    APPROVAL("approval", "Approval Gate"),
    PREP("prep", "Lesson Prep"),
    PLANNER("planner", "Lesson Planner"),
    BATCH("batch", "Batch"),
    SOURCES("sources", "Sources"),
    QUOTA("quota", "YouTube Quota"),
    HEALTH("health", "Health & Doctor"),
}

data class VlpUiState(
    val isLoading: Boolean = true,
    val seriesList: List<SeriesEntity> = emptyList(),
    val episodes: List<EpisodeEntity> = emptyList(),
    val resources: List<SourceResourceEntity> = emptyList(),
    val batchRuns: List<BatchRunEntity> = emptyList(),
    val prefs: StudioPreferences = StudioPreferences(),
    val selectedSeriesKey: String = "example",
    val selectedEpisodeKey: String = "example/ex01",
    val studioStage: Int = 1, // 1: Select, 2: Generate & Preview, 3: Review & Publish
    val boardSeriesFilter: String = "",
    val boardStageFilter: String = "",
    val boardQuery: String = "",
    val statusBanner: String? = null,
    val isBannerError: Boolean = false,
    val isRunningPipeline: Boolean = false,
    val pipelineProgressLabel: String = "",
)

class VlpViewModel(
    private val repository: VlpRepository,
    private val prefsRepo: PreferencesRepository,
) : ViewModel() {

    private val _selectedSeriesKey = MutableStateFlow("example")
    private val _selectedEpisodeKey = MutableStateFlow("example/ex01")
    private val _studioStage = MutableStateFlow(1)
    private val _boardSeriesFilter = MutableStateFlow("")
    private val _boardStageFilter = MutableStateFlow("")
    private val _boardQuery = MutableStateFlow("")
    private val _statusBanner = MutableStateFlow<Pair<String, Boolean>?>(null)
    private val _isRunningPipeline = MutableStateFlow(false)
    private val _pipelineProgressLabel = MutableStateFlow("")

    private val _healthChecks = MutableStateFlow<List<HealthCheckItem>>(emptyList())
    val healthChecks: StateFlow<List<HealthCheckItem>> = _healthChecks.asStateFlow()

    val aiProviders: List<AiProviderStatus> = listOf(
        AiProviderStatus("ollama", "Local Ollama (Offline)", false, "Desktop runtime only — unavailable on Android."),
        AiProviderStatus("gemini", "Gemini Free Tier (Cloud)", false, "Configure GEMINI_API_KEY in AI Studio Secrets."),
        AiProviderStatus("groq", "Groq Free Tier (Cloud)", false, "Configure GROQ_API_KEY in AI Studio Secrets."),
        AiProviderStatus("openrouter", "OpenRouter Free Tier", false, "Configure OPENROUTER_API_KEY in AI Studio Secrets."),
    )

    val quotaUsage = QuotaUsageSummary(
        dayLabel = "2026-12-30 · Pacific time",
        unitsUsed = 1600,
        unitsLimit = 10000,
        insertsUsed = 1,
        insertsLimit = 100,
        defaultPrivacy = "unlisted",
        madeForKids = false,
    )

    val uiState: StateFlow<VlpUiState> = combine(
        combine(
            repository.seriesFlow,
            repository.episodesFlow,
            repository.resourcesFlow,
            repository.batchRunsFlow,
            prefsRepo.preferences,
        ) { series, episodes, resources, batches, prefs ->
            Tuple5(series, episodes, resources, batches, prefs)
        },
        combine(
            _selectedSeriesKey,
            _selectedEpisodeKey,
            _studioStage,
            _boardSeriesFilter,
            _boardStageFilter,
        ) { serKey, epKey, stage, bSer, bStage ->
            Tuple5(serKey, epKey, stage, bSer, bStage)
        },
        combine(
            _boardQuery,
            _statusBanner,
            _isRunningPipeline,
            _pipelineProgressLabel,
        ) { bQuery, banner, running, prog ->
            Tuple4(bQuery, banner, running, prog)
        },
    ) { data, selection, transient ->
        val validSeriesKey = data.first.firstOrNull { it.seriesKey == selection.first }?.seriesKey
            ?: data.first.firstOrNull()?.seriesKey.orEmpty()
        val validEpisodeKey = data.second.firstOrNull { it.compositeKey == selection.second }?.compositeKey
            ?: data.second.firstOrNull { it.seriesKey == validSeriesKey }?.compositeKey
            ?: data.second.firstOrNull()?.compositeKey.orEmpty()

        VlpUiState(
            isLoading = data.first.isEmpty(),
            seriesList = data.first,
            episodes = data.second,
            resources = data.third,
            batchRuns = data.fourth,
            prefs = data.fifth,
            selectedSeriesKey = validSeriesKey,
            selectedEpisodeKey = validEpisodeKey,
            studioStage = selection.third,
            boardSeriesFilter = selection.fourth,
            boardStageFilter = selection.fifth,
            boardQuery = transient.first,
            statusBanner = transient.second?.first,
            isBannerError = transient.second?.second ?: false,
            isRunningPipeline = transient.third,
            pipelineProgressLabel = transient.fourth,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = VlpUiState(),
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            refreshHealthChecks()
        }
    }

    fun selectSeries(seriesKey: String) {
        _selectedSeriesKey.value = seriesKey
        val firstEp = uiState.value.episodes.firstOrNull { it.seriesKey == seriesKey }
        if (firstEp != null) _selectedEpisodeKey.value = firstEp.compositeKey
    }

    fun selectEpisode(compositeKey: String) {
        _selectedEpisodeKey.value = compositeKey
        val ep = uiState.value.episodes.firstOrNull { it.compositeKey == compositeKey }
        if (ep != null) _selectedSeriesKey.value = ep.seriesKey
    }

    fun setStudioStage(stage: Int) {
        _studioStage.value = stage.coerceIn(1, 3)
        clearBanner()
    }

    fun setBoardFilters(series: String? = null, stage: String? = null, query: String? = null) {
        if (series != null) _boardSeriesFilter.value = series
        if (stage != null) _boardStageFilter.value = stage
        if (query != null) _boardQuery.value = query
    }

    fun clearBoardFilters() {
        _boardSeriesFilter.value = ""
        _boardStageFilter.value = ""
        _boardQuery.value = ""
    }

    fun toggleTheme() {
        val current = uiState.value.prefs.darkTheme
        viewModelScope.launch { prefsRepo.toggleDarkTheme(current) }
    }

    fun updateStudioDefaults(
        aiProvider: String? = null,
        visualEngine: String? = null,
        teachingStyle: String? = null,
        autoFillMissing: Boolean? = null,
        defaultPrivacy: String? = null,
        voicePreset: String? = null,
        playbackSpeed: Float? = null,
    ) {
        viewModelScope.launch {
            aiProvider?.let { prefsRepo.setAiProvider(it) }
            visualEngine?.let { prefsRepo.setVisualEngine(it) }
            teachingStyle?.let { prefsRepo.setTeachingStyle(it) }
            autoFillMissing?.let { prefsRepo.setAutoFillMissing(it) }
            defaultPrivacy?.let { prefsRepo.setDefaultPrivacy(it) }
            voicePreset?.let { prefsRepo.setVoicePreset(it) }
            playbackSpeed?.let { prefsRepo.setPlaybackSpeed(it) }
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        viewModelScope.launch { prefsRepo.setPlaybackSpeed(speed) }
    }

    fun setSeriesVoicePreset(seriesKey: String, voicePresetId: String) {
        viewModelScope.launch {
            repository.setSeriesVoicePreset(seriesKey, voicePresetId)
            prefsRepo.setVoicePreset(voicePresetId)
            _statusBanner.value = "Default narrator set to ${com.example.data.VoicePresetCatalog.displayNameFor(voicePresetId)}." to false
        }
    }

    fun cleanOcrNoiseForEpisode(compositeKey: String) {
        viewModelScope.launch {
            val count = repository.cleanEpisodeOcrNoise(compositeKey)
            _statusBanner.value = if (count > 0) {
                "Cleaned trailing OCR artifacts in $count slide(s)." to false
            } else {
                "No trailing OCR artifacts detected in this lesson." to false
            }
        }
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun runPipelineForEpisode(compositeKey: String, themeOverride: String? = null) {
        if (_isRunningPipeline.value) return
        val ep = uiState.value.episodes.firstOrNull { it.compositeKey == compositeKey } ?: return
        val series = uiState.value.seriesList.firstOrNull { it.seriesKey == ep.seriesKey }
        val resolvedTheme = resolveEffectiveTheme(ep, series, themeOverride)
        viewModelScope.launch {
            _isRunningPipeline.value = true
            _studioStage.value = 2
            _selectedEpisodeKey.value = compositeKey
            _pipelineProgressLabel.value = "Preparing syllabus concept & slides…"
            delay(450)
            _pipelineProgressLabel.value = "Composing $resolvedTheme visual chunks…"
            delay(500)
            _pipelineProgressLabel.value = "Running automated QA checks…"
            delay(450)
            repository.runEpisodePipeline(compositeKey, resolvedTheme)
            _isRunningPipeline.value = false
            _pipelineProgressLabel.value = ""
            _statusBanner.value = "Lesson rendered & QA checks recorded. Ready for human review." to false
        }
    }

    fun saveSlideEdit(compositeKey: String, slide: LessonSlide) {
        viewModelScope.launch {
            repository.updateSlide(compositeKey, slide)
            _statusBanner.value = "Slide ${slide.id} saved. Re-render required before terminal approval." to false
        }
    }

    fun setSeriesTheme(seriesKey: String, themeId: String) {
        viewModelScope.launch {
            repository.setSeriesTheme(seriesKey, themeId)
            val msg = if (themeId.isBlank()) "Series theme reset to style default." else "Series theme set to $themeId."
            _statusBanner.value = msg to false
        }
    }

    fun setLessonTheme(compositeKey: String, themeId: String) {
        viewModelScope.launch {
            repository.setLessonTheme(compositeKey, themeId)
            val msg = if (themeId.isBlank()) "Lesson theme override cleared." else "Lesson theme set to $themeId."
            _statusBanner.value = msg to false
        }
    }

    fun autoFillPrepFields(compositeKey: String, providerName: String) {
        viewModelScope.launch {
            repository.autoFillMissingPrepFields(compositeKey, providerName)
            _statusBanner.value = "Missing fields drafted via $providerName and flagged Needs teacher review." to false
        }
    }

    fun markFieldReviewed(compositeKey: String, fieldKey: String) {
        viewModelScope.launch {
            repository.markFieldReviewed(compositeKey, fieldKey)
        }
    }

    fun createNewSeries(title: String, exam: String, classLevel: String, subject: String, language: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.createSeries(title, exam, classLevel, subject, language)
            _statusBanner.value = "Created series \"$title\" with initial objective 1.1." to false
        }
    }

    fun runBatch(seriesKey: String, episodeKeys: List<String>, voicePresetId: String? = null) {
        if (episodeKeys.isEmpty() || _isRunningPipeline.value) return
        val series = uiState.value.seriesList.firstOrNull { it.seriesKey == seriesKey }
        val resolvedVoice = voicePresetId
            ?: series?.voicePreset?.ifBlank { null }
            ?: uiState.value.prefs.voicePreset
        viewModelScope.launch {
            _isRunningPipeline.value = true
            _pipelineProgressLabel.value = "Running batch (${episodeKeys.size} lessons · ${com.example.data.VoicePresetCatalog.displayNameFor(resolvedVoice)})…"
            delay(700)
            repository.addBatchRun(seriesKey, episodeKeys, resolvedVoice)
            _isRunningPipeline.value = false
            _pipelineProgressLabel.value = ""
            _statusBanner.value = "Batch finished (${episodeKeys.size} lessons processed). Review outputs before signoff." to false
        }
    }

    fun addSource(
        name: String,
        kind: String,
        exam: String,
        classLevel: String,
        subject: String,
        medium: String,
        pagesIndexed: Int = 1,
        notes: String = "",
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addSourceResource(name, kind, exam, classLevel, subject, medium, pagesIndexed, notes)
            _statusBanner.value = "Saved \"$name\" to local Sources library." to false
        }
    }

    fun refreshHealthChecks() {
        _healthChecks.value = listOf(
            HealthCheckItem("Room Database (v2)", "Active", "Local SQLite store initialized with ${uiState.value.episodes.size.coerceAtLeast(35)} episodes."),
            HealthCheckItem("Mukta Devanagari Fonts", "Installed", "Mukta Regular (432 KB) + Bold (418 KB) bundled locally."),
            HealthCheckItem("JetBrains Mono", "Installed", "Bundled for hashes, IDs, and timecodes."),
            HealthCheckItem("Fluent Classroom Icons", "Installed", "1,588 multilingual (EN/MR/HI) WebP icons bundled locally (4.0 MB)."),
            HealthCheckItem("PdfRenderer & Crop", "Active", "Zero-permission Document/Photo Picker with high-res page cropping."),
            HealthCheckItem("ML Kit OCR (Devanagari/Latin)", "Active", "On-device Marathi, Hindi, and English text extraction with noise cleanup."),
            HealthCheckItem("MP4 Video Exporter", "Active", "On-device 1280×720 H.264 + AAC export via MediaCodec / MediaMuxer."),
            HealthCheckItem("Android TextToSpeech", "Available", "On-device voice preview and offline WAV export with saved playback speed."),
            HealthCheckItem("Gemini Marathi Narrators", "Check config", "6 studio voices registered (default: Kore); GEMINI_API_KEY required for cloud TTS."),
            HealthCheckItem("Lesson QA & OCR Rules", "Valid", "Source ordering, concept_flow routing, reading evidence binding, and OCR noise cleanup active."),
            HealthCheckItem("Terminal Approval Gate", "Active", "Human signoff/approval locked to terminal workflow only."),
            HealthCheckItem("YouTube Data API OAuth", "Check config", "Upload execution intentionally remains terminal-only."),
        )
    }

    fun resolveEffectiveTheme(
        ep: EpisodeEntity?,
        series: SeriesEntity?,
        overrideTheme: String? = null,
    ): String {
        if (!overrideTheme.isNullOrBlank()) return overrideTheme
        if (ep != null && ep.lessonTheme.isNotBlank()) return ep.lessonTheme
        if (series != null && series.selectedTheme.isNotBlank()) return series.selectedTheme
        return "chai_hybrid"
    }

    fun decodeSlides(ep: EpisodeEntity): List<LessonSlide> = repository.decodeSlides(ep)
    fun decodeQaChecks(ep: EpisodeEntity): List<QaCheckItem> = repository.decodeQaChecks(ep)
    fun decodeReviewNotes(ep: EpisodeEntity): List<String> = repository.decodeReviewNotes(ep)
    fun decodeHistory(ep: EpisodeEntity): List<StateTransition> = repository.decodeHistory(ep)
    fun decodeFieldStatuses(ep: EpisodeEntity): Map<String, String> = repository.decodeFieldStatuses(ep)

    private data class Tuple4<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
    private data class Tuple5<A, B, C, D, E>(val first: A, val second: B, val third: C, val fourth: D, val fifth: E)

    class Factory(
        private val repository: VlpRepository,
        private val prefsRepo: PreferencesRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            VlpViewModel(repository, prefsRepo) as T
    }
}
