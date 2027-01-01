package com.example.data

import kotlinx.serialization.Serializable

@Serializable
data class VoicePreset(
    val id: String,
    val label: String,
    val provider: String, // gemini | google | grok | edge
    val voice: String,
    val language: String, // mr | en | hi
    val description: String,
    val rate: String = "+0%",
    val requiredEnvKey: String = "",
)

/**
 * Curated narrator catalog synced from src/vlp/audio/voice_presets.py & tts.py (commit 4fb59108).
 */
object VoicePresetCatalog {
    const val GEMINI_MODEL = "gemini-3.1-flash-tts-preview"
    const val DEFAULT_CLASS4_MR_PRESET = "mr-gemini-kore"

    val geminiMarathiVoices: List<VoicePreset> = listOf(
        "Kore" to "Firm",
        "Charon" to "Informative",
        "Algieba" to "Smooth",
        "Orus" to "Steady",
        "Fenrir" to "Energetic",
        "Sulafat" to "Warm",
    ).map { (name, tone) ->
        VoicePreset(
            id = "mr-gemini-${name.lowercase()}",
            label = "Gemini · $name",
            provider = "gemini",
            voice = name,
            language = "mr",
            description = "$tone · Default for Class 4",
            requiredEnvKey = "GEMINI_API_KEY",
        )
    }

    val googleMarathiVoices: List<VoicePreset> = listOf(
        "Chirp3-HD-Charon",
        "Chirp3-HD-Fenrir",
        "Chirp3-HD-Orus",
        "Wavenet-B",
    ).map { voice ->
        VoicePreset(
            id = "mr-google-${voice.lowercase()}",
            label = "Google · $voice",
            provider = "google",
            voice = "mr-IN-$voice",
            language = "mr",
            description = "Free monthly quota, then paid",
            requiredEnvKey = "GOOGLE_TTS_API_KEY",
        )
    }

    val edgeFallbackVoices: List<VoicePreset> = listOf(
        VoicePreset(
            id = "mr-edge-aarohi",
            label = "Edge · Aarohi",
            provider = "edge",
            voice = "mr-IN-AarohiNeural",
            language = "mr",
            description = "Classic free Marathi narrator",
            rate = "+21%",
        ),
        VoicePreset(
            id = "en-edge-neerja",
            label = "Edge · Neerja",
            provider = "edge",
            voice = "en-IN-NeerjaNeural",
            language = "en",
            description = "Indian English narrator",
            rate = "-10%",
        ),
    )

    val grokEnglishVoices: List<VoicePreset> = listOf(
        VoicePreset(
            id = "en-grok-naksh",
            label = "Grok · Naksh",
            provider = "grok",
            voice = "naksh",
            language = "en",
            description = "English · metered API",
            requiredEnvKey = "XAI_API_KEY",
        ),
    )

    val all: List<VoicePreset> =
        geminiMarathiVoices + googleMarathiVoices + edgeFallbackVoices + grokEnglishVoices

    fun forLanguage(lang: String): List<VoicePreset> {
        val code = lang.trim().lowercase().take(2)
        return when (code) {
            "mr" -> geminiMarathiVoices + googleMarathiVoices + edgeFallbackVoices.filter { it.language == "mr" }
            else -> edgeFallbackVoices.filter { it.language == "en" } + grokEnglishVoices + geminiMarathiVoices
        }
    }

    fun findById(id: String): VoicePreset? = all.firstOrNull { it.id == id }

    fun displayNameFor(id: String): String =
        findById(id)?.let { "${it.label} (${it.description.substringBefore(" ·")})" } ?: id
}
