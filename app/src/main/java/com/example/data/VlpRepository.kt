package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

class VlpRepository(private val dao: VlpDao) {
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = false }

    val seriesFlow: Flow<List<SeriesEntity>> = dao.observeSeries()
    val episodesFlow: Flow<List<EpisodeEntity>> = dao.observeEpisodes()
    val resourcesFlow: Flow<List<SourceResourceEntity>> = dao.observeResources()
    val batchRunsFlow: Flow<List<BatchRunEntity>> = dao.observeBatchRuns()

    suspend fun ensureSeeded() {
        if (dao.countSeries() == 0) {
            dao.upsertSeries(SeedData.initialSeries())
            dao.upsertEpisodes(SeedData.initialEpisodes())
            dao.upsertResources(SeedData.initialResources())
            dao.upsertBatchRuns(SeedData.initialBatchRuns())
        }
    }

    fun decodeSlides(ep: EpisodeEntity): List<LessonSlide> =
        runCatching { json.decodeFromString<List<LessonSlide>>(ep.slidesJson) }.getOrDefault(emptyList())

    fun decodeQaChecks(ep: EpisodeEntity): List<QaCheckItem> =
        runCatching { json.decodeFromString<List<QaCheckItem>>(ep.qaChecksJson) }.getOrDefault(emptyList())

    fun decodeReviewNotes(ep: EpisodeEntity): List<String> =
        runCatching { json.decodeFromString<List<String>>(ep.reviewNotesJson) }.getOrDefault(emptyList())

    fun decodeHistory(ep: EpisodeEntity): List<StateTransition> =
        runCatching { json.decodeFromString<List<StateTransition>>(ep.historyJson) }.getOrDefault(emptyList())

    fun decodeFieldStatuses(ep: EpisodeEntity): Map<String, String> =
        runCatching { json.decodeFromString<Map<String, String>>(ep.fieldStatusesJson) }.getOrDefault(emptyMap())

    suspend fun setSeriesTheme(seriesKey: String, themeId: String) {
        dao.updateSeriesTheme(seriesKey, themeId)
    }

    suspend fun setLessonTheme(compositeKey: String, themeId: String) {
        val ep = dao.getEpisode(compositeKey) ?: return
        if (ep.state == PipelineStage.UPLOADED.key) return // Uploaded episodes cannot change theme
        val changedAfterRender = ep.hasVideo && ep.renderedTheme.isNotBlank() && themeId.isNotBlank() && ep.renderedTheme != themeId
        dao.upsertEpisode(
            ep.copy(
                lessonTheme = themeId,
                drift = ep.drift || changedAfterRender,
                lastUpdatedMs = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun updateSlide(compositeKey: String, updatedSlide: LessonSlide) {
        val ep = dao.getEpisode(compositeKey) ?: return
        val slides = decodeSlides(ep).toMutableList()
        val idx = slides.indexOfFirst { it.id == updatedSlide.id }
        if (idx >= 0) slides[idx] = updatedSlide else slides += updatedSlide
        val newHash = Integer.toHexString(abs(slides.hashCode())).padStart(8, '0') + "e4a1"
        val history = decodeHistory(ep) + StateTransition(ep.state, ep.state, istNow(), "Slide ${updatedSlide.id} edited")
        dao.upsertEpisode(
            ep.copy(
                slidesJson = json.encodeToString(slides),
                contentHash = newHash,
                drift = ep.hasVideo,
                hasLesson = true,
                historyJson = json.encodeToString(history),
                lastUpdatedMs = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun runEpisodePipeline(
        compositeKey: String,
        targetTheme: String,
        createBatchRecord: Boolean = true,
    ): EpisodeEntity? {
        val ep = dao.getEpisode(compositeKey) ?: return null
        val existingSlides = decodeSlides(ep)
        val slides = if (existingSlides.isNotEmpty()) existingSlides else buildDefaultSlides(ep)
        val checks = SeedData.passedQaChecks
        val history = decodeHistory(ep) + listOf(
            StateTransition(ep.state, PipelineStage.RENDERED.key, istNow(), "Rendered with $targetTheme"),
            StateTransition(PipelineStage.RENDERED.key, PipelineStage.QA_PASSED.key, istNow(), "Automated QA passed"),
        )
        val updated = ep.copy(
            state = PipelineStage.QA_PASSED.key,
            hasLesson = true,
            hasVideo = true,
            drift = false,
            previewOnly = false,
            renderedTheme = targetTheme,
            contentHash = if (ep.contentHash.isBlank()) Integer.toHexString(abs(slides.hashCode())).padStart(8, '0') + "b2c9" else ep.contentHash,
            slidesJson = json.encodeToString(slides),
            qaChecksJson = json.encodeToString(checks),
            historyJson = json.encodeToString(history),
            lastUpdatedMs = System.currentTimeMillis(),
        )
        dao.upsertEpisode(updated)
        if (createBatchRecord) {
            val runId = "batch-${SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())}"
            dao.upsertBatchRun(
                BatchRunEntity(
                    runId = runId,
                    title = "Studio · ${ep.topic.take(36)}",
                    seriesKey = ep.seriesKey,
                    exam = ep.seriesKey.substringBefore("-"),
                    paper = "paper-1",
                    subject = ep.language,
                    status = "completed",
                    voice = if (ep.language == "mr") "mr-IN-AarohiNeural (+21%)" else "en-IN-NeerjaNeural (-10%)",
                    totalCount = 1,
                    doneCount = 1,
                    workingCount = 0,
                    waitingCount = 0,
                    needsYouCount = 0,
                    failedCount = 0,
                    createdIst = istNow(),
                    episodeIdsCsv = ep.episodeId,
                ),
            )
        }
        return updated
    }

    suspend fun autoFillMissingPrepFields(compositeKey: String, providerLabel: String) {
        val ep = dao.getEpisode(compositeKey) ?: return
        val current = decodeFieldStatuses(ep).toMutableMap()
        val updated = current.mapValues { (_, status) ->
            if (status == FieldPrepStatus.MISSING.key) FieldPrepStatus.NEEDS_REVIEW.key else status
        }.toMutableMap()
        if (updated.isEmpty()) {
            updated["concept_explanation"] = FieldPrepStatus.NEEDS_REVIEW.key
            updated["worked_example"] = FieldPrepStatus.NEEDS_REVIEW.key
            updated["mcqs[1].question"] = FieldPrepStatus.NEEDS_REVIEW.key
        }
        val slides = decodeSlides(ep).ifEmpty { buildDefaultSlides(ep) }
        val notes = decodeReviewNotes(ep) + "Drafted missing fields via $providerLabel — please review before terminal signoff."
        val history = decodeHistory(ep) + StateTransition(ep.state, PipelineStage.SCRIPTED.key, istNow(), "Auto-filled via $providerLabel")
        dao.upsertEpisode(
            ep.copy(
                state = if (ep.state == PipelineStage.PLANNED.key) PipelineStage.SCRIPTED.key else ep.state,
                hasLesson = true,
                openReview = ep.openReview + 1,
                slidesJson = json.encodeToString(slides),
                fieldStatusesJson = json.encodeToString(updated),
                reviewNotesJson = json.encodeToString(notes),
                historyJson = json.encodeToString(history),
                lastUpdatedMs = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun markFieldReviewed(compositeKey: String, fieldKey: String) {
        val ep = dao.getEpisode(compositeKey) ?: return
        val map = decodeFieldStatuses(ep).toMutableMap()
        map[fieldKey] = FieldPrepStatus.TEACHER_REVIEWED.key
        val remainingNeeds = map.values.count { it == FieldPrepStatus.NEEDS_REVIEW.key || it == FieldPrepStatus.MISSING.key }
        dao.upsertEpisode(
            ep.copy(
                fieldStatusesJson = json.encodeToString(map),
                openReview = remainingNeeds.coerceAtMost(ep.openReview),
                lastUpdatedMs = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun createSeries(
        title: String,
        exam: String,
        classLevel: String,
        subject: String,
        language: String,
    ) {
        val slug = "$exam-$classLevel-$subject".lowercase(Locale.ROOT)
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .ifBlank { "custom-series-${System.currentTimeMillis()}" }
        val langLabel = when (language) {
            "mr" -> "Marathi"
            "hi" -> "Hindi"
            else -> "English"
        }
        dao.upsertSingleSeries(
            SeriesEntity(
                seriesKey = slug,
                title = title.trim(),
                exam = exam.trim(),
                classLevel = classLevel.trim(),
                paper = "paper-1",
                subject = subject.trim(),
                language = language,
                languageLabel = langLabel,
                audience = "$classLevel students preparing for $exam ($subject)",
                recommendedStyle = "auto",
                selectedTheme = "chai_hybrid",
            ),
        )
        val firstId = "st-1-1"
        val ep = EpisodeEntity(
            compositeKey = "$slug/$firstId",
            seriesKey = slug,
            episodeId = firstId,
            objectiveId = "1.1",
            unit = "Unit 1",
            unitWeight = 20.0,
            topic = "1.1 Introduction to ${subject.replaceFirstChar { it.uppercase() }}",
            subtopic = "Core concept and syllabus overview",
            language = language,
            state = PipelineStage.PLANNED.key,
            hasLesson = false,
            hasVideo = false,
            openReview = 0,
            drift = false,
            previewOnly = false,
            contentHash = "",
            fieldStatusesJson = json.encodeToString(
                mapOf(
                    "concept_explanation" to FieldPrepStatus.MISSING.key,
                    "worked_example" to FieldPrepStatus.MISSING.key,
                ),
            ),
        )
        dao.upsertEpisode(ep)
    }

    suspend fun addBatchRun(seriesKey: String, selectedKeys: List<String>) {
        if (selectedKeys.isEmpty()) return
        val runId = "batch-${SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())}"
        var done = 0
        for (key in selectedKeys) {
            val res = runEpisodePipeline(key, "chai_hybrid", createBatchRecord = false)
            if (res != null) done++
        }
        dao.upsertBatchRun(
            BatchRunEntity(
                runId = runId,
                title = "Batch · $seriesKey ($done lessons)",
                seriesKey = seriesKey,
                exam = seriesKey.substringBefore("-"),
                paper = "paper-1",
                subject = seriesKey.substringAfterLast("-"),
                status = if (done == selectedKeys.size) "completed" else "partial",
                voice = "mr-IN-AarohiNeural (+21%)",
                totalCount = selectedKeys.size,
                doneCount = done,
                workingCount = 0,
                waitingCount = 0,
                needsYouCount = 0,
                failedCount = selectedKeys.size - done,
                createdIst = istNow(),
                episodeIdsCsv = selectedKeys.joinToString(",") { it.substringAfter("/") },
            ),
        )
    }

    suspend fun addSourceResource(
        name: String,
        kind: String,
        exam: String,
        classLevel: String,
        subject: String,
        medium: String,
    ) {
        val id = "res-${System.currentTimeMillis()}"
        dao.upsertResource(
            SourceResourceEntity(
                id = id,
                name = name.trim(),
                kind = kind,
                exam = exam.trim().lowercase(Locale.ROOT),
                classLevel = classLevel.trim().lowercase(Locale.ROOT),
                paper = "paper-1",
                subject = subject.trim().lowercase(Locale.ROOT),
                medium = medium.trim().lowercase(Locale.ROOT),
                status = "ready",
                path = "sources/$exam/$classLevel/paper-1/$subject/$kind/",
                ingestionMethod = "android_import",
                sourceAuthority = "user_supplied",
                pagesIndexed = 1,
                visualsCount = 0,
                reviewPages = 0,
                examYear = "2026",
                createdAt = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()),
            ),
        )
    }

    private fun buildDefaultSlides(ep: EpisodeEntity): List<LessonSlide> = listOf(
        LessonSlide(
            id = "s1",
            kind = "hook",
            chapter = ep.unit,
            heading = ep.topic,
            subtitle = ep.subtopic,
            badge = "${ep.objectiveId} · ${ep.unitWeight.toInt()}% weight",
            narration = if (ep.language == "mr") {
                "नमस्कार! आज आपण ${ep.topic} हा घटक सोप्या पद्धतीने शिकूया."
            } else {
                "Welcome! Today we will master ${ep.topic} step by step."
            },
            durationSec = 18,
            startSec = 0,
        ),
        LessonSlide(
            id = "s2",
            kind = "steps",
            chapter = "Concept",
            heading = if (ep.language == "mr") "मुख्य संकल्पना" else "Core Concept",
            rows = listOf(
                ep.subtopic,
                if (ep.language == "mr") "उदाहरणे व सोडवण्याची पद्धत" else "Worked example and method",
                if (ep.language == "mr") "परीक्षेतील सामान्य चुका टाळा" else "Avoid common exam traps",
            ),
            tip = if (ep.language == "mr") "महत्त्वाचे नियम वहीत नोंदवा." else "Note the core rule before solving MCQs.",
            narration = "Let us break down the core rule and avoid common exam traps.",
            durationSec = 24,
            startSec = 18,
        ),
        LessonSlide(
            id = "s3",
            kind = "recap",
            chapter = "Recap",
            heading = if (ep.language == "mr") "आज काय शिकलो?" else "Quick Recap",
            rows = listOf(
                ep.topic,
                if (ep.language == "mr") "सराव प्रश्न सोडवून पहा" else "Try the unseen practice question",
            ),
            narration = "Great work! Review these key points and practice once more.",
            durationSec = 16,
            startSec = 42,
        ),
    )

    private fun istNow(): String {
        val fmt = SimpleDateFormat("dd MMM yyyy, h:mm a", Locale.ENGLISH)
        fmt.timeZone = TimeZone.getTimeZone("Asia/Kolkata")
        return fmt.format(Date()) + " IST"
    }
}
