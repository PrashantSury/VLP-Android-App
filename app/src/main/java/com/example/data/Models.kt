package com.example.data

import kotlinx.serialization.Serializable

enum class PipelineStage(val key: String, val label: String) {
    PLANNED("planned", "Planned"),
    SCRIPTED("scripted", "Scripted"),
    REVIEWED("reviewed", "Reviewed"),
    RENDERED("rendered", "Rendered"),
    QA_PASSED("qa_passed", "QA passed"),
    APPROVED("approved", "Approved"),
    UPLOADED("uploaded", "Uploaded");

    companion object {
        fun fromKey(key: String): PipelineStage =
            entries.firstOrNull { it.key == key } ?: PLANNED
    }
}

enum class FieldPrepStatus(val key: String, val label: String, val tone: String) {
    SOURCE_EXTRACTED("SOURCE_EXTRACTED", "From official source", "info"),
    VERIFIED("VERIFIED", "Verified", "success"),
    DETERMINISTICALLY_PREPARED("DETERMINISTICALLY_PREPARED", "Prepared from sources", "info"),
    TEACHER_SUPPLIED("TEACHER_SUPPLIED", "Teacher written", "success"),
    TEACHER_REVIEWED("TEACHER_REVIEWED", "Teacher reviewed", "success"),
    NEEDS_REVIEW("NEEDS_REVIEW", "Needs teacher review", "warning"),
    MISSING("MISSING", "Missing", "danger"),
    CONFLICTING("CONFLICTING", "Conflicting source", "danger"),
    NOT_APPLICABLE("NOT_APPLICABLE", "Not required", "muted");

    companion object {
        fun fromKey(key: String): FieldPrepStatus =
            entries.firstOrNull { it.key == key } ?: NEEDS_REVIEW
    }
}

enum class PrepStep(val number: Int, val id: String, val label: String) {
    SELECT_EXAM(1, "select_exam", "Select exam"),
    SELECT_SUBJECT(2, "select_subject", "Select subject"),
    SELECT_OBJECTIVE(3, "select_objective", "Select syllabus objective"),
    PREPARE_CONTENT(4, "prepare_content", "Prepare content"),
    REVIEW_MISSING(5, "review_missing", "Review missing content"),
    BUILD_LESSON(6, "build_lesson", "Build lesson"),
    MAKE_VIDEO(7, "make_video", "Make video"),
}

@Serializable
data class LessonSlide(
    val id: String,
    val kind: String, // hook | steps | flow | mcq | practice | recap | text
    val chapter: String = "",
    val heading: String = "",
    val subtitle: String = "",
    val badge: String = "",
    val rows: List<String> = emptyList(),
    val question: String = "",
    val options: List<String> = emptyList(),
    val answerIndex: Int = -1, // 1-based matching VLP lesson format
    val why: String = "",
    val tip: String = "",
    val nextLesson: String = "",
    val narration: String = "",
    val durationSec: Int = 18,
    val startSec: Int = 0,
    val flags: List<String> = emptyList(),
    val status: String = "rendered",
    val tag: String = "",
    val stage: String = "", // hook | concept | source_material | worked_example | mcq | practice | recap
    val answerValues: List<Int> = emptyList(), // Multi-answer MCQ support (commit 149d121f)
    val diagramTitle: String = "", // Auto-routed concept_flow diagram title (commit 61adc6c3)
    val diagramNodes: List<String> = emptyList(), // Sequence nodes for source_material slides
    val sourceSlideIds: List<String> = emptyList(), // Reading evidence bindings (commit 46a944e8)
    val iconKey: String = "", // Classroom icon key synced with narration (commit 5f006627)
) {
    /** Formatted answer label preserving single or multi-answer MCQ selections. */
    fun formattedAnswerSelection(): String = when {
        answerValues.isNotEmpty() -> answerValues.distinct().sorted().joinToString(",")
        answerIndex > 0 -> answerIndex.toString()
        else -> ""
    }

    /** True when option number (1-based) is marked correct. */
    fun isCorrectOption(optionNumber: Int): Boolean =
        if (answerValues.isNotEmpty()) optionNumber in answerValues else optionNumber == answerIndex
}

@Serializable
data class QaCheckItem(
    val name: String,
    val value: String,
    val passed: Boolean,
)

@Serializable
data class StateTransition(
    val from: String?,
    val to: String,
    val at: String,
    val note: String = "",
)

@Serializable
data class TeachingStyleOption(
    val id: String,
    val label: String,
    val description: String,
)

@Serializable
data class AiProviderStatus(
    val id: String,
    val label: String,
    val configured: Boolean,
    val detail: String,
)

@Serializable
data class HealthCheckItem(
    val name: String,
    val status: String,
    val note: String,
)

@Serializable
data class QuotaUsageSummary(
    val dayLabel: String,
    val unitsUsed: Int,
    val unitsLimit: Int,
    val insertsUsed: Int,
    val insertsLimit: Int,
    val defaultPrivacy: String,
    val madeForKids: Boolean,
)

val DefaultTeachingStyles = listOf(
    TeachingStyleOption("auto", "Auto (Recommended)", "Adapts pedagogy to subject & grade level"),
    TeachingStyleOption("scholarship_coach", "Scholarship Coach", "Exam traps, timed MCQs & option elimination"),
    TeachingStyleOption("storyteller", "Warm Storyteller", "Marathi/English prose & poetry comprehension"),
    TeachingStyleOption("visual_maths", "Visual Maths Board", "Place value, step-by-step rough work & number lines"),
    TeachingStyleOption("iq_patterns", "IQ Pattern Lab", "Symmetry, mirror, grids & figure series"),
)

/**
 * Pure status mapping ported from src/vlp/dashboard/status.py `derive_status`.
 */
fun deriveEpisodeStatus(
    stage: PipelineStage,
    hasLesson: Boolean,
    openReview: Int,
    drift: Boolean = false,
    previewOnly: Boolean = false,
    hasError: Boolean = false,
    activeJob: Boolean = false,
): Pair<String, String> = when {
    stage == PipelineStage.UPLOADED ->
        "Uploaded" to "Nothing to do. This video is on YouTube and is left unchanged."
    hasError ->
        "Failed or action required" to "Read the reason shown, fix it, then try again."
    activeJob ->
        "In progress" to "Wait. The Planner updates automatically."
    previewOnly && stage in setOf(PipelineStage.RENDERED, PipelineStage.QA_PASSED, PipelineStage.APPROVED) ->
        "Preview only" to "Regenerate with real voice before human signoff."
    stage == PipelineStage.APPROVED && drift ->
        "Approved, needs a new video" to "The lesson changed after approval. Re-render and review again."
    stage == PipelineStage.APPROVED ->
        "Approved, not uploaded" to "Run terminal upload with private or unlisted default."
    stage == PipelineStage.QA_PASSED ->
        "Needs approval" to "Review final video. Human signoff & approval are terminal-only."
    stage == PipelineStage.RENDERED ->
        "Needs QA" to "Run quality check on rendered chunks and narration timing."
    openReview > 0 ->
        "Needs review" to "Check each review note against the book or answer key."
    stage == PipelineStage.SCRIPTED ->
        "Needs review" to "Lesson drafted. Ready for automated checks & video render."
    hasLesson ->
        "Ready to render" to "Press Generate & Preview Video to build chunks."
    else ->
        "Needs lesson" to "Open Lesson Prep to extract from textbook or author slides."
}
