package com.example.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.Locale

@Serializable
data class FluentIconEntry(
    val key: String = "",
    val index: Int = 0,
    val category: String = "",
    val en: String = "",
    val mr: String = "",
    val hi: String = "",
)

/**
 * Loads the packaged 1,588-icon Fluent Classroom sprite atlas from app/src/main/assets/icons/
 * using the exact layout from src/vlp/render/icons.py (8x8 tiles of 160x160 px per WebP sheet).
 */
class FluentIconAtlas(context: Context) {
    private val appContext = context.applicationContext
    private val json = Json { ignoreUnknownKeys = true }
    private val sheetCache = LruCache<Int, Bitmap>(4)
    private val tileCache = LruCache<String, Bitmap>(64)

    val catalog: Map<String, FluentIconEntry> by lazy {
        runCatching {
            val raw = appContext.assets.open("icons/catalog.json").bufferedReader().use { it.readText() }
            val parsed = json.decodeFromString<Map<String, FluentIconEntry>>(raw)
            parsed.mapValues { (k, v) -> v.copy(key = k) }
        }.getOrDefault(emptyMap())
    }

    val allEntries: List<FluentIconEntry> by lazy {
        catalog.values.sortedBy { it.index }
    }

    val size: Int get() = catalog.size

    fun search(query: String, limit: Int = 48): List<FluentIconEntry> {
        val q = query.trim().lowercase(Locale.ROOT)
        if (q.isEmpty()) return allEntries.take(limit)
        return allEntries.filter { e ->
            e.en.lowercase(Locale.ROOT).contains(q) ||
                e.mr.lowercase(Locale.ROOT).contains(q) ||
                e.hi.lowercase(Locale.ROOT).contains(q) ||
                e.category.lowercase(Locale.ROOT).contains(q) ||
                e.key.lowercase(Locale.ROOT).contains(q)
        }.take(limit)
    }

    /**
     * Match a slide's Marathi/Hindi/English text against the 1,588-icon multilingual catalog.
     */
    fun matchText(text: String): FluentIconEntry? {
        if (catalog.isEmpty() || text.isBlank()) return null
        val lower = text.lowercase(Locale.ROOT)
        // Quick high-confidence keyword overrides matching VLP's reading/maths vocabulary
        val preferredKeys = listOf(
            "fluent_1st_place_medal" to listOf("पदक", "medal", "prize", "बक्षीस", "विजेता"),
            "fluent_abacus" to listOf("स्थानिक", "दर्शनी", "अंक", "संख्या", "दशहजार", "place value", "digit", "abacus"),
            "fluent_calendar" to listOf("वार", "सोमवार", "मंगळवार", "आठवडा", "calendar", "days of the week", "day"),
            "fluent_open_book" to listOf("उतारा", "पाठ", "वाचन", "पुस्तक", "passage", "story", "book"),
            "fluent_scroll" to listOf("कविता", "poem", "poetry"),
            "fluent_light_bulb" to listOf("युक्ती", "नियम", "लक्षात", "tip", "idea", "trick"),
            "fluent_pencil" to listOf("पायरी", "पायऱ्या", "पद्धत", "सराव", "practice", "method", "step"),
            "fluent_direct_hit" to listOf("प्रश्न", "पर्याय", "परीक्षा", "mcq", "question", "exam"),
            "fluent_bird" to listOf("पक्षी", "पाखरू", "bird"),
            "fluent_droplet" to listOf("पाणी", "water"),
            "fluent_deciduous_tree" to listOf("झाड", "वृक्ष", "tree"),
            "fluent_house" to listOf("घर", "house", "home"),
            "fluent_sun" to listOf("सूर्य", "दिवस", "सकाळ", "sun", "morning"),
            "fluent_crescent_moon" to listOf("चंद्र", "रात्र", "moon", "night"),
            "fluent_check_mark_button" to listOf("उजळणी", "शिकलो", "recap", "summary"),
        )
        for ((key, words) in preferredKeys) {
            if (words.any { it in lower }) {
                catalog[key]?.let { return it }
            }
        }
        // Fallback: check exact Marathi / English word hits (ignoring tiny tokens)
        return allEntries.firstOrNull { entry ->
            val mr = entry.mr.trim()
            val en = entry.en.trim().lowercase(Locale.ROOT)
            (mr.length >= 3 && mr in lower) || (en.length >= 5 && en in lower)
        }
    }

    fun getIconBitmap(key: String): Bitmap? {
        if (key.isBlank()) return null
        tileCache.get(key)?.let { return it }
        val entry = catalog[key] ?: return null
        val sheetIndex = entry.index / 64
        val sheet = getSheet(sheetIndex) ?: return null
        val x = (entry.index % 8) * TILE_PX
        val y = ((entry.index % 64) / 8) * TILE_PX
        if (x + TILE_PX > sheet.width || y + TILE_PX > sheet.height) return null
        val tile = Bitmap.createBitmap(sheet, x, y, TILE_PX, TILE_PX)
        tileCache.put(key, tile)
        return tile
    }

    private fun getSheet(sheetIndex: Int): Bitmap? {
        sheetCache.get(sheetIndex)?.let { return it }
        val name = "icons/%02d.webp".format(Locale.US, sheetIndex)
        return runCatching {
            appContext.assets.open(name).use { stream ->
                BitmapFactory.decodeStream(stream)?.also { sheetCache.put(sheetIndex, it) }
            }
        }.getOrNull()
    }

    companion object {
        const val TILE_PX = 160
    }
}
