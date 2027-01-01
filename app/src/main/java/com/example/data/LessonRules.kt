package com.example.data

import java.util.Locale

/**
 * Deterministic teaching, visual routing, OCR cleanup, and QA helpers synced from
 * PrashantSury/video-lesson-pipeline commits:
 * - 919559ae (clean_ocr_noise)
 * - 22406745 (examples_repeat_concept warning)
 * - f9dc574b (place source_material right after concept)
 * - 61adc6c3 (auto_source_flow_diagram concept_flow)
 * - 46a944e8 (reading evidence slide binding)
 * - 5f006627 (multilingual classroom icon matching)
 */
object LessonRules {
    private val trailingQuestionNoiseRe = Regex("""(\?)\s+[कखगघABCDabcd][ः:]?\s*$""")
    private val trailingOptionGarbageRe = Regex("""(?:\s+[०-९0-9]+\s*[%<>:#|]+\s*.*|\s+[०-९0-9]{1,3}\))\s*$""")
    private val whitespaceRe = Regex("""\s+""")
    private val clauseSplitRe = Regex("""[।.!?]""")
    private val stemTokenRe = Regex("""[\p{L}\p{N}\u0900-\u097f]{3,}""")

    /**
     * Remove unambiguous trailing PDF/OCR artifacts from question stems and options.
     */
    fun cleanOcrNoise(text: String, isOption: Boolean = false): String {
        val trimmed = text.trim()
        return if (isOption) {
            trailingOptionGarbageRe.replace(trimmed, "").trim()
        } else {
            trailingQuestionNoiseRe.replace(trimmed, "$1").trim()
        }
    }

    /**
     * Warn when worked examples repeat/paraphrase concept points (>= 50% 4-char stem overlap).
     */
    fun detectRepeatedWorkedExamples(
        conceptPoints: List<String>,
        exampleItems: List<String>,
    ): String? {
        if (conceptPoints.isEmpty() || exampleItems.isEmpty()) return null
        fun stems(line: String): Set<String> =
            stemTokenRe.findAll(line).map { it.value.lowercase(Locale.ROOT).take(4) }.toSet()

        val conceptSets = conceptPoints.map(::stems).filter { it.isNotEmpty() }
        val repeated = exampleItems.any { ex ->
            val es = stems(ex)
            es.isNotEmpty() && conceptSets.any { cs ->
                es.intersect(cs).size.toFloat() / es.size.toFloat() >= 0.5f
            }
        }
        return if (repeated) {
            "Worked examples repeat the concept points instead of showing concrete worked examples."
        } else {
            null
        }
    }

    /**
     * Reorder slides so supporting source_material (passage/poem/dialogue) appears immediately
     * after the concept slide across all series, before worked examples, mistakes, and MCQs.
     */
    fun placeSourceMaterialAfterConcept(slides: List<LessonSlide>): List<LessonSlide> {
        val isSource: (LessonSlide) -> Boolean = {
            it.stage == "source_material" || it.kind in setOf("text", "passage", "poem", "dialogue")
        }
        val sourceSlides = slides.filter(isSource)
        if (sourceSlides.isEmpty()) return slides
        val nonSource = slides.filterNot(isSource)
        val conceptIdx = nonSource.indexOfFirst {
            it.stage == "concept" || it.kind == "steps"
        }
        val insertAt = if (conceptIdx >= 0) conceptIdx + 1 else 0
        return nonSource.take(insertAt) + sourceSlides + nonSource.drop(insertAt)
    }

    /**
     * Build up to 4 evenly spaced clause nodes for a source_material slide's concept_flow diagram.
     */
    fun autoSourceFlowDiagram(slide: LessonSlide, language: String): Pair<String, List<String>>? {
        val isSource = slide.stage == "source_material" || slide.kind in setOf("text", "passage", "poem", "dialogue")
        if (!isSource) return null
        val cleaned = slide.rows
            .map { whitespaceRe.replace(it, " ").trim() }
            .filter { it.length >= 6 }
        if (cleaned.size < 2) return null

        fun shortClause(text: String, limit: Int = 34): String {
            val head = text.split(clauseSplitRe, limit = 2).firstOrNull()?.trim().orEmpty().ifBlank { text }
            if (head.length <= limit) return head
            val cut = head.take(limit)
            return cut.substringBeforeLast(' ', missingDelimiterValue = cut).trim().ifBlank { cut.trim() }
        }

        val picked = if (cleaned.size <= 4) {
            cleaned
        } else {
            (0..3)
                .map { i -> Math.round(i * (cleaned.size - 1) / 3.0).toInt() }
                .distinct()
                .map { cleaned[it] }
        }
        val nodes = picked.map(::shortClause).filter { it.isNotBlank() }
        if (nodes.size < 2) return null

        val title = when (language.lowercase(Locale.ROOT).take(2)) {
            "mr", "hi" -> "मुख्य क्रम"
            else -> "Key Sequence"
        }
        return title to nodes
    }

    /**
     * Validate reading evidence slide bindings for comprehension slides.
     */
    fun checkReadingEvidenceBindings(slides: List<LessonSlide>): Pair<Int, Int> {
        val sourceIds = slides
            .filter { it.stage == "source_material" || it.kind in setOf("text", "passage", "poem", "dialogue") }
            .map { it.id }
            .toSet()
        if (sourceIds.isEmpty()) return 0 to 0
        val linked = slides.filter { it.sourceSlideIds.isNotEmpty() }
        val valid = linked.count { sl -> sl.sourceSlideIds.all { it in sourceIds } }
        return valid to linked.size
    }

    /**
     * Lightweight multilingual keyword match inspired by the 1,588-icon Fluent catalog (commit 5f006627).
     */
    data class ClassroomIconMatch(val key: String, val label: String)

    private val iconKeywords = listOf(
        Triple("medal", "1st place medal", listOf("पदक", "medal", "prize", "बक्षीस", "विजेता")),
        Triple("calendar", "Calendar & Days", listOf("वार", "सोमवार", "मंगळवार", "दिवस", "आठवडा", "day", "week", "calendar")),
        Triple("abacus", "Place Value Abacus", listOf("स्थानिक", "दर्शनी", "अंक", "संख्या", "दशहजार", "place value", "digit", "number")),
        Triple("book", "Reading Passage", listOf("उतारा", "कविता", "वाचन", "पाठ", "पुस्तक", "passage", "poem", "story", "book")),
        Triple("bulb", "Tip & Idea", listOf("युक्ती", "नियम", "लक्षात", "tip", "idea", "rule", "trick")),
        Triple("pencil", "Practice & Method", listOf("पायरी", "पायऱ्या", "पद्धत", "सराव", "उदाहरण", "step", "method", "practice")),
        Triple("target", "Exam MCQ", listOf("प्रश्न", "पर्याय", "उत्तर", "परीक्षा", "mcq", "question", "option", "exam")),
        Triple("check", "Recap & Mastery", listOf("उजळणी", "शिकलो", "recap", "summary", "review")),
    )

    fun matchClassroomIcon(slide: LessonSlide): ClassroomIconMatch? {
        val hay = "${slide.chapter} ${slide.heading} ${slide.question} ${slide.narration}".lowercase(Locale.ROOT)
        val hit = iconKeywords.firstOrNull { (_, _, words) -> words.any { it in hay } }
        return hit?.let { ClassroomIconMatch(it.first, it.second) }
    }
}
